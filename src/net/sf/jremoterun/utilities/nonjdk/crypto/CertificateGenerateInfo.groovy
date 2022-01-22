package net.sf.jremoterun.utilities.nonjdk.crypto

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.GeneralName;

import java.util.logging.Logger;

@CompileStatic
class CertificateGenerateInfo {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public X500Name issuedCertSubject = new X500Name("CN=127.0.0.1");




    public List<GeneralName> namesss = [new GeneralName(GeneralName.dNSName, "localhost"),
                                        new GeneralName(GeneralName.iPAddress, "127.0.0.1")];



    void createDnsOnly(String hostName){
        namesss = [new GeneralName(GeneralName.dNSName, hostName)]
    }

}
