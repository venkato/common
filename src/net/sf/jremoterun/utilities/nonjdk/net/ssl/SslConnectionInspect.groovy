package net.sf.jremoterun.utilities.nonjdk.net.ssl;

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.dateutils.DurationConstants
import net.sf.jremoterun.utilities.nonjdk.javalangutils.ObjectHolder
import net.sf.jremoterun.utilities.nonjdk.net.SocketWithTimeout
import net.sf.jremoterun.utilities.nonjdk.net.proxynew.ProxyHostInfo
import net.sf.jremoterun.utilities.nonjdk.net.ssl.bc.HandleSslProxy
import net.sf.jremoterun.utilities.nonjdk.net.ssl.enums.JsseProviders
import net.sf.jremoterun.utilities.nonjdk.net.ssl.enums.SslProtocolsEnum
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SslSocketWrapper
import org.apache.commons.codec.binary.Base64
import org.apache.http.auth.AUTH
import org.apache.http.util.CharArrayBuffer
import org.apache.http.util.EncodingUtils

import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSession
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.logging.Logger;

@CompileStatic
class SslConnectionInspect implements SslConnectionInspectI {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    // another value tlsProtocolVersion = 'TLS'
    public SslProtocolsEnum tlsProtocolVersion = SslProtocolsEnum.TLSv1_2
    public JsseProviders jsseProvider = JsseProviders.BC
    //public List<X509Certificate> chains = []
    public SSLContext sslContext
    public SSLSocketFactory sslSocketFactory;
    public SSLSocket socket;
    public SecureRandom secureRandom = new SecureRandom()
    public ProxyHostInfo proxyHostInfo
    public String proxyUser
    public ObjectHolder<String> proxyPassword


    public X509TrustManagerCertCollection trustManager = new X509TrustManagerCertCollection();
    public HandleSslProxy handleSslProxy

    void createSslContext() {
        trustManager.acceptedIssuers1 = []
        if (sslContext == null) {
            sslContext = net.sf.jremoterun.utilities.nonjdk.net.ssl.SslChecksDisable.sslContextCreator2(tlsProtocolVersion, jsseProvider)
        }
        TrustManager[] tms = [trustManager]
        sslContext.init(null, tms, secureRandom)
    }

    @Override
    void prepare() {
        if (sslContext == null) {
            createSslContext()
        }
        if (sslSocketFactory == null) {
            sslSocketFactory = sslContext.getSocketFactory()
        }

    }


    public InputStream inNative
    public OutputStream outNative

    @Override
    void check(String hostName, int port) {
        prepare()
        if (proxyHostInfo == null) {
            log.info "direct connection to ${hostName}:${port}  handleSslProxy=${handleSslProxy != null}"
            if (handleSslProxy == null) {
                socket = sslSocketFactory.createSocket(hostName, port) as SSLSocket;
            } else {
                SocketWithTimeout socket1 = new SocketWithTimeout(hostName, port)
                inNative = socket1.getInputStream()
                outNative = socket1.getOutputStream()
                handleSslProxy.start1()
//                if(handleSslProxy.establishedFine){
//
//                }else{
//                    log.info "failed established connection"
//                    return
//                }
                final SSLSocket sslsock = (SSLSocket) sslSocketFactory.createSocket(socket1,
                        handleSslProxy.requestHostName, handleSslProxy.requestPort, true);
                socket = sslsock

            }
        } else {
            log.info "proxy connection to ${proxyHostInfo.getProxyHost()}:${proxyHostInfo.getProxyPort()}"
            SocketWithTimeout socket1 = new SocketWithTimeout(proxyHostInfo.getProxyHost(), proxyHostInfo.getProxyPort())
            inNative = socket1.getInputStream()
            outNative = socket1.getOutputStream()
            doProxyStuff(hostName, port)
            final SSLSocket sslsock = (SSLSocket) sslSocketFactory.createSocket(socket1,
                    hostName, port, true);
            socket = sslsock
        }


        startHandshake()
    }

    void doProxyStuff(String host, int port) {
        if (proxyHostInfo != null) {
            outNative.write(buildProxyHeader(host, port, proxyUser, proxyPassword.getObject()).getBytes(StandardCharsets.US_ASCII))
            outNative.flush()
            waitProxyResponse()
        }
    }

    public long proxyMaxWait = DurationConstants.oneMin.timeInMsLong
    public String okProxyResponse = " 200 "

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





//    public String predefinedProxyHeader
//    public String predefinedHost
//    public int predefinedPort


    //public String proxyResponseFull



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
    SocketI getSocketWrapper() {
        return new SslSocketWrapper(socket)
    }

    @Override
    String getDebugInfo() {
        SSLSession session1 = socket.getSession()
        return session1.getProtocol() + '  ' + session1.getCipherSuite() + '  ' + session1.getClass().getName()
    }

    void startHandshake() {
        socket.startHandshake()
    }


    SSLSession getSslSession() {
        socket.getSession()
    }
}
