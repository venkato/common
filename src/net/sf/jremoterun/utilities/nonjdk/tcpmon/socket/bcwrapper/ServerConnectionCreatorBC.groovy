package net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.bcwrapper

import groovy.transform.CompileStatic
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.net.ssl.bc.SslConnectionInspectBc
import net.sf.jremoterun.utilities.nonjdk.net.ssl.bc.SslConnectionInspectServerBc
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.ServerConnectionCreator
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.ServerSocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.ServerSocketWrapper

import java.util.logging.Logger

@CompileStatic
class ServerConnectionCreatorBC implements ServerConnectionCreator {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

//    public String commonName = '127.0.0.1';
    public boolean isSsl = false;
    public SslConnectionInspectServerBc serverConnectionInspect=new SslConnectionInspectServerBc();
    int initPort

    @Override
    ServerSocketI createServerSocket(int port) {
        if(isSsl){
            //serverConnectionInspect.createServerSocket(port)
            //serverConnectionInspect = new SslServerConnectionInspect()
            //return new SocketSslServerWrapper(this,serverConnectionInspect ,port)
            return new SocketSslServerWrapperBC(this,serverConnectionInspect ,port)
        }
        return new ServerSocketWrapper(new ServerSocket(port));
    }
}
