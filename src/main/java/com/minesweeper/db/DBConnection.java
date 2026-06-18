package com.minesweeper.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/minesweeper?sslMode=DISABLED&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=utf8";
    private static final String USER = "root";
    private static final String PASS = "root";
    private static boolean available = false;

    public static void init() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
                available = true;
                System.out.println("MySQL 连接成功");
            }
        } catch (Exception e) {
            System.err.println("MySQL 连接失败: " + e.getMessage());
            available = false;
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!available) throw new SQLException("数据库未连接");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static boolean isAvailable() {
        return available;
    }

    public static void close() {
        available = false;
    }
}
