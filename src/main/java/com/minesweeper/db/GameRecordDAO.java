package com.minesweeper.db;

import com.minesweeper.db.entity.GameRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameRecordDAO {

    public void save(GameRecord record) {
        if (!DBConnection.isAvailable()) return;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO game_records (player_id, difficulty, rows_count, cols_count, mines_count, result, time_spent, ai_used) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            ps.setLong(1, record.getPlayerId());
            ps.setString(2, record.getDifficulty());
            ps.setInt(3, record.getRowsCount());
            ps.setInt(4, record.getColsCount());
            ps.setInt(5, record.getMinesCount());
            ps.setString(6, record.getResult());
            ps.setInt(7, record.getTimeSpent());
            ps.setBoolean(8, record.isAiUsed());
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.err.println("GameRecordDAO.save: " + e.getMessage());
        }
    }

    public List<GameRecord> getLeaderboard(String difficulty, int limit) {
        List<GameRecord> list = new ArrayList<>();
        if (!DBConnection.isAvailable()) return list;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT gr.*, COALESCE(p.username, 'Player') as username FROM game_records gr " +
                "LEFT JOIN players p ON gr.player_id = p.id " +
                "WHERE gr.difficulty = ? AND gr.result = 'WIN' " +
                "ORDER BY gr.time_spent ASC LIMIT ?");
            ps.setString(1, difficulty);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRecord(rs));
            rs.close(); ps.close();
        } catch (SQLException e) {
            System.err.println("GameRecordDAO.getLeaderboard: " + e.getMessage());
        }
        return list;
    }

    public List<GameRecord> getByPlayer(long playerId, int limit) {
        List<GameRecord> list = new ArrayList<>();
        if (!DBConnection.isAvailable()) return list;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM game_records WHERE player_id = ? ORDER BY played_at DESC LIMIT ?");
            ps.setLong(1, playerId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRecord(rs));
            rs.close(); ps.close();
        } catch (SQLException e) {
            System.err.println("GameRecordDAO.getByPlayer: " + e.getMessage());
        }
        return list;
    }

    private GameRecord mapRecord(ResultSet rs) throws SQLException {
        GameRecord r = new GameRecord();
        r.setId(rs.getLong("id"));
        r.setPlayerId(rs.getLong("player_id"));
        r.setDifficulty(rs.getString("difficulty"));
        r.setRowsCount(rs.getInt("rows_count"));
        r.setColsCount(rs.getInt("cols_count"));
        r.setMinesCount(rs.getInt("mines_count"));
        r.setResult(rs.getString("result"));
        r.setTimeSpent(rs.getInt("time_spent"));
        r.setAiUsed(rs.getBoolean("ai_used"));
        r.setPlayedAt(rs.getTimestamp("played_at"));
        return r;
    }
}
