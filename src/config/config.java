/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 *
 * @author USER16
 */
public class config {

    public static Connection connectDB() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not on classpath. Add sqlite-jdbc to the project libraries.", e);
        }

        Path dbPath = Paths.get(System.getProperty("user.dir"), "hays.db");
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath.toString());
        ensureSchema(conn);
        return conn;
    }

    private static void ensureSchema(Connection conn) throws SQLException {
        if (!columnExists(conn, "tbl_acc", "status")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("ALTER TABLE tbl_acc ADD COLUMN status TEXT NOT NULL DEFAULT 'pending'");
            }
        }
    }

    private static boolean columnExists(Connection conn, String table, String column) throws SQLException {
        String sql = "PRAGMA table_info(" + table + ")";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String name = rs.getString("name");
                if (column.equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }
}
