package com.filmoa.ui.theme;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Figma '02 타이포그래피' 텍스트 스타일. 글꼴은 Pretendard(리소스에 포함)이고,
 * 자간은 기본 -1%, 큰 제목은 -2~-3%.
 */
public final class FilmoaFonts {

    private static final String FONT_DIR = "/com/filmoa/fonts/";

    private static Font regular;
    private static Font semiBold;
    private static Font bold;
    private static Font extraBold;

    private FilmoaFonts() {
    }

    /** 앱 시작 시 한 번 호출. 글꼴 파일을 못 읽으면 시스템 기본 글꼴로 대체한다. */
    public static void load() {
        regular = loadFont("Pretendard-Regular.ttf", Font.PLAIN);
        semiBold = loadFont("Pretendard-SemiBold.ttf", Font.BOLD);
        bold = loadFont("Pretendard-Bold.ttf", Font.BOLD);
        extraBold = loadFont("Pretendard-ExtraBold.ttf", Font.BOLD);
    }

    private static Font loadFont(String file, int fallbackStyle) {
        try (InputStream in = FilmoaFonts.class.getResourceAsStream(FONT_DIR + file)) {
            if (in == null) {
                throw new IOException("missing font resource " + file);
            }
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (IOException | FontFormatException e) {
            System.err.println("[Filmoa] 글꼴을 불러오지 못해 기본 글꼴을 씁니다: " + e.getMessage());
            return new Font(Font.SANS_SERIF, fallbackStyle, 1);
        }
    }

    private static Font derive(Font base, float size, float tracking) {
        if (base == null) {
            load();
            return derive(regular, size, tracking);
        }
        return base.deriveFont(Map.of(TextAttribute.SIZE, size, TextAttribute.TRACKING, tracking));
    }

    /** Logo · 16 / ExtraBold 800 / -3% */
    public static Font logo() {
        return derive(extraBold, 16f, -0.03f);
    }

    /** Heading/H1 · 22 / Bold / -3% */
    public static Font h1() {
        return derive(bold, 22f, -0.03f);
    }

    /** Heading/H2 · 20 / Bold / -2% (연도 머리글) */
    public static Font h2() {
        return derive(bold, 20f, -0.02f);
    }

    /** Heading/H3 · 18 / Bold / -1% (빈 상태 제목) */
    public static Font h3() {
        return derive(bold, 18f, -0.01f);
    }

    /** Body/Default · 13 / Regular */
    public static Font body() {
        return derive(regular, 13f, -0.01f);
    }

    /** Body/Strong · 13 / SemiBold~Bold (카드 제목·주 버튼) */
    public static Font bodyStrong() {
        return derive(bold, 13f, -0.01f);
    }

    /** Label · 12 / SemiBold (입력 라벨·선택 칩) */
    public static Font label() {
        return derive(semiBold, 12f, -0.01f);
    }

    /** Caption · 12 / Regular (날짜·보조 설명·상태 문구) */
    public static Font caption() {
        return derive(regular, 12f, -0.01f);
    }

    /** Caption/Small · 11 / Regular (장르·도움말·개수) */
    public static Font captionSmall() {
        return derive(regular, 11f, -0.01f);
    }

    /** Caption/Small Strong · 11 / Bold (태그·포스터 위 제목) */
    public static Font captionSmallStrong() {
        return derive(bold, 11f, -0.01f);
    }

    /** Micro · 10 / Regular (포스터 없음 안내) */
    public static Font micro() {
        return derive(regular, 10f, -0.01f);
    }

    /** 행 앞 라벨('플랫폼'·'정렬')과 필터 라벨에 쓰는 12 / Bold. */
    public static Font rowLabel() {
        return derive(bold, 12f, -0.01f);
    }

    /** Heading/H4 · 15 / Bold (S03 대표 별점 숫자) */
    public static Font h4() {
        return derive(bold, 15f, -0.01f);
    }

    /** 팝업 제목 · 14 / Bold */
    public static Font popupTitle() {
        return derive(bold, 14f, -0.01f);
    }

    /** Number/KPI · 24 / Bold / -3% (통계 요약 숫자) */
    public static Font kpi() {
        return derive(bold, 24f, -0.03f);
    }

    /** Body/Quote · 17 / Bold, 줄간격 145% (한줄평) */
    public static Font quote() {
        return derive(bold, 17f, -0.01f);
    }

    /** Body/Review · 14 / Regular, 줄간격 175% (리뷰 본문) */
    public static Font review() {
        return derive(regular, 14f, -0.01f);
    }

    /** 앱 정보의 앱 이름 · 20 / ExtraBold / -3% */
    public static Font appName() {
        return derive(extraBold, 20f, -0.03f);
    }
}
