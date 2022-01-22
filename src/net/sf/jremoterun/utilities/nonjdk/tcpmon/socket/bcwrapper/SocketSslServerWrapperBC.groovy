package net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.bcwrapper

import groovy.transform.CompileStatic
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.io.JrrIoUtils
import net.sf.jremoterun.utilities.nonjdk.net.ssl.SslServerConnectionInspect
import net.sf.jremoterun.utilities.nonjdk.net.ssl.bc.SslConnectionInspectBc
import net.sf.jremoterun.utilities.nonjdk.net.ssl.bc.SslConnectionInspectServerBc
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.ServerSocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketWrapper
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SslSocketWrapper

import javax.net.ssl.SSLSocket
import java.util.logging.Logger

@CompileStatic
class SocketSslServerWrapperBC implements ServerSocketI {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public ServerConnectionCreatorBC connectionCreatorSimple;
    public SslConnectionInspectServerBc client;
    public int port;

    SocketSslServerWrapperBC(ServerConnectionCreatorBC connectionCreatorSimple, SslConnectionInspectServerBc client, int port) {
        this.connectionCreatorSimple = connectionCreatorSimple
        this.client = client
        this.port = port
        client.createServerSocket(port)
    }

    @Override
    SocketI accept() {
        return client.accept()
    }

    @Override
    int getLocalPort() {
        return client.serverSocket.getLocalPort()
    }

    @Override
    void close(){
        if(client!=null) {
            JrrIoUtils.closeQuietly2(client.serverSocket, log)
        }
    }

}
