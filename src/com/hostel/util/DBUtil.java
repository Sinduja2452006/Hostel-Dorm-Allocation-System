package com.hostel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    public static Connection getDBConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            // Use 127.0.0.1 instead of localhost OR your actual IP
            String url = "jdbc:oracle:thin:@localhost:1521:xe";
            String user = "system";
            String pass = "717823f253";
            
            Connection connection = DriverManager.getConnection(url, user, pass);
            connection.setAutoCommit(false);
            return connection;
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver missing", e);
        }
    }
}

