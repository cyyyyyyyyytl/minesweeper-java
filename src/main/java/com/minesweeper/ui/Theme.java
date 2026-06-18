package com.minesweeper.ui;

public final class Theme {
    private Theme() {}

    public static int currentThemeIndex = 0;

    public static final ThemeStyle[] THEMES = {
        new ThemeStyle("经典浅色",
            "#c0c0c0", "#d4d0c8", "#808080", "#000000", "#808080",
            "#c0c0c0", "#d4d0c8", "#d8d4cc", "#ff0000", "#c0c0c0",
            "#ffffff", "#808080", "#404040"),
        new ThemeStyle("Windows XP",
            "#3a6ea5", "#4a86c8", "#2a5a8a", "#ffffff", "#d4d0c8",
            "#d4d0c8", "#ece9d8", "#e8e4d8", "#ff0000", "#d4d0c8",
            "#ffffff", "#716f64", "#404040"),
        new ThemeStyle("暗色主题",
            "#1a1a2e", "#16213e", "#0f3460", "#e0e0e0", "#a0a0a0",
            "#2d4059", "#1a1a2e", "#3d5069", "#e94560", "#533483",
            "#ffffff", "#555555", "#333333"),
    };

    public static ThemeStyle get() {
        return THEMES[currentThemeIndex];
    }

    public static final String[] NUMBER_COLORS = {
        "#000000",
        "#0000ff", "#008000", "#ff0000", "#000080",
        "#800000", "#008080", "#000000", "#808080"
    };

    public static final String WIN_COLOR = "#00cc44";
    public static final String LOSE_COLOR = "#ff0000";

    public static int getCellSize(int rows, int cols, double availW, double availH) {
        int maxW = (int)(availW / cols) - 2;
        int maxH = (int)(availH / rows) - 2;
        return Math.max(24, Math.min(36, Math.min(maxW, maxH)));
    }

    public static final int CELL_RADIUS = 3;
    public static final int GAP = 1;
    public static final int FONT_SIZE_NUMBER = 16;

    public static class ThemeStyle {
        public final String bgMain, bgPanel, bgSurface, textPrimary, textSecondary;
        public final String cellHidden, cellRevealed, cellHover, cellMineHit, cellMineShown;
        public final String borderLight, borderDark, borderDarker;

        public ThemeStyle(String name,
                          String bgMain, String bgPanel, String bgSurface, String textPrimary, String textSecondary,
                          String cellHidden, String cellRevealed, String cellHover, String cellMineHit, String cellMineShown,
                          String borderLight, String borderDark, String borderDarker) {
            this.bgMain = bgMain;
            this.bgPanel = bgPanel;
            this.bgSurface = bgSurface;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.cellHidden = cellHidden;
            this.cellRevealed = cellRevealed;
            this.cellHover = cellHover;
            this.cellMineHit = cellMineHit;
            this.cellMineShown = cellMineShown;
            this.borderLight = borderLight;
            this.borderDark = borderDark;
            this.borderDarker = borderDarker;
        }
    }
}
