package halisaha.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {

    private static Connection connection;
    private static String lastError;

    private DBConnection() { }

    public static synchronized Connection get() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }
        Properties p = loadProperties();
        String host = p.getProperty("db.host", "localhost");
        String port = p.getProperty("db.port", "3306");
        String name = p.getProperty("db.name", "halisaha_db");
        String user = p.getProperty("db.user", "root");
        String pass = p.getProperty("db.password", "");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?useUnicode=true&characterEncoding=UTF-8"
                + "&useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Europe/Istanbul";
        connection = DriverManager.getConnection(url, user, pass);
        return connection;
    }

    public static boolean testConnection() {
        try {
            Connection c = get();
            return c != null && !c.isClosed() && c.isValid(2);
        } catch (SQLException ex) {
            lastError = ex.getMessage();
            return false;
        }
    }

    public static String getLastError() {
        return lastError;
    }

    private static Properties loadProperties() {
        Properties p = new Properties();
        Path[] candidates = {
            Path.of("config.properties"),
            Path.of("..", "config.properties"),
            Path.of(System.getProperty("user.dir"), "config.properties")
        };
        for (Path candidate : candidates) {
            if (Files.exists(candidate)) {
                try (InputStream in = new FileInputStream(candidate.toFile())) {
                    p.load(in);
                    return p;
                } catch (IOException ignored) { }
            }
        }
        try (InputStream in = DBConnection.class.getResourceAsStream("/config.properties")) {
            if (in != null) p.load(in);
        } catch (IOException ignored) { }
        return p;
    }

    public static void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) { }
            connection = null;
        }
    }
}
