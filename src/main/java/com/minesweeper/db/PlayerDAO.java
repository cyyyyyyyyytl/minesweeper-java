package com.minesweeper.db;

import com.minesweeper.db.entity.Player;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {

    public Player findOrCreate(String username) {
        if (!DBConnection.isAvailable()) return createLocalPlayer(username);
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM players WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Player p = mapPlayer(rs);
                rs.close(); ps.close();
                return p;
            }
            rs.close(); ps.close();

            PreparedStatement insert = conn.prepareStatement(
                "INSERT INTO players (username) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            insert.setString(1, username);
            insert.executeUpdate();
            ResultSet keys = insert.getGeneratedKeys();
            Player p = new Player(username);
            if (keys.next()) p.setId(keys.getLong(1));
            keys.close(); insert.close();
            return p;
        } catch (SQLException e) {
            System.err.println("PlayerDAO.findOrCreate: " + e.getMessage());
            return createLocalPlayer(username);
        }
    }

    public void incrementGames(long playerId, boolean won) {
        if (!DBConnection.isAvailable()) return;
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE players SET total_games = total_games + 1" +
                (won ? ", total_wins = total_wins + 1" : "") +
                " WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, playerId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.err.println("PlayerDAO.incrementGames: " + e.getMessage());
        }
    }

    public List<Player> getAll() {
        List<Player> list = new ArrayList<>();
        if (!DBConnection.isAvailable()) return list;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM players ORDER BY total_wins DESC")) {
            while (rs.next()) list.add(mapPlayer(rs));
        } catch (SQLException e) {
            System.err.println("PlayerDAO.getAll: " + e.getMessage());
        }
        return list;
    }

    private Player mapPlayer(ResultSet rs) throws SQLException {
        Player p = new Player();
        p.setId(rs.getLong("id"));
        p.setUsername(rs.getString("username"));
        p.setTotalGames(rs.getInt("total_games"));
        p.setTotalWins(rs.getInt("total_wins"));
        return p;
    }

    private Player createLocalPlayer(String username) {
        Player p = new Player(username);
        p.setId(Math.abs(username.hashCode()) + 1000L);
        return p;
    }
}
