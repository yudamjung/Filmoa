package com.filmoa.ui.theme;

import java.awt.Color;

/**
 * Figma '디자인 시스템 › 01 컬러 팔레트'의 시맨틱 토큰.
 * 포인트 컬러는 필름 앰버(#C4461A) 하나만 쓰고, 나머지는 무채색으로 둔다.
 */
public final class FilmoaColors {

    // 글자 색
    public static final Color TEXT_PRIMARY = new Color(0x1D1D1F);
    public static final Color TEXT_SECONDARY = new Color(0x6E6E73);
    public static final Color TEXT_TERTIARY = new Color(0x8E8E93);
    public static final Color TEXT_PLACEHOLDER = new Color(0xAEAEB2);
    public static final Color TEXT_LABEL = new Color(0x3A3A3C);
    public static final Color TEXT_REVIEW = new Color(0x2C2C2E);
    public static final Color TEXT_ON_DARK = Color.WHITE;
    public static final Color TEXT_ON_DARK_MUTED = new Color(0xC7C7CC);
    public static final Color TEXT_ACCENT = new Color(0xC4461A);
    public static final Color TEXT_ACCENT_STRONG = new Color(0x9A3412);
    public static final Color TEXT_DANGER = new Color(0xC4161C);
    public static final Color TEXT_WARNING = new Color(0x8A5300);

    // 배경
    public static final Color BG_WINDOW = Color.WHITE;
    public static final Color BG_SUBTLE = new Color(0xF5F5F7);
    public static final Color BG_TITLEBAR = new Color(0xF2F2F4);
    public static final Color BG_MENUBAR = new Color(0xFAFAFA);
    public static final Color BG_FOOTER = new Color(0xFBFBFD);
    public static final Color BG_CONTROL = new Color(0xEDEDF0);
    public static final Color BG_INVERSE = new Color(0x1D1D1F);
    public static final Color BG_ACCENT = new Color(0xC4461A);
    public static final Color BG_ACCENT_SUBTLE = new Color(0xFBEDE7);
    public static final Color BG_DANGER = new Color(0xC4161C);
    public static final Color BG_DANGER_SUBTLE = new Color(0xFFF5F5);
    public static final Color BG_WARNING_SUBTLE = new Color(0xFFF8E6);
    public static final Color BG_DANGER_ICON = new Color(0xFFF0F0);
    public static final Color BG_WARNING_ICON = new Color(0xFFF6E0);

    // 테두리
    public static final Color BORDER_DEFAULT = new Color(0xD2D2D7);
    public static final Color BORDER_SUBTLE = new Color(0xE5E5EA);
    public static final Color BORDER_TITLEBAR = new Color(0xE0E0E5);
    public static final Color BORDER_DASHED = new Color(0xC7C7CC);
    public static final Color BORDER_ACCENT = new Color(0xC4461A);
    public static final Color BORDER_DANGER = new Color(0xC4161C);

    // 별점
    public static final Color RATING_STAR = new Color(0xE8A317);
    public static final Color RATING_EMPTY = new Color(0xE5E5EA);

    // 잔디 달력 (관람 0 / 1회 / 2회 / 3회 이상)
    public static final Color HEAT_0 = new Color(0xEBEBEF);
    public static final Color HEAT_1 = new Color(0xF3C6B3);
    public static final Color HEAT_2 = new Color(0xE58A63);
    public static final Color HEAT_3 = new Color(0xC4461A);

    /** 포스터를 아직 못 받았을 때 칸을 채우는 색(와이어프레임의 포스터 자리 색). */
    public static final Color[] POSTER_PLACEHOLDERS = {
            new Color(0x2F3B52), new Color(0x7A8B6F), new Color(0xB9824A), new Color(0x5C7C99),
            new Color(0x3E6B6A), new Color(0x5A4A42), new Color(0xC98F6B), new Color(0x8C5A3C),
            new Color(0x4B4F58), new Color(0x6E7F86), new Color(0x3B3346),
    };

    private FilmoaColors() {
    }

    /** FlatLaf 스타일 문자열에 넣을 #RRGGBB 표기. */
    public static String hex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }
}
