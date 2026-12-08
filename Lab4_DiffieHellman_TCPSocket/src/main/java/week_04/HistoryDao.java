package week_04;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/** Chỉ lưu metadata thao tác, không lưu nội dung thông điệp hoặc vật liệu khóa. */
public final class HistoryDao {
    private HistoryDao() {
    }

    public static void insert(String actor, String action, String result) throws SQLException {
        String sql = "INSERT INTO dbo.EventHistory(actor, action_name, result_status) "
                + "VALUES (?, ?, ?)";
        try (Connection connection = DbConfig.open();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, actor);
            statement.setString(2, action.length() > 100 ? action.substring(0, 100) : action);
            statement.setString(3, result);
            statement.executeUpdate();
        }
    }

    public static String tryInsert(String actor, String action, String result) {
        if (!DbConfig.isReady()) {
            return "(Chưa kết nối SQL Server - sự kiện chưa lưu)";
        }
        try {
            insert(actor, action, result);
            return "(Đã lưu lịch sử SQL Server)";
        } catch (SQLException ex) {
            return "(Lỗi lưu lịch sử: " + ex.getMessage() + ")";
        }
    }

    public static DefaultTableModel emptyModel() {
        return new DefaultTableModel(
                new Object[]{"ID", "Thời gian", "Tác nhân", "Thao tác", "Kết quả"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static DefaultTableModel loadLatest(int top) throws SQLException {
        if (top < 1 || top > 500) {
            throw new IllegalArgumentException("Số dòng phải nằm trong khoảng 1 - 500.");
        }
        DefaultTableModel model = emptyModel();
        String sql = "SELECT TOP (?) id, event_time, actor, action_name, result_status "
                + "FROM dbo.EventHistory ORDER BY id DESC";
        try (Connection connection = DbConfig.open();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, top);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    model.addRow(new Object[]{rows.getLong(1), rows.getTimestamp(2),
                        rows.getString(3), rows.getString(4), rows.getString(5)});
                }
            }
        }
        return model;
    }
}
