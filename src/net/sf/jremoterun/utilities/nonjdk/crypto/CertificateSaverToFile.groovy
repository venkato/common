package net.sf.jremoterun.utilities.nonjdk.crypto

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.crypto.enums.PemContent


import java.security.PrivateKey
import java.security.PublicKey
import java.security.cert.X509Certificate;
import java.util.logging.Logger
import java.util.Base64

@CompileStatic
class CertificateSaverToFile {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public String separatorS
    public byte[] separatorB
    public Base64.Encoder mimeEncoder
    public org.apache.commons.codec.binary.Base64 mimeEncoder2
    public static String dashDash = '-----'
    public static String BEGIN = 'BEGIN'
    public static String END = 'END'

    CertificateSaverToFile() {
        this(64, '\r\n')
    }

    CertificateSaverToFile(int lineLength, String separatorS) {
        this.separatorS = separatorS
        this.separatorB = separatorS.getBytes('US-ASCII')
        mimeEncoder = Base64.getMimeEncoder(lineLength, separatorB)
        mimeEncoder2 = new org.apache.commons.codec.binary.Base64(lineLength, separatorB)
    }


    static String savePrivateKey2Pem(PrivateKey key) {
        return new CertificateSaverToFile().saveGeneric(key.getEncoded(), key.getAlgorithm() + ' ' + PemContent.PRIVATE_KEY.customName)
    }

    static String savePrivateKey1Pem(PrivateKey key) {
        String mid = new String(org.apache.commons.codec.binary.Base64.encodeBase64(key.getEncoded()))
        return CertificateSaverToFile.dashDash + AsymetricKeyLoader3.buildPrivateKeyString(key.getAlgorithm(), true) + CertificateSaverToFile.dashDash + '\n' + mid + '\n' + CertificateSaverToFile.dashDash + AsymetricKeyLoader3.buildPrivateKeyString(key.getAlgorithm(), false) + CertificateSaverToFile.dashDash;
    }


/**
 * .pem file extention
 */
    static String saveCertificateInPemFormat(java.security.cert.X509Certificate certificate) {
        return new CertificateSaverToFile().saveGeneric(certificate.getEncoded(), PemContent.CERTIFICATE.customName)
    }

    /**
     * .cer file extention
     */
    static byte[] saveX509CertificateInDerFormat(X509Certificate cert1) {
        return cert1.getEncoded()
    }


    String encode1(byte[] encoded) {
        return mimeEncoder.encodeToString(encoded)
    }

    String saveGeneric(byte[] encoded, String type) {
        String pem = buildBeginEndString(type, true) + separatorS + encode1(encoded) + separatorS + buildBeginEndString(type, false) + separatorS;
        return pem
    }


    String buildBeginEndString(String suffix, boolean begin) {
        String fistw = begin ? BEGIN : END
        return dashDash + "${fistw} ${suffix}" + dashDash
    }


}