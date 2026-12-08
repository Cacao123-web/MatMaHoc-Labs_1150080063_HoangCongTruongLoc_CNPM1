package week_04;

import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class frm_Menu extends JFrame {
    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 4 - Diffie-Hellman và Socket");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        JLabel title = new JLabel("LAB 4 - DIFFIE-HELLMAN VÀ TCP SOCKET");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBounds(22, 18, 600, 40);
        add(title);
        JLabel instruction = new JLabel("Chọn form cần mở (có thể mở nhiều form cùng lúc):");
        instruction.setBounds(22, 67, 600, 26);
        add(instruction);
        addMenuButton("4.1 Alice", 20, 110, () -> new frm_Alice().setVisible(true));
        addMenuButton("4.1 Bob", 230, 110, () -> new frm_Bob().setVisible(true));
        addMenuButton("4.1 DESCS", 440, 110, () -> new frm_DESCS().setVisible(true));
        addMenuButton("4.2 Socket Server", 20, 155,
                () -> new frm_socket_Server().setVisible(true));
        addMenuButton("4.2 Socket Client", 230, 155,
                () -> new frm_socket_Client().setVisible(true));
        addMenuButton("Kết nối SQL Server", 440, 155,
                () -> new frm_KetNoiSQL().setVisible(true));
        addMenuButton("Xem lịch sử", 20, 200, () -> new frm_LichSu().setVisible(true));
        setSize(690, 300);
    }

    private void addMenuButton(String text, int x, int y, Runnable action) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 200, 32);
        button.addActionListener(event -> action.run());
        add(button);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
