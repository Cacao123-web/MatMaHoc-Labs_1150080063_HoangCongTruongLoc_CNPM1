package week_04;

import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class frm_DESCS extends JFrame {
    private JTextField txt_key;
    private JTextArea txt_plaintext;
    private JTextArea txt_ciphertext;
    private JLabel lbl_status;

    public frm_DESCS() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("DESCS - DES với khóa Diffie-Hellman");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        JLabel title = label("MÃ HÓA DES BẰNG KHÓA CHUNG DIFFIE-HELLMAN", 18, true);
        title.setBounds(20, 12, 740, 34);
        add(title);
        add(label("Key (HEX):", 12, false)).setBounds(20, 58, 100, 25);
        txt_key = new JTextField();
        txt_key.setBounds(130, 56, 240, 28);
        add(txt_key);
        JButton btn_alicekey = new JButton("Open Alice's Key");
        btn_alicekey.setBounds(390, 55, 175, 30);
        btn_alicekey.addActionListener(e -> openKey("A.txt", "Alice"));
        add(btn_alicekey);
        JButton btn_bobkey = new JButton("Open Bob's Key");
        btn_bobkey.setBounds(575, 55, 175, 30);
        btn_bobkey.addActionListener(e -> openKey("B.txt", "Bob"));
        add(btn_bobkey);
        add(label("Plaintext:", 12, false)).setBounds(20, 100, 120, 22);
        txt_plaintext = new JTextArea(3, 70);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);
        add(scroll(txt_plaintext, 20, 124, 730, 100));
        add(label("Ciphertext:", 12, false)).setBounds(20, 235, 120, 22);
        txt_ciphertext = new JTextArea(3, 70);
        txt_ciphertext.setLineWrap(true);
        txt_ciphertext.setWrapStyleWord(true);
        add(scroll(txt_ciphertext, 20, 259, 730, 100));
        JButton btn_encrypt = new JButton("Encrypt");
        btn_encrypt.setBounds(20, 375, 120, 32);
        btn_encrypt.addActionListener(e -> encrypt());
        add(btn_encrypt);
        JButton btn_decrypt = new JButton("Decrypt");
        btn_decrypt.setBounds(150, 375, 120, 32);
        btn_decrypt.addActionListener(e -> decrypt());
        add(btn_decrypt);
        JButton btn_save = new JButton("Save to File");
        btn_save.setBounds(280, 375, 140, 32);
        btn_save.addActionListener(e -> saveFile());
        add(btn_save);
        JButton btn_open = new JButton("Open File");
        btn_open.setBounds(430, 375, 130, 32);
        btn_open.addActionListener(e -> openFile());
        add(btn_open);
        lbl_status = new JLabel("Bấm Open Alice's Key hoặc Open Bob's Key.");
        lbl_status.setBounds(20, 425, 730, 40);
        add(lbl_status);
        setSize(790, 520);
    }

    private void openKey(String file, String actor) {
        try {
            txt_key.setText(LocalExchange.loadText(file));
            lbl_status.setText("Đã nạp khóa DES của " + actor + " từ " + file + ".");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void encrypt() {
        try {
            txt_ciphertext.setText(CryptoUtil.encryptDes(txt_plaintext.getText(), txt_key.getText()));
            lbl_status.setText("Đã mã hóa DES. "
                    + HistoryDao.tryInsert("DESCS", "ENCRYPT", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("DESCS", "ENCRYPT", "FAIL");
            showError(ex);
        }
    }

    private void decrypt() {
        try {
            txt_plaintext.setText(CryptoUtil.decryptDes(
                    txt_ciphertext.getText(), txt_key.getText()));
            lbl_status.setText("Đã giải mã DES. "
                    + HistoryDao.tryInsert("DESCS", "DECRYPT", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("DESCS", "DECRYPT", "FAIL");
            JOptionPane.showMessageDialog(this,
                    "Giải mã thất bại (sai khóa hoặc bản mã hỏng): " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveFile() {
        String path = FileTextIO.saveText(this, txt_ciphertext, "descs_ciphertext.txt");
        if (path != null) {
            lbl_status.setText("Đã lưu: " + path);
        }
    }

    private void openFile() {
        String path = FileTextIO.openText(this, txt_ciphertext);
        if (path != null) {
            lbl_status.setText("Đã mở: " + path);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private static JLabel label(String text, int size, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        return label;
    }

    private static JScrollPane scroll(JTextArea area, int x, int y, int width, int height) {
        JScrollPane pane = new JScrollPane(area);
        pane.setBounds(x, y, width, height);
        return pane;
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frm_DESCS().setVisible(true));
    }
}
