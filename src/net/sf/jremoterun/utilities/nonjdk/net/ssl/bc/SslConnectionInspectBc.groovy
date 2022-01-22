package net.sf.jremoterun.utilities.nonjdk.net.ssl.bc

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.dateutils.DurationConstants
import net.sf.jremoterun.utilities.nonjdk.io.JrrIoUtils
import net.sf.jremoterun.utilities.nonjdk.javalangutils.ObjectHolder
import net.sf.jremoterun.utilities.nonjdk.net.SocketWithTimeout
import net.sf.jremoterun.utilities.nonjdk.net.proxynew.ProxyHostInfo
import net.sf.jremoterun.utilities.nonjdk.net.ssl.SslConnectionInspectI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.bcwrapper.SocketWrapperBC
import org.apache.commons.codec.binary.Base64
import org.apache.http.auth.AUTH
import org.apache.http.util.CharArrayBuffer
import org.apache.http.util.EncodingUtils
import org.bouncycastle.tls.DefaultTlsClient
import org.bouncycastle.tls.NameType
import org.bouncycastle.tls.ServerName
import org.bouncycastle.tls.ServerOnlyTlsAuthentication
import org.bouncycastle.tls.TlsAuthentication
import org.bouncycastle.tls.TlsClient
import org.bouncycastle.tls.TlsClientProtocol
import org.bouncycastle.tls.TlsServerCertificate
import org.bouncycastle.tls.crypto.TlsCrypto
import org.bouncycastle.tls.crypto.impl.bc.BcTlsCrypto

import java.security.SecureRandom;
import java.nio.charset.StandardCharsets
import java.util.logging.Logger;

@CompileStatic
class SslConnectionInspectBc implements Closeable, SslConnectionInspectI {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    // Depends on:
//    bctls_jdk15to18,
//    bcprov_jdk15to18,
//    bcutil_jdk15to18,

    public List<TlsServerCertificate> serverCertificates = []
    public Socket socket;
    public String serverName;
    public TlsClientProtocol tlsClientProtocol
    public TlsCrypto tlsCrypto;
    public TlsClient tlsClient
    public InputStream inNative
    public OutputStream outNative
    public ProxyHostInfo proxyHostInfo
    public String proxyUser
    public ObjectHolder<String> proxyPassword

    public long proxyMaxWait = DurationConstants.oneMin.timeInMsLong
    public ServerOnlyTlsAuthentication serverOnlyCertificate = new ServerOnlyTlsAuthentication() {
        @Override
        void notifyServerCertificate(TlsServerCertificate serverCertificate) throws IOException {
            serverCertificates.add(serverCertificate)
        }
    }

    @Override
    void prepare() {

    }

    public List<String> proxyLines = []
    public List<String> proxyHeadersExtra = []

    /**
     * @see org.apache.http.impl.auth.BasicScheme#authenticate
     */
    String buildProxyHeader(String host, int port, String user, String password) {

        final StringBuilder tmp = new StringBuilder();
        tmp.append(user);
        tmp.append(":");
        tmp.append(password);

        final Base64 base64codec = new Base64(0);
        final byte[] base64password = base64codec.encode(
                EncodingUtils.getBytes(tmp.toString(), "UTF-8"));

        final CharArrayBuffer buffer = new CharArrayBuffer(32);

        buffer.append(AUTH.PROXY_AUTH_RESP);

        buffer.append(": Basic ");
        buffer.append(base64password, 0, base64password.length);


        proxyLines.add("CONNECT ${host}:${port} HTTP/1.1".toString())
        proxyLines.add("Host: ${host}:${port}".toString())
        proxyLines.add(buffer.toString())
        proxyLines.addAll(proxyHeadersExtra)
        proxyLines.add ''
        proxyLines.add ''
        return proxyLines.join('\r\n')
    }


    @Override
    void check(String host, int port) {
        serverName = host
        if (proxyHostInfo == null) {
            socket = new SocketWithTimeout(host, port);
        } else {
            socket = new SocketWithTimeout(proxyHostInfo.getProxyHost(), proxyHostInfo.getProxyPort());
        }
        inNative = socket.getInputStream()
        outNative = socket.getOutputStream()
        doProxyStuff(host, port)
        connect()
    }

    void doProxyStuff(String host, int port) {
        if (proxyHostInfo != null) {
            outNative.write(buildProxyHeader(host, port, proxyUser, proxyPassword.getObject()).getBytes(StandardCharsets.US_ASCII))
            outNative.flush()
            waitProxyResponse()
        }
    }


    void waitProxyResponse() {
        long startTime = System.currentTimeMillis()
        StringBuilder sb = new StringBuilder()
        while (true) {
            long diff = System.currentTimeMillis() - startTime
            if (diff > proxyMaxWait) {
                throw new IOException("Proxy response timeout")
            }

            byte[] bytes = new byte[10024]
            int read = inNative.read(bytes)
            String s = new String(bytes, 0, read, StandardCharsets.US_ASCII)
            log.info "proxy response: ${s}"
            sb.append(s)
            String string1 = sb.toString()
            if (string1.contains("\r\n\r\n")) {
                assert string1.contains(okProxyResponse)
                break
            }
            Thread.sleep(1000)
        }
    }

    String okProxyResponse = " 200 "

    @Override
    SocketI getSocketWrapper() {
        return new SocketWrapperBC(this)
    }

    @Override
    String getDebugInfo() {
        return 'Not implemented'
    }

    void connect() {
        tlsClientProtocol = new TlsClientProtocol(inNative, outNative);
        if (tlsCrypto == null) {
            tlsCrypto = new BcTlsCrypto(new SecureRandom())
        }
        if (tlsClient == null) {
            tlsClient = new DefaultTlsClient(tlsCrypto) {
                @Override
                protected Vector getSNIServerNames() {
                    if (serverName == null || serverName.isEmpty()) {
                        return null
                    }
                    Vector serverNames = new Vector()
                    serverNames.add(new ServerName(NameType.host_name, serverName.getBytes(StandardCharsets.US_ASCII)))
                    return serverNames
                }

                @Override
                TlsAuthentication getAuthentication() throws IOException {
                    return serverOnlyCertificate
                }
            }
        }
        tlsClientProtocol.connect(tlsClient);

        //InputStream stream = tlsClientProtocol.getInputStream()
    }

    @Override
    void close() throws IOException {
        if (tlsClientProtocol != null) {
            try {
                tlsClientProtocol.close()
            } catch (Throwable e) {
                log.warn("failed close tlsClientProtocol", e)
            }
        }
        JrrIoUtils.closeQuietly2(socket, log)
    }
}
