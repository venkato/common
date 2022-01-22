package net.sf.jremoterun.utilities.nonjdk.tcpmon.tcpserver;


import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils;
import net.sf.jremoterun.utilities.nonjdk.io.JrrIoUtils;
import net.sf.jremoterun.utilities.nonjdk.swing.MyTextArea;
import net.sf.jremoterun.utilities.nonjdk.swing.NameAndTextField
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.ServerSocketI
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.ServerSocketWrapper
import net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketI;
import org.fife.ui.rtextarea.RTextScrollPane;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener
import java.nio.charset.Charset;
import java.text.SimpleDateFormat
import java.util.logging.Level;
import java.util.logging.Logger;

@CompileStatic
public class TcpServer extends JPanel {

    //private static final Logger log = LogManager.getLogger();
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public JPanel mainPanel = this;

    public SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");

    private NameAndTextField portTextField = new NameAndTextField("Port", "800");


    public NameAndTextField encoding = new NameAndTextField("Encoding",
            Charset.defaultCharset().name());

    public volatile ServerSocketI serverSocket;

    public ArrayList<SocketHandler> sockets = new ArrayList();

    public MyTextArea textArea = new MyTextArea();

    private JButton clearButton = new JButton("Clear");
    private JCheckBox sslCheckBox = new JCheckBox("Ssl", false);

    private JButton closeSocketButton = new JButton("Close socket");

    private JButton restartButton = new JButton("Restart");

    private RTextScrollPane scrollPane = MyTextArea.buildRTextScrollPane(textArea);

    private Object lock = new Object();

    public TcpServer(int port) throws IOException {
        super(new BorderLayout());
        serverSocket = new ServerSocketWrapper(new ServerSocket(port));
        //textArea.append(sdf.format(new Date()) + " Listening " + port + "\n");
        textArea.setEditable(false);
        portTextField.setText(port + "");
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(portTextField);
        panel.add(sslCheckBox);
        // portTextField.setMinimumSize(new Dimension());
        panel.add(encoding);
        panel.add(clearButton);
        panel.add(closeSocketButton);
        panel.add(restartButton);
        mainPanel.add(panel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
//        textArea.setSyntaxScheme(SyntaxConstants.)
        clearButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                clearText();
            }
        });
        restartButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    restart();
                } catch (Exception e1) {
                    net.sf.jremoterun.utilities.JrrUtilitiesShowE.showException(null, e1);
                    log.log(Level.WARNING, "", e1);
                }
            }

        });
        closeSocketButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                try {
                    closeCurrentSocket();
                } catch (IOException e1) {
                    log.log(Level.WARNING, "", e1);
                    net.sf.jremoterun.utilities.JrrUtilitiesShowE.showException(null, e1);

                }

            }

        });
        clearText();
    }

    public void clearText() {
        textArea.setText("${sdf.format(new Date())} Listening ${portTextField.getText()} isSSL=${sslCheckBox.isSelected()} \n");
//        textArea.setText(sdf.format(new Date()) + " Listening " + portTextField.getText() + " " + "\n");
    }

    boolean canReuseSocket(int port, boolean std) {
        if (serverSocket.getLocalPort() == port) {
            boolean wasStd = serverSocket instanceof ServerSocketWrapper
            if (wasStd == std) {
                return true;
            }
        }
        return false;
    }


    public void restart() throws IOException {
        boolean isSsl = sslCheckBox.isSelected();
        int port2 = new Integer(portTextField.getText().trim());
        synchronized (lock) {
            if (canReuseSocket(port2, !isSsl)) {
                closeCurrentSocket();
                clearText();
                textArea.appendInSwingThread("Socket was reused\n");
            } else {

                JrrIoUtils.closeQuietly2(serverSocket, log);
                closeCurrentSocket();
                ServerSocketI serverSocket2
                if (isSsl) {
                    serverSocket2 = createSslServerSocket(port2);
                } else {
                    serverSocket2 = new ServerSocketWrapper(new ServerSocket(port2));
                }
                serverSocket = serverSocket2;
                clearText();
            }
        }
    }

    public void closeCurrentSocket() throws IOException {
        synchronized (lock) {
            for (SocketHandler socket : sockets) {
                socket.close()
            }
            sockets.clear()
        }
    }

    ServerSocketI createSslServerSocket(int port) throws IOException {
        log.info "${port} ssl server socket"
        return new net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.SocketSslServerWrapper(new net.sf.jremoterun.utilities.nonjdk.tcpmon.socket.ServerConnectionCreatorSimple(), new net.sf.jremoterun.utilities.nonjdk.net.ssl.SslServerConnectionInspect(), port);
    }

    public void run2() {
        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                Thread.currentThread().setName("Tcp server");
                try {
                    run3();
                } catch (Exception e) {
                    net.sf.jremoterun.utilities.JrrUtilitiesShowE.showException(null, e);
                    log.log(Level.WARNING, "", e);
                }
            }

        });
        thread.start();
    }

    void appendInSwingThreadWithCurrentDate(String msg) {
        textArea.appendInSwingThread(sdf.format(new Date()) + " " + msg);
    }

    public void run3() throws Exception {
        // log.info(new Date());
        while (true) {
            synchronized (lock) {
                appendInSwingThreadWithCurrentDate("Waiting next Request\n");
            }
            try {
                final SocketI socket2 = serverSocket.accept();

                SocketHandler r = new SocketHandler(socket2, this)
                synchronized (lock) {
                    sockets.add(r)
                }
                Thread thread = new Thread(r, 'Tcp server ' + socket2.getInetAddress());
                r.thread = thread
                thread.start();
            } catch (SocketException e) {
                log.log(Level.INFO, "", e);
            }
        }
    }
}
