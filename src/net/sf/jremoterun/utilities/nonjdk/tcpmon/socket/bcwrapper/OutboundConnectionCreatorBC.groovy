package net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.bcwrapper

import groovy.transform.CompileStatic
import net.sf.jremoterun.utilities.nonjdk.net.proxynew.ProxyHostInfo
import net.sf.jremoterun.utilities.nonjdk.net.ssl.bc.SslConnectionInspectBc
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.OutboundConnectionCreator
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketWrapper

@CompileStatic
class OutboundConnectionCreatorBC implements OutboundConnectionCreator {

    public boolean isSsl = false
    public SslConnectionInspectBc sslConnection=new SslConnectionInspectBc();


    String initHost ;
    int initPort;

    public ProxyHostInfo proxyHostInfo
    public String proxyUser
    public String proxyPassword

    @Override
    SocketI createConnection(String host, int port) {
        if(isSsl){
            sslConnection.check(host,port)
            return new SocketWrapperBC(sslConnection)
        }
        return new SocketWrapper(new Socket(host,port));
    }
}
