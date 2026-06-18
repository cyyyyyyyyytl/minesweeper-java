package com.minesweeper.db.entity;

public class Player {
    private long id;
    private String username;
    private int totalGames;
    private int totalWins;

    public Player() {}

    public Player(String username) {
        this.username = username;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }
    public int getTotalWins() { return totalWins; }
    public void setTotalWins(int totalWins) { this.totalWins = totalWins; }
}
