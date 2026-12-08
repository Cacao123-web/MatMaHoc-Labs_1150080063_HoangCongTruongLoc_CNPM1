package week_04;

import java.awt.Font;
import java.security.KeyPair;
import java.security.PublicKey;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class frm_Alice extends JFrame {
    private KeyPair myKeys;
    private PublicKey peerKey;
    private byte[] secret;
    private JTextArea txt_mykey;
    private JTextArea txt_peerkey;
    private JTextArea txt_secret;
    private JTextField txt_fingerprint;
    private JTextField txt_deskey;
    private JLabel lbl_status;

    public frm_Alice() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Alice - Diffie-Hellman");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        JLabel title = label("ALICE - TRAO ĐỔI KHÓA DIFFIE HELLMAN", 18, true);
        title.setBounds(20, 12, 700, 32);
        add(title);
        JButton btn_generate = button("Alice's Key Generate");
        btn_generate.setBounds(20, 55, 205, 30);
        btn_generate.addActionListener(e -> generateKey());
        add(btn_generate);
        add(label("→ lưu data_lab4\\A.pub", 12, false)).setBounds(245, 58, 280, 24);
        add(label("Alice public key:", 12, false)).setBounds(20, 92, 160, 22);
        txt_mykey = area(false, 2);
        add(scroll(txt_mykey, 20, 116, 700, 54));
        JButton btn_display = button("Bob's Key Display");
        btn_display.setBounds(20, 180, 205, 30);
        btn_display.addActionListener(e -> displayPeerKey());
        add(btn_display);
        add(label("← đọc data_lab4\\B.pub", 12, false)).setBounds(245, 184, 280, 22);
        add(label("Bob public key:", 12, false)).setBounds(20, 218, 160, 22);
        txt_peerkey = area(false, 2);
        add(scroll(txt_peerkey, 20, 242, 700, 54));
        JButton btn_secret = button("Make Secret Key");
        btn_secret.setBounds(20, 306, 205, 30);
        btn_secret.addActionListener(e -> makeSecret());
        add(btn_secret);
        add(label("Shared secret:", 12, false)).setBounds(20, 344, 160, 22);
        txt_secret = area(false, 2);
        add(scroll(txt_secret, 20, 368, 700, 54));
        add(label("Vân tay SHA-256:", 12, false)).setBounds(20, 432, 160, 24);
        txt_fingerprint = field(false);
        txt_fingerprint.setBounds(160, 430, 210, 28);
        add(txt_fingerprint);
        add(label("(so sánh với form bên kia: phải giống nhau)", 12, false))
                .setBounds(385, 432, 340, 24);
        JButton btn_encryptkey = button("Encrypt Secret Key");
        btn_encryptkey.setBounds(20, 470, 205, 30);
        btn_encryptkey.addActionListener(e -> saveDesKey());
        add(btn_encryptkey);
        add(label("→ tạo khóa DES, lưu data_lab4\\A.txt", 12, false))
                .setBounds(245, 474, 350, 22);
        add(label("Khóa DES (HEX):", 12, false)).setBounds(20, 512, 140, 24);
        txt_deskey = field(false);
        txt_deskey.setBounds(160, 510, 210, 28);
        add(txt_deskey);
        lbl_status = new JLabel("Sẵn sàng.");
        lbl_status.setBounds(20, 550, 700, 36);
        add(lbl_status);
        setSize(760, 640);
    }

    private void generateKey() {
        try {
            myKeys = CryptoUtil.generateDhKeyPair();
            LocalExchange.savePublicKey("A.pub", myKeys.getPublic());
            txt_mykey.setText(CryptoUtil.toBase64(myKeys.getPublic().getEncoded()));
            txt_mykey.setCaretPosition(0);
            secret = null;
            txt_secret.setText("");
            txt_fingerprint.setText("");
            txt_deskey.setText("");
            lbl_status.setText("Đã tạo khóa Alice, lưu " + LocalExchange.path("A.pub") + " "
                    + HistoryDao.tryInsert("Alice", "GENERATE_KEY", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Alice", "GENERATE_KEY", "FAIL");
            showError(ex);
        }
    }

    private void displayPeerKey() {
        try {
            peerKey = LocalExchange.loadPublicKey("B.pub");
            txt_peerkey.setText(CryptoUtil.toBase64(peerKey.getEncoded()));
            txt_peerkey.setCaretPosition(0);
            lbl_status.setText("Đã đọc khóa công khai của Bob. "
                    + HistoryDao.tryInsert("Alice", "READ_B.PUB", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Alice", "READ_B.PUB", "FAIL");
            showError(ex);
        }
    }

    private void makeSecret() {
        if (myKeys == null || peerKey == null) {
            JOptionPane.showMessageDialog(this,
                    "Cần bấm Alice's Key Generate và Bob's Key Display trước.");
            return;
        }
        try {
            secret = CryptoUtil.sharedSecret(myKeys.getPrivate(), peerKey);
            txt_secret.setText(CryptoUtil.toHex(secret));
            txt_secret.setCaretPosition(0);
            txt_fingerprint.setText(CryptoUtil.fingerprint(secret));
            lbl_status.setText("Bí mật chung " + secret.length + " byte. "
                    + HistoryDao.tryInsert("Alice", "MAKE_SECRET", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Alice", "MAKE_SECRET", "FAIL");
            showError(ex);
        }
    }

    private void saveDesKey() {
        if (secret == null) {
            JOptionPane.showMessageDialog(this, "Hãy bấm Make Secret Key trước.");
            return;
        }
        try {
            String key = CryptoUtil.toHex(CryptoUtil.deriveDesKey(secret));
            LocalExchange.saveText("A.txt", key);
            txt_deskey.setText(key);
            lbl_status.setText("Đã lưu khóa DES vào " + LocalExchange.path("A.txt") + " "
                    + HistoryDao.tryInsert("Alice", "SAVE_A.TXT", "SUCCESS"));
        } catch (Exception ex) {
            HistoryDao.tryInsert("Alice", "SAVE_A.TXT", "FAIL");
            showError(ex);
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

    private static JButton button(String text) {
        return new JButton(text);
    }

    private static JTextArea area(boolean editable, int rows) {
        JTextArea area = new JTextArea(rows, 60);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(editable);
        return area;
    }

    private static JTextField field(boolean editable) {
        JTextField field = new JTextField();
        field.setEditable(editable);
        return field;
    }

    private static JScrollPane scroll(JTextArea area, int x, int y, int width, int height) {
        JScrollPane pane = new JScrollPane(area);
        pane.setBounds(x, y, width, height);
        return pane;
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frm_Alice().setVisible(true));
    }
}
