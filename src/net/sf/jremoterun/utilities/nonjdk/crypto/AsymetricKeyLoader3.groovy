package net.sf.jremoterun.utilities.nonjdk.crypto

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.JrrUtilitiesMapBuilder
import net.sf.jremoterun.utilities.nonjdk.crypto.enums.JceProviderType
import net.sf.jremoterun.utilities.nonjdk.crypto.enums.KeyType
import net.sf.jremoterun.utilities.nonjdk.crypto.enums.PemContent
import org.apache.commons.codec.binary.Base64
import org.apache.sshd.common.config.keys.FilePasswordProvider
import org.apache.sshd.common.util.security.SecurityUtils

import java.security.Key
import java.security.KeyFactory
import java.security.KeyPair
import java.security.PrivateKey
import java.security.Provider
import java.security.PublicKey
import java.security.Security
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec;
import java.util.logging.Logger;

/**
 * @see cn.hutool.crypto.OpensslKeyUtil
 */
@CompileStatic
class AsymetricKeyLoader3 {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();


    static String charset1 = 'UTF8'

    static Key loadKey(byte[] bytes, String type, Provider provider) {
        String text = new String(bytes, charset1)
        List<String> lines = text.readLines()
        String firstLine = lines[0]
//        if (firstLine.contains('BEGIN RSA PRIVATE KEY')) {
        if (firstLine.contains(buildPrivateKeyString(KeyType.RSA.name(), true))) {
            return loadKeyPrivate1(bytes, KeyType.RSA.name(), provider)
//            String lastLine = lines.last()
//            assert lastLine.contains(buildBeginString(KeyType.RSA.name(), false))
////            assert lastLine.contains('END RSA PRIVATE KEY')
//            lines.remove(0)
//            lines.remove(lines.size() - 1)
//            String string = lines.join('')
//            byte[] decodeBase64 = Base64.decodeBase64(string)
//            if (type == null) {
//                type = KeyType.RSA.name()
//            }
//            return loadPrivateKey(decodeBase64, type, provider)
        }
//        if (firstLine.contains( 'BEGIN DSA PRIVATE KEY')) {
        if (firstLine.contains(buildPrivateKeyString(KeyType.DSA.name(), true))) {
            return loadKeyPrivate1(bytes, KeyType.DSA.name(), provider)
//            String lastLine = lines.last()
//            assert lastLine.contains(buildBeginString(KeyType.DSA.name(), false))
////            assert lastLine.contains('END DSA PRIVATE KEY')
//            lines.remove(0)
//            lines.remove(lines.size() - 1)
//            String string = lines.join('')
//            byte[] decodeBase64 = Base64.decodeBase64(string)
//            if (type == null) {
//                type = KeyType.DSA.name()
//            }
//            return loadPrivateKey(decodeBase64, type, provider)
        }
        if (firstLine.contains(buildPrivateKeyString('OPENSSH', true))) {
            Iterable<KeyPair> identities = SecurityUtils.loadKeyPairIdentities(null, null, new ByteArrayInputStream(bytes), FilePasswordProvider.EMPTY)
            Iterator<KeyPair> iterator = identities.iterator()
            assert iterator.hasNext()
            KeyPair keyPair = iterator.next()
            return keyPair.getPrivate()
        }
//        if (firstLine.contains('BEGIN PUBLIC KEY')) {
        if (firstLine.contains(buildBeginEndString(PemContent.PUBLIC_KEY.customName, true))) {
            byte[] decodeBase64 = readDecoded(bytes, 'BEGIN ' + PemContent.PUBLIC_KEY.customName, 'END ' + PemContent.PUBLIC_KEY.customName)
//            String lastLine = lines.last()
//            assert lastLine.contains('END PUBLIC KEY')
//            lines.remove(0)
//            lines.remove(lines.size() - 1)
//            String string = lines.join('')
//            byte[] decodeBase64 = Base64.decodeBase64(string)
            return loadPublicKey(decodeBase64, type, provider)
        }
        throw new Exception("unkown type")
    }

    static String buildPrivateKeyString(String keyType, boolean begin) {
//        String fistw = begin ? "BEGIN" : "END"
//        return "${fistw} ${keyType} PRIVATE KEY"
        buildBeginEndString("${keyType} "+PemContent.PRIVATE_KEY.customName, begin)
    }

