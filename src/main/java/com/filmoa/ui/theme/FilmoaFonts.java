package com.filmoa.ui.theme;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public final class FilmoaFonts {

    private static final String FONT_DIR = "/com/filmoa/fonts/";

    private static Font regular;
    private static Font semiBold;
    private static Font bold;
    private static Font extraBold;

    private FilmoaFonts() {
    }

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

    public static Font logo() {
        return derive(extraBold, 16f, -0.03f);
    }

    public static Font h1() {
        return derive(bold, 22f, -0.03f);
    }

    public static Font h2() {
        return derive(bold, 20f, -0.02f);
    }

    public static Font h3() {
        return derive(bold, 18f, -0.01f);
    }

    public static Font body() {
        return derive(regular, 13f, -0.01f);
    }

    public static Font bodyStrong() {
        return derive(bold, 13f, -0.01f);
    }

    public static Font label() {
        return derive(semiBold, 12f, -0.01f);
    }

    public static Font caption() {
        return derive(regular, 12f, -0.01f);
    }

    public static Font captionSmall() {
        return derive(regular, 11f, -0.01f);
    }

    public static Font captionSmallStrong() {
        return derive(bold, 11f, -0.01f);
    }

    public static Font micro() {
        return derive(regular, 10f, -0.01f);
    }

    public static Font rowLabel() {
        return derive(bold, 12f, -0.01f);
    }

    public static Font h4() {
        return derive(bold, 15f, -0.01f);
    }

    public static Font popupTitle() {
        return derive(bold, 14f, -0.01f);
    }

    public static Font kpi() {
        return derive(bold, 24f, -0.03f);
    }

    public static Font quote() {
        return derive(bold, 17f, -0.01f);
    }

    public static Font review() {
        return derive(regular, 14f, -0.01f);
    }

    public static Font appName() {
        return derive(extraBold, 20f, -0.03f);
    }
}
