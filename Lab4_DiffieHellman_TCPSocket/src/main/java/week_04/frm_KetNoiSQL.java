package week_04;

import java.awt.Font;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

public class frm_KetNoiSQL extends JFrame {
    private JTextField txt_server;
    private JTextField txt_port;
    private JTextField txt_database;
    private JTextField txt_user;
    private JPasswordField txt_password;
    private JButton btn_test;
    private JButton btn_history;
    private JLabel lbl_status;

    public frm_KetNoiSQL() {
        initComponents();
        setLocationRelativeTo(null);
        btn_history.setEnabled(false);
    }

    private void initComponents() {
        setTitle("Kết nối Microsoft SQL Server");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        JLabel title = new JLabel("KẾT NỐI MICROSOFT SQL SERVER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(20, 15, 520, 36);
        add(title);
        add(new JLabel("Server:")).setBounds(20, 68, 110, 25);
        txt_server = new JTextField("127.0.0.1");
        txt_server.setBounds(145, 66, 350, 28);
        add(txt_server);
        add(new JLabel("Port:")).setBounds(20, 108, 110, 25);
        txt_port = new JTextField("14333");
        txt_port.setBounds(145, 106, 160, 28);
        add(txt_port);
        add(new JLabel("Database:")).setBounds(20, 148, 110, 25);
        txt_database = new JTextField("LAB4_DHSocket");
        txt_database.setBounds(145, 146, 350, 28);
        add(txt_database);
        add(new JLabel("User:")).setBounds(20, 188, 110, 25);
        txt_user = new JTextField("lab4_user");
        txt_user.setBounds(145, 186, 350, 28);
        add(txt_user);
        add(new JLabel("Password:")).setBounds(20, 228, 110, 25);
        txt_password = new JPasswordField();
        txt_password.setBounds(145, 226, 350, 28);
        add(txt_password);
        btn_test = new JButton("Test Connection");
        btn_test.setBounds(20, 275, 175, 32);
        btn_test.addActionListener(event -> testConnection());
        add(btn_test);
        btn_history = new JButton("Xem lịch sử");
        btn_history.setBounds(210, 275, 145, 32);
        btn_history.addActionListener(event -> new frm_LichSu().setVisible(true));
        add(btn_history);
        lbl_status = new JLabel("Chưa kết nối.");
        lbl_status.setBounds(20, 325, 520, 55);
        add(lbl_status);
        setSize(580, 435);
    }

    private void testConnection() {
        char[] password = txt_password.getPassword();
        btn_test.setEnabled(false);
        lbl_status.setText("Đang kiểm tra kết nối...");
        try {
            DbConfig.set(txt_server.getText().trim(),
                    Integer.parseInt(txt_port.getText().trim()),
                    txt_database.getText().trim(), txt_user.getText().trim(), password);
        } catch (Exception ex) {
            Arrays.fill(password, '\0');
            btn_test.setEnabled(true);
            DbConfig.clear();
            lbl_status.setText("Kết nối thất bại: " + ex.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
        }

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return DbConfig.test();
            }

            @Override
            protected void done() {
                btn_test.setEnabled(true);
                try {
                    lbl_status.setText("<html>" + get() + "</html>");
                    btn_history.setEnabled(true);
                    HistoryDao.tryInsert("SQL", "TEST_CONNECTION", "SUCCESS");
                } catch (Exception ex) {
                    DbConfig.clear();
                    btn_history.setEnabled(false);
                    lbl_status.setText("<html>Kết nối thất bại: "
                            + rootMessage(ex) + "</html>");
                    HistoryDao.tryInsert("SQL", "TEST_CONNECTION", "FAIL");
                }
            }
        }.execute();
    }

    private static String rootMessage(Exception ex) {
        Throwable cause = ex;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage() == null ? cause.toString() : cause.getMessage();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frm_KetNoiSQL().setVisible(true));
    }
}
