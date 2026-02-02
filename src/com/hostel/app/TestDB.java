package com.hostel.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TestDB {
    private static final String URL = "jdbc:oracle:thin:@127.0.0.1:1521:XE";
    private static final String USERNAME = "system";
    private static final String PASSWORD = "717823f253";
    
    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            // Load Oracle driver
            Class.forName("oracle.jdbc.driver.OracleDriver");
            System.out.println("Driver loaded successfully.");
            
            // Test connection
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("✅ CONNECTION SUCCESSFUL!");
            System.out.println("Connected to: " + conn.getCatalog());
            
            // Test query
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT 'Database Working!' AS status FROM DUAL");
            
            while (rs.next()) {
                System.out.println("✅ Test Query: " + rs.getString("status"));
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Oracle JDBC Driver not found in classpath!");
            System.out.println("Add ojdbc8.jar to your Eclipse project.");
        } catch (SQLException e) {
            System.out.println("❌ DATABASE ERROR: " + e.getMessage());
            System.out.println("Listener running? Check: lsnrctl status");
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Ignore close errors
            }
        }
    }
}
