package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaColors;
import com.filmoa.ui.theme.FilmoaTheme;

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

public class FilmoaButton extends JButton {

    public enum Kind { PRIMARY, SECONDARY, DANGER, DANGER_FILLED }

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
        FilmoaTheme.style(this, () -> style(kind));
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
                + "hoverBackground:" + hex(BG_SUBTLE) + "; pressedBackground:" + (FilmoaColors.isDark() ? "lighten(" : "darken(") + hex(BG_SUBTLE) + ",4%);";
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
