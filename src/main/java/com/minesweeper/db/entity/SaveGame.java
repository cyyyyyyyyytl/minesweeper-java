package com.minesweeper.db.entity;

import java.sql.Timestamp;

public class SaveGame {
    private long id;
    private long playerId;
    private String difficulty;
    private int rowsCount;
    private int colsCount;
    private int minesCount;
    private int timeSpent;
    private String boardData;
    private Timestamp createdAt;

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
    public int getTimeSpent() { return timeSpent; }
    public void setTimeSpent(int timeSpent) { this.timeSpent = timeSpent; }
    public String getBoardData() { return boardData; }
    public void setBoardData(String boardData) { this.boardData = boardData; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
