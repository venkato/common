package net.sf.jremoterun.utilities.nonjdk.net.ssl.bc

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.dateutils.DurationConstants
import net.sf.jremoterun.utilities.nonjdk.javalangutils.ObjectHolder
import net.sf.jremoterun.utilities.nonjdk.net.ssl.SslConnectionInspect
import net.sf.jremoterun.utilities.nonjdk.swing.MyTextArea
import org.apache.commons.codec.binary.Base64
import org.apache.http.auth.AUTH

import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

@CompileStatic
class HandleSslProxy implements Closeable {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();


    public long proxyMaxWait = DurationConstants.oneMin.timeInMsLong

    public SocketAcceptWrapper socketAcceptWrapper;

    public SslConnectionInspect sslConnection

    public MyTextArea inputText
    public MyTextArea outputText

    public String requestHostName
    public int requestPort
    public boolean stopRequested = false

    public boolean establishedFine = false
    public Object lock = new Object()

    public String authHeader
    public String proxyUser2
    public ObjectHolder<String> proxyPassword2
    public long sleepTime = DurationConstants.oneSec.timeInMsLong
    public String okProxyResponse = " 200 "
    public boolean logProxyRequests = true

    public byte[] bytesBuffer = new byte[10024]

    void reset() {
        stopRequested = false;
        establishedFine = false;
        requestPort = -1
        requestHostName = null
    }


    void start1() {
        try {
            start1Impl()
            log.info "start1 finished1"
        } catch (Throwable e) {
            log.warn("start1 finished with error", e)
            throw e;
        } finally {
            log.info "start1 finally"
        }
    }


    void start1Impl() {
        String responseFirst = acceptWaitProxyResponse()
        if (stopRequested) {
            return
        }
        assert responseFirst != null
        if (inputText != null) {
            inputText.appendInSwingThread(responseFirst);
        }
        responseFirst = enrichFirstRequest(responseFirst)


        while (!stopRequested) {
            if (stopRequested) {
                return
            }
            sslConnection.outNative.write(responseFirst.getBytes(StandardCharsets.US_ASCII))
            sslConnection.outNative.flush()
            String proxyResponse = waitProxyResponse()
            if (stopRequested) {
                return
            }
            assert proxyResponse != null
            if (outputText != null) {
                outputText.appendInSwingThread(proxyResponse);
            }
            socketAcceptWrapper.outNative.write(proxyResponse.getBytes(StandardCharsets.US_ASCII))
            socketAcceptWrapper.outNative.flush()
            if (isOkProxyResponse(proxyResponse)) {
                break;
            }
            responseFirst = acceptWaitProxyResponse()
            if (stopRequested) {
                return
            }
            assert responseFirst != null
            if (inputText != null) {
                inputText.appendInSwingThread(responseFirst);
            }
        }

        if (stopRequested) {
            return
        }
        if (establishedFine) {
            socketAcceptWrapper.connect()
        }
    }

    boolean isOkProxyResponse(String proxyResponse) {
        boolean b = proxyResponse.contains(okProxyResponse)
        if (b) {
            establishedFine = true
        }
        return b
    }


    String acceptWaitProxyResponse() {
        long startTime = System.currentTimeMillis()
        StringBuilder sb = new StringBuilder()
        while (!stopRequested) {
            long diff = System.currentTimeMillis() - startTime
            if (diff > proxyMaxWait) {
                throw new IOException("Proxy response timeout")
            }
            int read = socketAcceptWrapper.inNative.read(bytesBuffer)
            if (read == -1) {
                log.info "read ${read} bytes"
                throw new IOException("read ${read} bytes from proxy")
            }
            String s = new String(bytesBuffer, 0, read, StandardCharsets.US_ASCII)

            sb.append(s)
            String string1 = sb.toString()
            boolean fullyRead = string1.contains("\r\n\r\n")
            if (logProxyRequests) {
                log.info "${fullyRead} request from client: ${string1}"
            }
            if (fullyRead) {
                return string1;
            }
            synchronized (lock) {
                lock.wait(sleepTime)
            }
        }
        return null
    }

    String waitProxyResponse() {
        long startTime = System.currentTimeMillis()
        StringBuilder sb = new StringBuilder()
        while (!stopRequested) {
            long diff = System.currentTimeMillis() - startTime
            if (diff > proxyMaxWait) {
                throw new IOException("Proxy response timeout")
            }
            int read = sslConnection.inNative.read(bytesBuffer)
            String s = new String(bytesBuffer, 0, read, StandardCharsets.US_ASCII)

            sb.append(s)
            String string1 = sb.toString()
            boolean b = string1.contains("\r\n\r\n")
            if (logProxyRequests) {
                log.info "${b} proxy response: ${string1}"
            }
            if (b) {
                return string1
            }
            synchronized (lock) {
                lock.wait(sleepTime)
            }
        }
        return null
    }


//    public List<String> proxyLines = []
//    public List<String> proxyHeadersExtra = []

    @Override
    void close() throws IOException {
        stopRequested = true
        log.info "stopRequested"
        synchronized (lock) {
            lock.notifyAll()
        }
    }


    void buildAuthHeader(String proxyUser, String proxyPassword) {
        authHeader = buildAuthHeader2(proxyUser, proxyPassword)
    }

    String buildAuthHeader2(String proxyUser, String proxyPassword) {
        if (proxyUser == null) {
            return
        }
        String auth = proxyUser + ":" + proxyPassword
        byte[] encodedAuth = Base64.encodeBase64(auth.getBytes(StandardCharsets.ISO_8859_1))
        return "${AUTH.PROXY_AUTH_RESP}: Basic " + new String(encodedAuth)
    }

    void findConnectedTo(List<String> lines) {
        String[] split1 = lines[0].split(' ')[1].split(':')
        requestHostName = split1[0]
        requestPort = Integer.parseInt(split1[1])
    }

    String enrichFirstRequest(String responseFirst) {
        assert responseFirst.contains("CONNECT ")
        List<String> lines = responseFirst.readLines()
        findConnectedTo(lines)
        if (authHeader == null && proxyUser2 == null) {
            return responseFirst
        }
        String authExists = lines.find { it.contains(AUTH.PROXY_AUTH_RESP) }
        if (authExists != null) {
            log.info "auth header already exists"
            return responseFirst
        }
        lines = lines.findAll { !it.isEmpty() }
        String authHeader2
        if (authHeader == null) {
            authHeader2 = buildAuthHeader2(proxyUser2, proxyPassword2.getObject())
        } else {
            authHeader2 = authHeader
        }
        lines.add(authHeader2)
        String msg = lines.join('\r\n') + '\r\n\r\n'
        if (logProxyRequests) {
            log.info("enriched first request: ${msg}")
        }
        return msg
    }
}
