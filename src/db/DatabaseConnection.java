package db;

import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:contacts.db";

    public static Connection connect() {
        try {
            Connection conn = DriverManager.getConnection(URL);
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS contacts (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "name TEXT NOT NULL," +
                         "phone TEXT NOT NULL," +
                         "category TEXT NOT NULL)");
            return conn;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
