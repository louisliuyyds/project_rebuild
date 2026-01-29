package datenbank;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Supabaseverbindung {

    private static String URL;
    private static String USER;
    private static String PASSWORD;

    static {
        loadConfig();
    }

    private static void loadConfig() {
        Properties props = new Properties();

        try (InputStream input = Supabaseverbindung.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                System.out.println("配置文件 config.properties 未找到，请从 config.properties.example 复制");
            } else {
                props.load(input);
                URL = props.getProperty("db.url");
                USER = props.getProperty("db.user");
                PASSWORD = props.getProperty("db.password");
            }
        } catch (Exception e) {
            System.err.println("加载配置文件失败: " + e.getMessage());
        }

        if (URL == null || URL.isEmpty()) {
            URL = System.getenv("DB_URL");
        }
        if (USER == null || USER.isEmpty()) {
            USER = System.getenv("DB_USER");
        }
        if (PASSWORD == null || PASSWORD.isEmpty()) {
            PASSWORD = System.getenv("DB_PASSWORD");
        }

        if (URL == null || USER == null || PASSWORD == null) {
            throw new RuntimeException("数据库配置未正确设置！请创建 config.properties 文件或设置环境变量。");
        }
    }

    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Verbindung erfolgreich!");
        } catch (SQLException e) {
            System.err.println("Fehler bei der Verbindung: " + e.getMessage());
        }
        return conn;
    }

    public static String getUrl() {
        return URL;
    }

    public static String getUser() {
        return USER;
    }
}
