package week_04;

import java.awt.Font;
import java.net.InetSocketAddress;
import java.net.Socket;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

public class frm_socket_Client extends JFrame {
    private JTextField txt_host;
    private JTextField txt_port;
    private JTextArea txt_message;
    private JTextArea txt_log;
    private JLabel lbl_status;
    private JButton btn_connect;
    private JButton btn_disconnect;
    private JButton btn_send;
    private SocketProtocol.Channel channel;
    private boolean busy;

    public frm_socket_Client() {
        initComponents();
        setLocationRelativeTo(null);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                closeChannel();
            }
        });
    }

    private void initComponents() {
        setTitle("Socket Client - DH + AES-GCM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        JLabel title = new JLabel("TCP SOCKET CLIENT (DIFFIE HELLMAN + AES-GCM)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(20, 12, 700, 34);
        add(title);
        add(new JLabel("Server IP:")).setBounds(20, 58, 80, 24);
        txt_host = new JTextField("127.0.0.1");
        txt_host.setBounds(100, 56, 180, 28);
        add(txt_host);
        add(new JLabel("Port:")).setBounds(300, 58, 45, 24);
        txt_port = new JTextField("12345");
        txt_port.setBounds(345, 56, 90, 28);
        add(txt_port);
        btn_connect = new JButton("Connect");
        btn_connect.setBounds(450, 55, 120, 30);
        btn_connect.addActionListener(event -> connect());
        add(btn_connect);
        btn_disconnect = new JButton("Disconnect");
        btn_disconnect.setBounds(580, 55, 130, 30);
        btn_disconnect.addActionListener(event -> disconnect());
        add(btn_disconnect);
        add(new JLabel("Thông điệp:")).setBounds(20, 98, 680, 24);
        txt_message = new JTextArea(3, 70);
        txt_message.setLineWrap(true);
        txt_message.setWrapStyleWord(true);
        add(scroll(txt_message, 20, 124, 700, 85));
        btn_send = new JButton("Send to Server");
        btn_send.setBounds(20, 220, 165, 32);
        btn_send.addActionListener(event -> send());
        add(btn_send);
        add(new JLabel("Nhật ký phía Client:")).setBounds(20, 264, 680, 24);
        txt_log = new JTextArea();
        txt_log.setEditable(false);
        txt_log.setLineWrap(true);
        add(scroll(txt_log, 20, 290, 700, 150));
        lbl_status = new JLabel("Chưa kết nối.");
        lbl_status.setBounds(20, 450, 700, 28);
        add(lbl_status);
        setSize(760, 540);
    }

    private void connect() {
        if (busy) {
            return;
        }
        String host = txt_host.getText().trim();
        final int port;
        try {
            port = Integer.parseInt(txt_port.getText().trim());
            if (host.isEmpty() || port < 1 || port > 65535) {
                throw new IllegalArgumentException("Nhập địa chỉ máy chủ và Port 1 - 65535.");
            }
        } catch (RuntimeException ex) {
            showError(ex);
            return;
        }
        setBusy(true);
        lbl_status.setText("Đang kết nối...");
        new SwingWorker<SocketProtocol.Channel, Void>() {
            @Override
            protected SocketProtocol.Channel doInBackground() throws Exception {
                Socket socket = new Socket();
                try {
                    socket.connect(new InetSocketAddress(host, port), 5_000);
                    return SocketProtocol.client(socket);
                } catch (Exception ex) {
                    socket.close();
                    throw ex;
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    channel = get();
                    txt_log.append("Đã kết nối " + host + ":" + port
                            + " | vân tay khóa AES = " + channel.keyFingerprint() + "\n");
                    btn_connect.setEnabled(false);
                    btn_send.setEnabled(true);
                    btn_disconnect.setEnabled(true);
                    lbl_status.setText("Đã kết nối. "
                            + HistoryDao.tryInsert("Client", "CONNECT " + host + ":" + port,
                                    "SUCCESS"));
                } catch (Exception ex) {
                    HistoryDao.tryInsert("Client", "CONNECT", "FAIL");
                    lbl_status.setText("Kết nối thất bại.");
                    showError(new Exception("Không kết nối được (Server đã Start chưa?): "
                            + rootMessage(ex), ex));
                }
            }
        }.execute();
    }

    private void send() {
        if (busy || channel == null) {
            return;
        }
        String message = txt_message.getText();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập thông điệp.");
            return;
        }
        SocketProtocol.Channel current = channel;
        setBusy(true);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return current.send(message);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    txt_log.append("Đã gửi ciphertext: " + get() + "\n");
                    lbl_status.setText("Đã gửi " + message.length() + " ký tự. "
                            + HistoryDao.tryInsert("Client", "SEND", "SUCCESS"));
                } catch (Exception ex) {
                    HistoryDao.tryInsert("Client", "SEND", "FAIL");
                    showError(new Exception(rootMessage(ex), ex));
                }
            }
        }.execute();
    }

    private void disconnect() {
        if (busy || channel == null) {
            return;
        }
        SocketProtocol.Channel current = channel;
        channel = null;
        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                current.close();
                return null;
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    get();
                    finishDisconnect();
                } catch (Exception ex) {
                    finishDisconnect();
                    showError(new Exception("Không thể đóng kết nối: " + rootMessage(ex), ex));
                }
            }
        }.execute();
    }

    private void closeChannel() {
        SocketProtocol.Channel current = channel;
        channel = null;
        if (current != null) {
            try {
                current.close();
            } catch (java.io.IOException ex) {
                System.err.println("Lỗi đóng socket: " + ex.getMessage());
            }
        }
    }

    private void finishDisconnect() {
        txt_log.append("Đã ngắt kết nối.\n");
        btn_connect.setEnabled(true);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
        lbl_status.setText("Đã ngắt kết nối. "
                + HistoryDao.tryInsert("Client", "DISCONNECT", "SUCCESS"));
    }

    private void setBusy(boolean value) {
        busy = value;
        btn_connect.setEnabled(!value && channel == null);
        btn_send.setEnabled(!value && channel != null);
        btn_disconnect.setEnabled(!value && channel != null);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private static String rootMessage(Exception ex) {
        Throwable cause = ex;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage() == null ? cause.toString() : cause.getMessage();
    }

    private static JScrollPane scroll(JTextArea area, int x, int y, int width, int height) {
        JScrollPane pane = new JScrollPane(area);
        pane.setBounds(x, y, width, height);
        return pane;
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frm_socket_Client().setVisible(true));
    }
}
