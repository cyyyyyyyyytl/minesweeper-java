package com.minesweeper.core;

public enum GameState {
    WAITING(0),
    PLAYING(1),
    WIN(2),
    LOSE(3);

    private final int code;

    GameState(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
