package net.sf.jremoterun.utilities.nonjdk.net.ssl

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI;

import java.util.logging.Logger;

@CompileStatic
interface SslConnectionInspectI {

    void prepare();

    void check(String hostName, int port)

    SocketI getSocketWrapper()

    String getDebugInfo()

}
