package week_04;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Thông tin kết nối chỉ được giữ trong bộ nhớ của tiến trình. */
public final class DbConfig {
    private static String server;
    private static int port;
    private static String database;
    private static String user;
    private static char[] password;

    private DbConfig() {
    }

    public static synchronized void set(String newServer, int newPort, String newDatabase,
            String newUser, char[] newPassword) {
        if (newServer == null || newServer.isBlank() || newDatabase == null
                || newDatabase.isBlank() || newUser == null || newUser.isBlank()
                || newPassword == null || newPassword.length == 0) {
            throw new IllegalArgumentException(
                    "Server, Database, User và Password không được để trống.");
        }
        if (newPort < 1 || newPort > 65535) {
            throw new IllegalArgumentException("Port phải nằm trong khoảng 1 - 65535.");
        }
        clear();
        server = newServer.trim();
        port = newPort;
        database = newDatabase.trim();
        user = newUser.trim();
        password = newPassword.clone();
    }

    public static synchronized void clear() {
        if (password != null) {
            java.util.Arrays.fill(password, '\0');
        }
        server = null;
        port = 0;
        database = null;
        user = null;
        password = null;
    }

    public static synchronized boolean isReady() {
        return server != null;
    }

    public static synchronized Connection open() throws SQLException {
        if (!isReady()) {
            throw new SQLException("Chưa cấu hình SQL Server. Hãy kiểm tra kết nối trước.");
        }
        String url = "jdbc:sqlserver://" + server + ":" + port
                + ";databaseName=" + database
                + ";encrypt=true;trustServerCertificate=true;loginTimeout=5";
        return DriverManager.getConnection(url, user, new String(password));
    }

    public static String test() throws SQLException {
        try (Connection connection = open()) {
            DatabaseMetaData metadata = connection.getMetaData();
            return "Kết nối thành công: " + metadata.getDatabaseProductName() + " "
                    + metadata.getDatabaseProductVersion() + " - database "
                    + connection.getCatalog();
        }
    }
}
