package com.filmoa.ui.stats;

import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.filmoa.ui.theme.FilmoaColors.BG_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.BG_CONTROL;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * 가로 막대 차트(장르별 영화 수·플랫폼별 관람 횟수). paintComponent로 직접 그린다.
 * 라벨 12 · 막대 높이 8, 모서리 4, 트랙 #EDEDF0, 채움 #C4461A(최댓값 대비) · 오른쪽 숫자 12 #6E6E73.
 */
public class BarChartPanel extends JComponent {

    private static final int ROW = 22;
    private static final int LABEL_WIDTH = 70;
    private static final int VALUE_WIDTH = 28;

    private Map<String, Long> data = new LinkedHashMap<>();

    public BarChartPanel() {
        setOpaque(false);
    }

    public void setData(Map<String, Long> data) {
        this.data = new LinkedHashMap<>(data);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, Math.max(1, data.size()) * ROW);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(FilmoaFonts.caption());
            FontMetrics fm = g2.getFontMetrics();
            long max = data.values().stream().mapToLong(Long::longValue).max().orElse(1);
            int trackWidth = Math.max(10, getWidth() - LABEL_WIDTH - VALUE_WIDTH);
            int y = 0;
            for (Map.Entry<String, Long> entry : data.entrySet()) {
                int baseline = y + (ROW - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(TEXT_PRIMARY);
                g2.drawString(entry.getKey(), 0, baseline);

                int barY = y + (ROW - 8) / 2;
                g2.setColor(BG_CONTROL);
                g2.fill(new RoundRectangle2D.Float(LABEL_WIDTH, barY, trackWidth, 8, 8, 8));
                int fill = (int) Math.round(trackWidth * (double) entry.getValue() / max);
                g2.setColor(BG_ACCENT);
                g2.fill(new RoundRectangle2D.Float(LABEL_WIDTH, barY, Math.max(8, fill), 8, 8, 8));

                String value = String.valueOf(entry.getValue());
                g2.setColor(TEXT_SECONDARY);
                g2.drawString(value, getWidth() - fm.stringWidth(value), baseline);
                y += ROW;
            }
        } finally {
            g2.dispose();
        }
    }
}
