package com.filmoa.ui.component;

import javax.swing.JComponent;
import javax.swing.text.StyleConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 줄바꿈되는 읽기 전용 글(팝업 설명·리뷰 본문 등).
 * 한국어는 띄어쓰기 단위로 줄을 바꾸고(낱글자 단위로 끊지 않음), Figma의 줄간격(예: 160%)을 그대로 맞춘다.
 * 폭이 정해지면 높이가 따라 바뀐다.
 */
public class TextBlock extends JComponent {

    /** 측정과 그리기를 같은 조건(안티앨리어싱 + 소수 단위 글자폭)으로 맞춘다. 다르면 줄 끝이 잘린다. */
    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    private final String text;
    private final Color color;
    private final int lineHeight;
    private final boolean centered;
    private int fixedWidth = -1;
    private int lastWidth = -1;

    /**
     * @param lineHeight 글자 크기 대비 줄 높이(예: 1.6)
     * @param alignment  StyleConstants.ALIGN_LEFT 또는 ALIGN_CENTER
     */
    public TextBlock(String text, Font font, Color color, float lineHeight, int alignment) {
        this.text = text;
        this.color = color;
        this.lineHeight = Math.round(font.getSize2D() * lineHeight);
        this.centered = alignment == StyleConstants.ALIGN_CENTER;
        setFont(font);
        setOpaque(false);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (getWidth() != lastWidth) {
                    lastWidth = getWidth();
                    revalidate(); // 폭이 바뀌면 줄 수(=높이)도 바뀐다
                }
            }
        });
    }

    /** 폭을 고정한다(팝업처럼 폭이 정해진 곳). 고정한 크기를 돌려준다. */
    public Dimension preferredSizeForWidth(int width) {
        fixedWidth = width;
        return getPreferredSize();
    }

    private int layoutWidth() {
        if (fixedWidth > 0) {
            return fixedWidth;
        }
        return getWidth() > 0 ? getWidth() : naturalWidth();
    }

    private double measure(String s) {
        return getFont().getStringBounds(s, FRC).getWidth();
    }

    private int naturalWidth() {
        double widest = 0;
        for (String paragraph : text.split("\n", -1)) {
            widest = Math.max(widest, measure(paragraph));
        }
        return (int) Math.ceil(widest) + 1;
    }

    /** 띄어쓰기 단위로 줄을 나눈다. 한 단어가 폭보다 길면 글자 단위로 자른다. */
    List<String> lines(int width) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String candidate = line.isEmpty() ? word : line + " " + word;
                if (measure(candidate) <= width) {
                    line.setLength(0);
                    line.append(candidate);
                    continue;
                }
                if (!line.isEmpty()) {
                    lines.add(line.toString());
                    line.setLength(0);
                }
                // 단어 하나가 너무 길면 글자 단위로
                for (char ch : word.toCharArray()) {
                    if (!line.isEmpty() && measure(line.toString() + ch) > width) {
                        lines.add(line.toString());
                        line.setLength(0);
                    }
                    line.append(ch);
                }
            }
            lines.add(line.toString());
        }
        return lines;
    }

    @Override
    public Dimension getPreferredSize() {
        int width = layoutWidth();
        int count = lines(width).size();
        return new Dimension(fixedWidth > 0 ? fixedWidth : width, count * lineHeight);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(fixedWidth > 0 ? fixedWidth : 0, getPreferredSize().height);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(fixedWidth > 0 ? fixedWidth : Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g2.setFont(getFont());
            g2.setColor(color);
            FontMetrics fm = g2.getFontMetrics();
            int y = (lineHeight - fm.getHeight()) / 2 + fm.getAscent();
            for (String line : lines(fixedWidth > 0 ? fixedWidth : getWidth())) {
                float x = centered ? (float) (getWidth() - measure(line)) / 2 : 0;
                g2.drawString(line, x, y);
                y += lineHeight;
            }
        } finally {
            g2.dispose();
        }
    }
}
