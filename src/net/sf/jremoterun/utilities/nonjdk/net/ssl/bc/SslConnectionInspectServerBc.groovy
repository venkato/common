package net.sf.jremoterun.utilities.nonjdk.net.ssl.bc

import groovy.transform.CompileStatic
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.crypto.BouncyCastleCertificateGenerator
import net.sf.jremoterun.utilities.nonjdk.dateutils.DurationConstants
import net.sf.jremoterun.utilities.nonjdk.io.JrrIoUtils
import net.sf.jremoterun.utilities.nonjdk.net.ssl.X509TrustManagerCertCollection
import net.sf.jremoterun.utilities.nonjdk.net.ssl.enums.JsseProviders
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI
import org.bouncycastle.crypto.params.AsymmetricKeyParameter
import org.bouncycastle.crypto.util.PrivateKeyFactory
import org.bouncycastle.tls.*
import org.bouncycastle.tls.crypto.TlsCrypto
import org.bouncycastle.tls.crypto.TlsCryptoParameters
import org.bouncycastle.tls.crypto.impl.bc.BcDefaultTlsCredentialedSigner
import org.bouncycastle.tls.crypto.impl.bc.BcTlsCrypto

import javax.net.ssl.KeyManagerFactory
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import java.util.logging.Logger

/**
 * @see org.bouncycastle.jsse.provider.ProvSSLContextSpi
 * @see org.bouncycastle.jsse.provider.ProvSSLServerSocket
 * @see org.bouncycastle.jsse.provider.ProvSSLSocketDirect_8
 * @see org.apache.http.conn.ssl.SSLConnectionSocketFactory#createLayeredSocket
 */
@CompileStatic
class SslConnectionInspectServerBc {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    // Depends on:
//    bctls_jdk15to18,
//    bcprov_jdk15to18,
//    bcutil_jdk15to18,

    public String x509Algo;

    public JsseProviders jsseProvider = JsseProviders.BC


    public BouncyCastleCertificateGenerator generatorBc = new BouncyCastleCertificateGenerator()


    public HandleSslProxy handleSslProxy
    public boolean waitProxyAccepted = true

    public ServerSocket serverSocket;

    void createServerSocket(int port) {
        serverSocket = new ServerSocket(port)
    }


    SocketI accept() {
        new SocketAcceptWrapper( serverSocket.accept(), this)
    }

//    @Override
//    void close() throws IOException {
//        JrrIoUtils.closeQuietly2(serverSocket, log)
//    }
}
