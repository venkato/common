package net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.bcwrapper

import groovy.transform.CompileStatic
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.net.ssl.bc.SslConnectionInspectBc
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI

import java.util.logging.Logger

@CompileStatic
class SocketWrapperBC implements SocketI, AutoCloseable {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public SslConnectionInspectBc connectionInspectBc;

    SocketWrapperBC(SslConnectionInspectBc connectionInspectBc) {
        this.connectionInspectBc = connectionInspectBc
    }

    @Override
    String dumpSocketDebugInfo() {
        return ''
    }

    @Override
    void shutdownInput() {
        connectionInspectBc.close()
    }

    @Override
    void shutdownOutput() {
        connectionInspectBc.close()
    }

    @Override
    void close() {
        connectionInspectBc.close()
    }

    @Override
    InetAddress getInetAddress() {
        return connectionInspectBc.socket.getInetAddress()
    }

    @Override
    InputStream getInputStream() {
        return connectionInspectBc.tlsClientProtocol.getInputStream()
    }

    @Override
    OutputStream getOutputStream() {
        return connectionInspectBc.tlsClientProtocol.getOutputStream()
    }

    @Override
    boolean isConnected() {
        return connectionInspectBc.socket.isConnected()
    }

    @Override
    boolean isClosed() {
        return connectionInspectBc.socket.isClosed()
    }

    @Override
    SocketAddress getRemoteSocketAddress() {
        return connectionInspectBc.socket.getRemoteSocketAddress();
    }

}
