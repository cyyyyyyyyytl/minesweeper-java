package com.minesweeper.db;

import java.sql.Connection;
import java.sql.Statement;

public class DBInitializer {
    public static void initialize() {
        if (!DBConnection.isAvailable()) return;
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS players (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) NOT NULL UNIQUE," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "total_games INT DEFAULT 0," +
                "total_wins INT DEFAULT 0)");

            stmt.execute("CREATE TABLE IF NOT EXISTS game_records (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "player_id BIGINT NOT NULL," +
                "difficulty VARCHAR(20) NOT NULL," +
                "rows_count INT NOT NULL," +
                "cols_count INT NOT NULL," +
                "mines_count INT NOT NULL," +
                "result VARCHAR(10) NOT NULL," +
                "time_spent INT NOT NULL," +
                "ai_used BOOLEAN DEFAULT FALSE," +
                "played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (player_id) REFERENCES players(id))");

            stmt.execute("CREATE TABLE IF NOT EXISTS save_games (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "player_id BIGINT NOT NULL," +
                "difficulty VARCHAR(20) NOT NULL," +
                "rows_count INT NOT NULL," +
                "cols_count INT NOT NULL," +
                "mines_count INT NOT NULL," +
                "time_spent INT NOT NULL," +
                "board_data TEXT NOT NULL," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (player_id) REFERENCES players(id))");

            System.out.println("MySQL 表初始化完成");
        } catch (Exception e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
        }
    }
}
