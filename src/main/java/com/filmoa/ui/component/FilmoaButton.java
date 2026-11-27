package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.Icon;
import javax.swing.JButton;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Insets;

import static com.filmoa.ui.theme.FilmoaColors.BG_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.BG_DANGER;
import static com.filmoa.ui.theme.FilmoaColors.BG_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DEFAULT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_DANGER;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_DARK;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_TERTIARY;
import static com.filmoa.ui.theme.FilmoaColors.hex;

/**
 * Figma 'Button' 컴포넌트. Medium: 높이 32·좌우 14·13px, Small: 높이 26·좌우 9·12px. 모서리 8, 아이콘 14·간격 6.
 * 비활성(setEnabled(false))이면 디자인의 Style=Disabled 모양(#F5F5F7 바탕, #8E8E93 글자)이 된다.
 * 주 버튼(PRIMARY)은 대화상자 오른쪽 끝에 하나만 둔다.
 */
public class FilmoaButton extends JButton {

    public enum Kind { PRIMARY, SECONDARY, DANGER, DANGER_FILLED }

    /** Medium 32(화면·대화상자), Compact 28(목록 머리 '관람 추가'), Small 26(팝업). */
    public enum Size { MEDIUM, COMPACT, SMALL }

    private final int height;

    public FilmoaButton(String text, Kind kind) {
        this(text, kind, null, null);
    }

    public FilmoaButton(String text, Kind kind, Icon icon, Icon disabledIcon) {
        this(text, kind, Size.MEDIUM, icon, disabledIcon);
    }

    public FilmoaButton(String text, Kind kind, Size size) {
        this(text, kind, size, null, null);
    }

    public FilmoaButton(String text, Kind kind, Size size, Icon icon, Icon disabledIcon) {
        super(text, icon);
        if (disabledIcon != null) {
            setDisabledIcon(disabledIcon);
        }
        boolean filled = kind == Kind.PRIMARY || kind == Kind.DANGER_FILLED;
        boolean small = size == Size.SMALL;
        height = switch (size) {
            case MEDIUM -> 32;
            case COMPACT -> 28;
            case SMALL -> 26;
        };
        if (small) {
            setFont(filled ? FilmoaFonts.label() : FilmoaFonts.caption());
            setMargin(new Insets(0, 9, 0, 9));
        } else {
            setFont(filled ? FilmoaFonts.bodyStrong() : FilmoaFonts.body());
            setMargin(new Insets(0, 14, 0, 14));
        }
        setIconTextGap(6);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        putClientProperty(FlatClientProperties.STYLE, style(kind));
    }

    private static String style(Kind kind) {
        String common = "arc:8; borderWidth:1; focusWidth:0; innerFocusWidth:0;"
                + "focusedBorderColor:" + hex(BORDER_ACCENT) + ";"
                + "disabledBackground:" + hex(BG_SUBTLE) + ";"
                + "disabledText:" + hex(TEXT_TERTIARY) + ";"
                + "disabledBorderColor:" + hex(BORDER_SUBTLE) + ";";
        return common + switch (kind) {
            case PRIMARY -> filled(hex(BG_ACCENT));
            case DANGER_FILLED -> filled(hex(BG_DANGER));
            case SECONDARY -> outlined(hex(TEXT_PRIMARY));
            case DANGER -> outlined(hex(TEXT_DANGER));
        };
    }

    private static String filled(String color) {
        return "background:" + color + "; foreground:" + hex(TEXT_ON_DARK) + "; borderColor:" + color + ";"
                + "focusedBackground:" + color + "; focusedForeground:" + hex(TEXT_ON_DARK) + ";"
                // 대화상자의 기본 버튼(Enter)이 돼도 FlatLaf 기본 버튼 모양으로 바뀌지 않게 같은 색을 준다.
                + "default.background:" + color + "; default.foreground:" + hex(TEXT_ON_DARK) + ";"
                + "default.borderColor:" + color + "; default.focusedBackground:" + color + ";"
                + "default.focusedBorderColor:" + color + "; default.hoverBackground:darken(" + color + ",5%);"
                + "default.pressedBackground:darken(" + color + ",10%);"
                + "hoverBackground:darken(" + color + ",5%); pressedBackground:darken(" + color + ",10%);";
    }

    private static String outlined(String textColor) {
        return "background:" + hex(BG_WINDOW) + "; foreground:" + textColor + "; borderColor:" + hex(BORDER_DEFAULT) + ";"
                + "focusedBackground:" + hex(BG_WINDOW) + "; focusedForeground:" + textColor + ";"
                + "default.background:" + hex(BG_WINDOW) + "; default.foreground:" + textColor + ";"
                + "default.borderColor:" + hex(BORDER_DEFAULT) + "; default.focusedBackground:" + hex(BG_WINDOW) + ";"
                + "hoverBackground:" + hex(BG_SUBTLE) + "; pressedBackground:darken(" + hex(BG_SUBTLE) + ",4%);";
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, height);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }
}
