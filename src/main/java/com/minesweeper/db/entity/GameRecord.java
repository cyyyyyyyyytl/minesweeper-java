package com.minesweeper.db.entity;

import java.sql.Timestamp;

public class GameRecord {
    private long id;
    private long playerId;
    private String difficulty;
    private int rowsCount;
    private int colsCount;
    private int minesCount;
    private String result;
    private int timeSpent;
    private boolean aiUsed;
    private Timestamp playedAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getPlayerId() { return playerId; }
    public void setPlayerId(long playerId) { this.playerId = playerId; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public int getRowsCount() { return rowsCount; }
    public void setRowsCount(int rowsCount) { this.rowsCount = rowsCount; }
    public int getColsCount() { return colsCount; }
    public void setColsCount(int colsCount) { this.colsCount = colsCount; }
    public int getMinesCount() { return minesCount; }
    public void setMinesCount(int minesCount) { this.minesCount = minesCount; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public int getTimeSpent() { return timeSpent; }
    public void setTimeSpent(int timeSpent) { this.timeSpent = timeSpent; }
    public boolean isAiUsed() { return aiUsed; }
    public void setAiUsed(boolean aiUsed) { this.aiUsed = aiUsed; }
    public Timestamp getPlayedAt() { return playedAt; }
    public void setPlayedAt(Timestamp playedAt) { this.playedAt = playedAt; }
}
