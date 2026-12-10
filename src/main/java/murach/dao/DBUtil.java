package murach.dao;

import java.sql.*;

public class DBUtil {

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("org.postgresql.Driver");

        String dbURL = System.getenv("DB_URL");
        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (dbURL == null || dbURL.isEmpty()) {
            dbURL = "jdbc:postgresql://localhost:5432/murach";
            username = "postgres";
            password = "omgclqjztr";
        }

        return DriverManager.getConnection(dbURL, username, password);
    }

    public static void closeStatement(Statement s) {
        try {
            if (s != null) {
                s.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void closeConnection(Connection c) {
        try {
            if (c != null) {
                c.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}