    static String buildBeginEndString(String suffix, boolean begin) {
        String fistw = begin ? "BEGIN" : "END"
//        String privateKS = privateK?"PRIVATE":"PUBLIC"
        return "${fistw} ${suffix}"
    }

    static byte[] readDecoded2(byte[] bytes, String suffix) {
        String begin = buildBeginEndString(suffix, true)
        String end = buildBeginEndString(suffix, false)
        readDecoded(bytes, begin, end)
    }

    static byte[] readDecoded(byte[] bytes, String begin, String end) {
        String text = new String(bytes, charset1)
        List<String> lines = text.readLines()
        String firstLine = lines[0]
        assert firstLine.contains(begin)
        String lastLine = lines.last()
        assert lastLine.contains(end)
//            assert lastLine.contains('END DSA PRIVATE KEY')
        lines.remove(0)
        lines.remove(lines.size() - 1)
        String string = lines.join('')
        byte[] decodeBase64 = Base64.decodeBase64(string)
        return decodeBase64
    }

    static Key loadKeyPrivate1(byte[] bytes, String type, Provider provider) {
        byte[] decodeBase64 = readDecoded2(bytes, "${type} "+PemContent.PRIVATE_KEY.customName)
//        byte[] decodeBase64=readDecoded(bytes,buildBeginString(type, true),buildBeginString(type, false))
        return loadPrivateKey(decodeBase64, type, provider)
    }



    @Deprecated
    static String savePrivateKey(PrivateKey key) {
        return CertificateSaverToFile.savePrivateKey1Pem(key)
    }

    static PrivateKey loadPrivateKey(byte[] keyBytes, String keyType, Provider provider) {
        if (keyType == null) {
            throw new Exception("set key keyType")
        }
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf;
        if (provider == null) {
            kf = KeyFactory.getInstance(keyType);
        } else {
            kf = KeyFactory.getInstance(keyType, provider);
        }
        PrivateKey privateKey = kf.generatePrivate(spec);
        return privateKey;
    }

    static PublicKey loadPublicKey(byte[] keyBytes, String type, Provider provider) {
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf;
        if (provider == null) {
            kf = KeyFactory.getInstance(type);
        } else {
            kf = KeyFactory.getInstance(type, provider);
        }
        PublicKey publicKey = kf.generatePublic(spec);
        return publicKey;
    }

    static byte[] saveX509Certificate(X509Certificate cert1) {
        return CertificateSaverToFile.saveX509CertificateInDerFormat(cert1)
    }

    static X509Certificate loadX509Certificate(byte[] bytes) {
        return loadX509Certificate2(bytes, JceProviderType.SUN);
    }

    public static String X509 = "X.509"

    static X509Certificate loadX509Certificate2(byte[] bytes, JceProviderType jceProviderType) {
        CertificateFactory fact = CertificateFactory.getInstance(X509, jceProviderType.createProvider());
        ByteArrayInputStream bais = new ByteArrayInputStream(bytes)
        X509Certificate certificate = fact.generateCertificate(bais) as X509Certificate;
        bais.close()
        return certificate
    }


    static Provider[] receiveProviders() {
        return Security.getProviders();
    }


    public static Map<String, Set<String>> securityServices;

    public static Map<String, Set<String>> getSecurityServices() {
        if (securityServices != null) {
            return securityServices;
        }
        final Map<String, Set<String>> result = new TreeMap();
        final Provider[] providers = Security.getProviders();
        for (final Provider provider : providers) {
            final Set<String> keys = (Set) provider.keySet();
            for (String key : keys) {
                key = key.split(" ")[0];
                if (key.startsWith("Alg.Alias.")) {
                    key = key.substring(10);
                }
                final int ix = key.indexOf('.');
                final String name = key.substring(0, ix);
                try {
                    final Set<String> list = (Set) JrrUtilitiesMapBuilder.buildObject(result, name, JrrUtilitiesMapBuilder.constructorTreeSet);
                    final String value = key.substring(ix + 1);
                    list.add(value);
                } catch (final Exception e) {
                    throw new Error(e);
                }
            }
        }
        securityServices = result;
        return result;
    }


}
