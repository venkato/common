package net.sf.jremoterun.utilities.nonjdk.crypto.enums

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.enumutils.EnumNameProvider;

import java.util.logging.Logger;

@CompileStatic
enum PemContent implements EnumNameProvider{
    CERTIFICATE,
    PRIVATE_KEY,
    // RSA PUBLIC KEY, DSA PUBLIC KEY
    PUBLIC_KEY,
    ;


    String customName;

    PemContent() {
        this.customName = name().replace('_',' ')
    }
}
