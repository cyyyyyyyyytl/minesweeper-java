-- Minesweeper Java - MySQL Schema

CREATE DATABASE IF NOT EXISTS minesweeper CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE minesweeper;

CREATE TABLE IF NOT EXISTS players (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    total_games INT          DEFAULT 0,
    total_wins  INT          DEFAULT 0
);

CREATE TABLE IF NOT EXISTS game_records (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_id   BIGINT       NOT NULL,
    difficulty  VARCHAR(20)  NOT NULL,
    rows_count  INT          NOT NULL,
    cols_count  INT          NOT NULL,
    mines_count INT          NOT NULL,
    result      VARCHAR(10)  NOT NULL,
    time_spent  INT          NOT NULL,
    ai_used     BOOLEAN      DEFAULT FALSE,
    played_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES players(id)
);

CREATE TABLE IF NOT EXISTS save_games (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_id   BIGINT       NOT NULL,
    difficulty  VARCHAR(20)  NOT NULL,
    rows_count  INT          NOT NULL,
    cols_count  INT          NOT NULL,
    mines_count INT          NOT NULL,
    time_spent  INT          NOT NULL,
    board_data  TEXT         NOT NULL,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES players(id)
);

CREATE INDEX idx_game_records_player ON game_records(player_id, difficulty);
CREATE INDEX idx_game_records_time ON game_records(difficulty, time_spent);
CREATE INDEX idx_save_games_player ON save_games(player_id);
