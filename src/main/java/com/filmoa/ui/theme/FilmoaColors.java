package com.filmoa.ui.theme;

import java.awt.Color;

public final class FilmoaColors {

    private static volatile boolean dark;

    public static final Color TEXT_PRIMARY = color(0x1D1D1F, 0xF5F5F7);
    public static final Color TEXT_SECONDARY = color(0x6E6E73, 0xA1A1A6);
    public static final Color TEXT_TERTIARY = color(0x8E8E93, 0x8E8E93);
    public static final Color TEXT_PLACEHOLDER = color(0xAEAEB2, 0x6E6E73);
    public static final Color TEXT_LABEL = color(0x3A3A3C, 0xD1D1D6);
    public static final Color TEXT_REVIEW = color(0x2C2C2E, 0xE5E5EA);
    public static final Color TEXT_ON_DARK = color(0xFFFFFF, 0xFFFFFF);
    public static final Color TEXT_ON_INVERSE = color(0xFFFFFF, 0x1D1D1F);
    public static final Color TEXT_ON_INVERSE_MUTED = color(0xC7C7CC, 0x6E6E73);
    public static final Color TEXT_ACCENT = color(0xC4461A, 0xF0784A);
    public static final Color TEXT_ACCENT_STRONG = color(0x9A3412, 0xF59A73);
    public static final Color TEXT_DANGER = color(0xC4161C, 0xFF6B66);
    public static final Color TEXT_WARNING = color(0x8A5300, 0xF5B748);

    public static final Color BG_WINDOW = color(0xFFFFFF, 0x1C1C1E);
    public static final Color BG_RAISED = color(0xFFFFFF, 0x5A5A5E);
    public static final Color BG_SUBTLE = color(0xF5F5F7, 0x2A2A2D);
    public static final Color BG_TITLEBAR = color(0xF2F2F4, 0x2A2A2D);
    public static final Color BG_MENUBAR = color(0xFAFAFA, 0x232325);
    public static final Color BG_FOOTER = color(0xFBFBFD, 0x212123);
    public static final Color BG_CONTROL = color(0xEDEDF0, 0x333336);
    public static final Color BG_INVERSE = color(0x1D1D1F, 0xF5F5F7);
    public static final Color BG_ACCENT = color(0xC4461A, 0xD0521F);
    public static final Color BG_ACCENT_SUBTLE = color(0xFBEDE7, 0x3D2219);
    public static final Color BG_DANGER = color(0xC4161C, 0xD42A2F);
    public static final Color BG_DANGER_SUBTLE = color(0xFFF5F5, 0x351D1E);
    public static final Color BG_WARNING_SUBTLE = color(0xFFF8E6, 0x342B19);
    public static final Color BG_DANGER_ICON = color(0xFFF0F0, 0x4A2425);
    public static final Color BG_WARNING_ICON = color(0xFFF6E0, 0x473A1C);

    public static final Color BORDER_DEFAULT = color(0xD2D2D7, 0x48484C);
    public static final Color BORDER_SUBTLE = color(0xE5E5EA, 0x363639);
    public static final Color BORDER_TITLEBAR = color(0xE0E0E5, 0x3A3A3D);
    public static final Color BORDER_DASHED = color(0xC7C7CC, 0x58585C);
    public static final Color BORDER_ACCENT = color(0xC4461A, 0xE0663A);
    public static final Color BORDER_DANGER = color(0xC4161C, 0xFF6B66);

    public static final Color RATING_STAR = color(0xE8A317, 0xF0AE22);
    public static final Color RATING_EMPTY = color(0xE5E5EA, 0x48484C);

    public static final Color HEAT_0 = color(0xEBEBEF, 0x2C2C2F);
    public static final Color HEAT_1 = color(0xF3C6B3, 0x5C2C1A);
    public static final Color HEAT_2 = color(0xE58A63, 0x9E4220);
    public static final Color HEAT_3 = color(0xC4461A, 0xEE7444);

    public static final Color[] POSTER_PLACEHOLDERS = {
            new Color(0x2F3B52), new Color(0x7A8B6F), new Color(0xB9824A), new Color(0x5C7C99),
            new Color(0x3E6B6A), new Color(0x5A4A42), new Color(0xC98F6B), new Color(0x8C5A3C),
            new Color(0x4B4F58), new Color(0x6E7F86), new Color(0x3B3346),
    };

    private FilmoaColors() {
    }

    public static boolean isDark() {
        return dark;
    }

    static void setDark(boolean value) {
        dark = value;
    }

    public static String hex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }

    private static Color color(int light, int dark) {
        return new ThemeColor(light, dark);
    }

    private static final class ThemeColor extends Color {

        private final int light;
        private final int dark;

        ThemeColor(int light, int dark) {
            super(light);
            this.light = 0xFF000000 | light;
            this.dark = 0xFF000000 | dark;
        }

        @Override
        public int getRGB() {
            return FilmoaColors.dark ? dark : light;
        }

        @Override
        public int hashCode() {
            return getRGB();
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Color other && other.getRGB() == getRGB();
        }
    }
}
