package week_04;

import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class frm_socket_Server extends JFrame {
    private JTextField txt_port;
    private JTextArea txt_log;
    private JLabel lbl_status;
    private JButton btn_start;
    private JButton btn_stop;
    private ServerWorker worker;

    public frm_socket_Server() {
        initComponents();
        setLocationRelativeTo(null);
        btn_stop.setEnabled(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent event) {
                if (worker != null) {
                    worker.stop();
                }
            }
        });
    }

    private void initComponents() {
        setTitle("Socket Server - DH + AES-GCM");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        JLabel title = new JLabel("TCP SOCKET SERVER (DIFFIE HELLMAN + AES-GCM)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(20, 12, 700, 34);
        add(title);
        add(new JLabel("Port:")).setBounds(20, 58, 60, 25);
        txt_port = new JTextField("12345");
        txt_port.setBounds(80, 56, 100, 28);
        add(txt_port);
        btn_start = new JButton("Start");
        btn_start.setBounds(200, 55, 110, 30);
        btn_start.addActionListener(event -> startServer());
        add(btn_start);
        btn_stop = new JButton("Stop");
        btn_stop.setBounds(320, 55, 110, 30);
        btn_stop.addActionListener(event -> stopServer());
        add(btn_stop);
        add(new JLabel("Nhật ký: bản mã nhận được và bản rõ sau khi giải mã"))
                .setBounds(20, 98, 700, 24);
        txt_log = new JTextArea();
        txt_log.setEditable(false);
        txt_log.setLineWrap(true);
        JScrollPane pane = new JScrollPane(txt_log);
        pane.setBounds(20, 125, 700, 320);
        add(pane);
        lbl_status = new JLabel("Server chưa chạy.");
        lbl_status.setBounds(20, 455, 700, 30);
        add(lbl_status);
        setSize(760, 545);
    }

    private void startServer() {
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port phải nằm trong khoảng 1 - 65535.");
            }
            worker = new ServerWorker(port, this::log);
            worker.start();
            btn_start.setEnabled(false);
            btn_stop.setEnabled(true);
            lbl_status.setText("Đang chạy ở cổng " + port + ". "
                    + HistoryDao.tryInsert("Server", "START " + port, "SUCCESS"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không mở được cổng: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            HistoryDao.tryInsert("Server", "START", "FAIL");
        }
    }

    private void stopServer() {
        if (worker != null) {
            worker.stop();
        }
        btn_start.setEnabled(true);
        btn_stop.setEnabled(false);
        lbl_status.setText("Đã dừng server. " + HistoryDao.tryInsert("Server", "STOP", "SUCCESS"));
    }

    private void log(String line) {
        SwingUtilities.invokeLater(() -> {
            txt_log.append(line + System.lineSeparator());
            txt_log.setCaretPosition(txt_log.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frm_socket_Server().setVisible(true));
    }
}
