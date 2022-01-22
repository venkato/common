package net.sf.jremoterun.utilities.nonjdk.tcpmon.webclient

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.net.proxynew.ProxyHostInfo
import net.sf.jremoterun.utilities.nonjdk.net.ssl.SslConnectionInspect
import net.sf.jremoterun.utilities.nonjdk.net.ssl.SslConnectionInspectI;

import java.util.logging.Logger;

@CompileStatic
class ConnectionRequest {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public String host;
    public int port=-1;
    public Integer timeout;
    public boolean isSsl = false;

    public SslConnectionInspectI sslConnectionInspect = new SslConnectionInspect()

    public int readUntruncatedBytesDisplay =8000
    public int readTruncatedBytesDisplay =50

    @Override
    String toString() {
        return "${host}:${port}"
    }

    int bytesToDisplay(int readCount, HttpConnection httpConnection){
        if(httpConnection.totalBytesReceived<readUntruncatedBytesDisplay){
            return  readCount
        }
        return Math.min(readCount,readTruncatedBytesDisplay)
    }

}
