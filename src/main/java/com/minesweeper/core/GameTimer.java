package com.minesweeper.core;

public class GameTimer {
    private int elapsedSeconds = 0;
    private boolean running = false;

    public void reset() {
        elapsedSeconds = 0;
        running = false;
    }

    public void start() {
        running = true;
    }

    public void stop() {
        running = false;
    }

    public boolean tick() {
        if (!running) return false;
        if (elapsedSeconds < 999) {
            elapsedSeconds++;
            return true;
        }
        return false;
    }

    public boolean isRunning() { return running; }
    public int getElapsedSeconds() { return elapsedSeconds; }
    public void setElapsedSeconds(int seconds) { this.elapsedSeconds = seconds; }

    public String getDisplay() {
        return String.format("%03d", Math.min(999, Math.max(0, elapsedSeconds)));
    }
}
