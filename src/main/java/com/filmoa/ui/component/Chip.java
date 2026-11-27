package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.Icon;
import javax.swing.JToggleButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import static com.filmoa.ui.theme.FilmoaColors.BG_ACCENT_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_INVERSE;
import static com.filmoa.ui.theme.FilmoaColors.BG_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DEFAULT;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ACCENT_STRONG;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_DARK;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_DARK_MUTED;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * Figma 'Chip' 컴포넌트. 플랫폼·장르 칩은 FILTER(선택 시 검정), 정렬 칩은 SORT(선택 시 앰버).
 * 높이 28, 좌우 여백 11, 글자와 개수 사이 5. 하나만 고르게 하려면 ButtonGroup에 넣는다.
 */
public class Chip extends JToggleButton {

    public enum Kind { FILTER, SORT }

    private static final int HEIGHT = 28;
    private static final int PAD_X = 11;
    private static final int GAP = 5;

    private final Kind kind;
    private Long count;
    private Icon iconOff;
    private Icon iconOn;

    public Chip(String label, Kind kind) {
        this(label, kind, null);
    }

    public Chip(String label, Kind kind, Long count) {
        super(label);
        this.kind = kind;
        this.count = count;
        setRolloverEnabled(true);
        setFocusable(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addItemListener(e -> revalidate());
    }

    /** 칩 옆 개수. null이면 숨긴다(장르·정렬 칩은 Show Count 끔). */
    public void setCount(Long count) {
        this.count = count;
        revalidate();
        repaint();
    }

    /** 왼쪽 아이콘(상세 필터 칩). 선택 상태에서는 iconOn을 쓴다. */
    public void setIcons(Icon iconOff, Icon iconOn) {
        this.iconOff = iconOff;
        this.iconOn = iconOn;
        revalidate();
        repaint();
    }

    private Font labelFont() {
        return isSelected() ? FilmoaFonts.label() : FilmoaFonts.caption();
    }

    private Icon currentIcon() {
        return isSelected() && iconOn != null ? iconOn : iconOff;
    }

    @Override
    public Dimension getPreferredSize() {
        int width = PAD_X * 2 + getFontMetrics(labelFont()).stringWidth(getText());
        Icon icon = currentIcon();
        if (icon != null) {
            width += icon.getIconWidth() + GAP;
        }
        if (count != null) {
            width += GAP + getFontMetrics(FilmoaFonts.captionSmall()).stringWidth(String.valueOf(count));
        }
        return new Dimension(width, HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean on = isSelected();
            boolean hover = getModel().isRollover() && !on;

            Color background;
            Color border;
            Color text;
            Color countColor;
            if (on && kind == Kind.FILTER) {
                background = BG_INVERSE;
                border = BG_INVERSE;
                text = TEXT_ON_DARK;
                countColor = TEXT_ON_DARK_MUTED;
            } else if (on) {
                background = BG_ACCENT_SUBTLE;
                border = BORDER_ACCENT;
                text = TEXT_ACCENT_STRONG;
                countColor = TEXT_SECONDARY;
            } else {
                background = hover ? BG_SUBTLE : BG_WINDOW;
                border = BORDER_DEFAULT;
                text = TEXT_PRIMARY;
                countColor = TEXT_SECONDARY;
            }

            float w = getWidth();
            float h = getHeight();
            g2.setColor(background);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            g2.setColor(border);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h - 1, h - 1));

            int x = PAD_X;
            Icon icon = currentIcon();
            if (icon != null) {
                icon.paintIcon(this, g2, x, (getHeight() - icon.getIconHeight()) / 2);
                x += icon.getIconWidth() + GAP;
            }

            Font font = labelFont();
            FontMetrics fm = g2.getFontMetrics(font);
            int baseline = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setFont(font);
            g2.setColor(text);
            g2.drawString(getText(), x, baseline);

            if (count != null) {
                x += fm.stringWidth(getText()) + GAP;
                g2.setFont(FilmoaFonts.captionSmall());
                g2.setColor(countColor);
                g2.drawString(String.valueOf(count), x, baseline);
            }
        } finally {
            g2.dispose();
        }
    }
}
