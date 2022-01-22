package net.sf.jremoterun.utilities.nonjdk.tcpmon;


import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils;

import java.util.logging.Logger;


@CompileStatic
public class TcpMonStatics {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();


    public final static String save = Tcpmon.getMessage("save00", "Save");
    public final static String resend = Tcpmon.getMessage("resend00", "Resend");

}
