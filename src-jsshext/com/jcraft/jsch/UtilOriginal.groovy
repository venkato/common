package com.jcraft.jsch

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils;
import java.util.logging.Logger;

@CompileStatic
class UtilOriginal {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    static byte[]  getPrivateKey( KeyPair kpair) {
        return kpair.getPrivateKey()
    }

    static byte[]  getKeyTypeName( KeyPair kpair) {
        return kpair.getKeyTypeName()
    }

    static String  byte2str(byte[] b) {
        return Util.byte2str(b)
    }


}
