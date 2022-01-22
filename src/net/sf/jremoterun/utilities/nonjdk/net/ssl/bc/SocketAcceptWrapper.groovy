package net.sf.jremoterun.utilities.nonjdk.net.ssl.bc

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.dateutils.DurationConstants
import net.sf.jremoterun.utilities.nonjdk.io.JrrIoUtils
import net.sf.jremoterun.utilities.nonjdk.net.ssl.enums.JsseProviders
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketWrapper
import org.bouncycastle.crypto.params.AsymmetricKeyParameter
import org.bouncycastle.crypto.util.PrivateKeyFactory
import org.bouncycastle.tls.Certificate
import org.bouncycastle.tls.CertificateEntry
import org.bouncycastle.tls.DefaultTlsServer
import org.bouncycastle.tls.HashAlgorithm
import org.bouncycastle.tls.ServerOnlyTlsAuthentication
import org.bouncycastle.tls.SignatureAlgorithm
import org.bouncycastle.tls.SignatureAndHashAlgorithm
import org.bouncycastle.tls.TlsCredentialedSigner
import org.bouncycastle.tls.TlsServerCertificate
import org.bouncycastle.tls.TlsServerProtocol
import org.bouncycastle.tls.crypto.TlsCryptoParameters
import org.bouncycastle.tls.crypto.impl.bc.BcDefaultTlsCredentialedSigner
import org.bouncycastle.tls.crypto.impl.bc.BcTlsCrypto

import javax.net.ssl.KeyManagerFactory
import java.nio.charset.StandardCharsets
import java.security.SecureRandom;
import java.util.logging.Logger;

@CompileStatic
class SocketAcceptWrapper extends SocketWrapper implements SocketI{
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public SslConnectionInspectServerBc sslConnectionInspectServerBc;

//    public Socket socket;


    public volatile InputStream inNative
    public volatile OutputStream outNative

    SocketAcceptWrapper(Socket socket,SslConnectionInspectServerBc sslConnectionInspectServerBc) {
        super(socket)
        this.sslConnectionInspectServerBc = sslConnectionInspectServerBc
//        this.socket = socket
        ddooo()
    }

    void ddooo(){

        inNative = socket.getInputStream()
        outNative = socket.getOutputStream()

        if(sslConnectionInspectServerBc.handleSslProxy==null) {
            connect()
        }else{
            sslConnectionInspectServerBc.handleSslProxy.socketAcceptWrapper = this
        }

    }






    public SecureRandom secureRandom = new SecureRandom()


    public List<TlsServerCertificate> serverCertificates = []

    public TlsServerProtocol tlsClientProtocol
    public BcTlsCrypto tlsCrypto;
    public DefaultTlsServer tlsClient

    public ServerOnlyTlsAuthentication serverOnlyCertificate = new ServerOnlyTlsAuthentication() {
        @Override
        void notifyServerCertificate(TlsServerCertificate serverCertificate) throws IOException {
            serverCertificates.add(serverCertificate)
        }
    }

    void createCertificates(){
        if(sslConnectionInspectServerBc.x509Algo==null) {
            if(sslConnectionInspectServerBc.jsseProvider== JsseProviders.BC){
                sslConnectionInspectServerBc.x509Algo ='X.509'
            }else {
                sslConnectionInspectServerBc.x509Algo = KeyManagerFactory.getDefaultAlgorithm()
            }
        }

        String certName = '127.0.0.1'
        if(sslConnectionInspectServerBc.handleSslProxy!=null) {
            sslConnectionInspectServerBc.generatorBc.addLocalNames = false
            certName = sslConnectionInspectServerBc.handleSslProxy.requestHostName
        }
        sslConnectionInspectServerBc.generatorBc.certificateGenerateInfo.createDnsOnly(certName)
        if(sslConnectionInspectServerBc.generatorBc.rootCert==null){
            sslConnectionInspectServerBc.generatorBc.createSelfSigned(certName,true)
        }else {
            sslConnectionInspectServerBc.generatorBc.createCert();
        }
    }

    void connect() {
        createCertificates()
        tlsClientProtocol = new TlsServerProtocol(inNative, outNative);
        if (tlsCrypto == null) {
            tlsCrypto = new BcTlsCrypto(new SecureRandom())
        }
        org.bouncycastle.tls.crypto.TlsCertificate tlsCertificate =
                tlsCrypto.createCertificate(sslConnectionInspectServerBc.generatorBc.issuedCert.getEncoded());

        Certificate certificate = new Certificate((byte[]) null, new CertificateEntry[]{
                new CertificateEntry(tlsCertificate, null)
        });

        AsymmetricKeyParameter privateKey = PrivateKeyFactory.createKey(sslConnectionInspectServerBc.generatorBc.issuedCertKeyPair.getPrivate().getEncoded());
        if (tlsClient == null) {
            tlsClient = new DefaultTlsServer(tlsCrypto){
                @Override
                protected TlsCredentialedSigner getRSASignerCredentials() throws IOException {
                    return new BcDefaultTlsCredentialedSigner(
                            new TlsCryptoParameters(context), tlsCrypto, privateKey,                            certificate,
                            new SignatureAndHashAlgorithm(HashAlgorithm.sha256, SignatureAlgorithm.rsa));
                }

            }
        }
        tlsClientProtocol.accept(tlsClient);
        //InputStream stream = tlsClientProtocol.getInputStream()
    }


    @Override
    void close() throws IOException {

        JrrIoUtils.closeQuietly2(sslConnectionInspectServerBc.handleSslProxy,log)
        if (tlsClientProtocol != null) {
            try {
                tlsClientProtocol.close()
            }catch (Throwable e){
                log.warn("failed close tlsClientProtocol",e)
            }
        }
        //JrrIoUtils.closeQuietly2(sslConnectionInspectServerBc,log)
        JrrIoUtils.closeQuietly2(socket,log)
    }

    @Override
    InputStream getInputStream() {
        return tlsClientProtocol.getInputStream()
    }

    @Override
    OutputStream getOutputStream() {
        return tlsClientProtocol.getOutputStream()
    }
}
