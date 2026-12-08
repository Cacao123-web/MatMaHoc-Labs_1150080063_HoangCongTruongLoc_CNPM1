package week_04;

import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;

public class frm_LichSu extends JFrame {
    private JTable tbl_history;
    private JLabel lbl_status;
    private JButton btn_refresh;

    public frm_LichSu() {
        initComponents();
        setLocationRelativeTo(null);
        tbl_history.setModel(HistoryDao.emptyModel());
        loadData();
    }

    private void initComponents() {
        setTitle("Lịch sử thao tác (SQL Server)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        JLabel title = new JLabel("LỊCH SỬ THAO TÁC - BẢNG DBO.EVENTHISTORY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(18, 12, 770, 36);
        add(title);
        tbl_history = new JTable();
        tbl_history.setFillsViewportHeight(true);
        JScrollPane pane = new JScrollPane(tbl_history);
        pane.setBounds(18, 58, 770, 300);
        add(pane);
        btn_refresh = new JButton("Tải lại");
        btn_refresh.setBounds(18, 372, 120, 32);
        btn_refresh.addActionListener(event -> loadData());
        add(btn_refresh);
        lbl_status = new JLabel("Đang tải...");
        lbl_status.setBounds(155, 372, 630, 32);
        add(lbl_status);
        setSize(830, 470);
    }

    private void loadData() {
        btn_refresh.setEnabled(false);
        lbl_status.setText("Đang tải lịch sử...");
        new SwingWorker<javax.swing.table.DefaultTableModel, Void>() {
            @Override
            protected javax.swing.table.DefaultTableModel doInBackground() throws Exception {
                return HistoryDao.loadLatest(50);
            }

            @Override
            protected void done() {
                btn_refresh.setEnabled(true);
                try {
                    tbl_history.setModel(get());
                    lbl_status.setText("Đã tải " + tbl_history.getRowCount()
                            + " dòng mới nhất từ dbo.EventHistory.");
                } catch (Exception ex) {
                    lbl_status.setText("Không đọc được lịch sử: " + rootMessage(ex));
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
        java.awt.EventQueue.invokeLater(() -> new frm_LichSu().setVisible(true));
    }
}
