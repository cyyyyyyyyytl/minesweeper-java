package com.minesweeper.db;

import com.minesweeper.db.entity.SaveGame;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaveGameDAO {

    public boolean save(SaveGame save) {
        if (!DBConnection.isAvailable()) return false;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO save_games (player_id, difficulty, rows_count, cols_count, mines_count, time_spent, board_data) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)");
            ps.setLong(1, save.getPlayerId());
            ps.setString(2, save.getDifficulty());
            ps.setInt(3, save.getRowsCount());
            ps.setInt(4, save.getColsCount());
            ps.setInt(5, save.getMinesCount());
            ps.setInt(6, save.getTimeSpent());
            ps.setString(7, save.getBoardData());
            ps.executeUpdate();
            ps.close();
            return true;
        } catch (SQLException e) {
            System.err.println("SaveGameDAO.save: " + e.getMessage());
            return false;
        }
    }

    public List<SaveGame> getByPlayer(long playerId) {
        List<SaveGame> list = new ArrayList<>();
        if (!DBConnection.isAvailable()) return list;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM save_games WHERE player_id = ? ORDER BY created_at DESC");
            ps.setLong(1, playerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapSave(rs));
            rs.close(); ps.close();
        } catch (SQLException e) {
            System.err.println("SaveGameDAO.getByPlayer: " + e.getMessage());
        }
        return list;
    }

    public void delete(long saveId) {
        if (!DBConnection.isAvailable()) return;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM save_games WHERE id = ?");
            ps.setLong(1, saveId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.err.println("SaveGameDAO.delete: " + e.getMessage());
        }
    }

    private SaveGame mapSave(ResultSet rs) throws SQLException {
        SaveGame s = new SaveGame();
        s.setId(rs.getLong("id"));
        s.setPlayerId(rs.getLong("player_id"));
        s.setDifficulty(rs.getString("difficulty"));
        s.setRowsCount(rs.getInt("rows_count"));
        s.setColsCount(rs.getInt("cols_count"));
        s.setMinesCount(rs.getInt("mines_count"));
        s.setTimeSpent(rs.getInt("time_spent"));
        s.setBoardData(rs.getString("board_data"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
