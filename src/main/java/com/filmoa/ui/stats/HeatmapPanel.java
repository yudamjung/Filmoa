package com.filmoa.ui.stats;

import com.filmoa.model.Movie;
import com.filmoa.model.StatsQuery;
import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static com.filmoa.ui.theme.FilmoaColors.BG_INVERSE;
import static com.filmoa.ui.theme.FilmoaColors.HEAT_0;
import static com.filmoa.ui.theme.FilmoaColors.HEAT_1;
import static com.filmoa.ui.theme.FilmoaColors.HEAT_2;
import static com.filmoa.ui.theme.FilmoaColors.HEAT_3;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_DARK;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ON_DARK_MUTED;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * 관람 달력(잔디). paintComponent로 직접 그린다.
 * 칸 11px · 간격 3px · 모서리 3, 일요일부터 7줄 × 주 단위 열. 색은 관람 0 / 1 / 2 / 3회 이상.
 * 칸에 마우스를 올리면 2px 검정 테두리와 검정 툴팁("11월 20일 (금) · 1편 · 인셉션").
 */
public class HeatmapPanel extends JComponent {

    private static final int CELL = 11;
    private static final int PITCH = 14;          // 칸 + 간격
    private static final int TOOLTIP_AREA = 22;   // 툴팁이 뜨는 위쪽 자리
    private static final int MONTH_AREA = 16;     // 월 라벨 줄
    private static final int DAY_LABEL_WIDTH = 34; // 월·수·금 라벨 칸
    private static final int LEGEND_AREA = 22;

    private int year = LocalDate.now().getYear();
    private Map<LocalDate, StatsQuery.Day> days = Map.of();
    private LocalDate hovered;

    public HeatmapPanel() {
        setOpaque(false);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                LocalDate date = dateAt(e.getX(), e.getY());
                if (date == null ? hovered != null : !date.equals(hovered)) {
                    hovered = date;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = null;
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setData(int year, Map<LocalDate, StatsQuery.Day> days) {
        this.year = year;
        this.days = days;
        this.hovered = null;
        revalidate();
        repaint();
    }

    /** 1월 1일이 들어 있는 주의 일요일. */
    private LocalDate gridStart() {
        return LocalDate.of(year, 1, 1).with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
    }

    private int weekCount() {
        LocalDate end = LocalDate.of(year, 12, 31);
        return (int) (java.time.temporal.ChronoUnit.DAYS.between(gridStart(), end) / 7) + 1;
    }

    private int gridTop() {
        return TOOLTIP_AREA + MONTH_AREA;
    }

    private int cellX(LocalDate date) {
        long week = java.time.temporal.ChronoUnit.DAYS.between(gridStart(), date) / 7;
        return DAY_LABEL_WIDTH + (int) week * PITCH;
    }

    private int cellY(LocalDate date) {
        return gridTop() + (date.getDayOfWeek().getValue() % 7) * PITCH; // 일=0 … 토=6
    }

    private LocalDate dateAt(int x, int y) {
        int col = (x - DAY_LABEL_WIDTH) / PITCH;
        int row = (y - gridTop()) / PITCH;
        if (x < DAY_LABEL_WIDTH || y < gridTop() || col >= weekCount() || row > 6
                || (x - DAY_LABEL_WIDTH) % PITCH >= CELL || (y - gridTop()) % PITCH >= CELL) {
            return null;
        }
        LocalDate date = gridStart().plusDays(col * 7L + row);
        return date.getYear() == year ? date : null;
    }

    private static Color heat(int count) {
        return switch (Math.min(count, 3)) {
            case 0 -> HEAT_0;
            case 1 -> HEAT_1;
            case 2 -> HEAT_2;
            default -> HEAT_3;
        };
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(DAY_LABEL_WIDTH + 54 * PITCH, gridTop() + 7 * PITCH - 3 + LEGEND_AREA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(FilmoaFonts.micro());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(TEXT_SECONDARY);

            // 월 라벨: 그 달 1일이 있는 열 위
            for (int month = 1; month <= 12; month++) {
                LocalDate first = LocalDate.of(year, month, 1);
                g2.drawString(month + "월", cellX(first), TOOLTIP_AREA + fm.getAscent());
            }
            // 요일 라벨: 월·수·금
            String[] labels = {"월", "수", "금"};
            int[] rows = {1, 3, 5};
            for (int i = 0; i < labels.length; i++) {
                int y = gridTop() + rows[i] * PITCH + (CELL + fm.getAscent()) / 2 - 1;
                g2.drawString(labels[i], 0, y);
            }

            // 칸
            for (LocalDate d = LocalDate.of(year, 1, 1); d.getYear() == year; d = d.plusDays(1)) {
                StatsQuery.Day day = days.get(d);
                g2.setColor(heat(day == null ? 0 : day.count()));
                g2.fill(new RoundRectangle2D.Float(cellX(d), cellY(d), CELL, CELL, 6, 6));
            }

            paintLegend(g2, fm);
            if (hovered != null) {
                paintHover(g2);
            }
        } finally {
            g2.dispose();
        }
    }

    private void paintLegend(Graphics2D g2, FontMetrics fm) {
        int right = DAY_LABEL_WIDTH + weekCount() * PITCH - 3;
        int y = gridTop() + 7 * PITCH - 3 + 10;
        String more = "많음";
        int x = right - fm.stringWidth(more);
        g2.setColor(TEXT_SECONDARY);
        g2.drawString(more, x, y + (CELL + fm.getAscent()) / 2 - 1);
        x -= 5;
        for (int level = 3; level >= 0; level--) {
            x -= CELL;
            g2.setColor(heat(level));
            g2.fill(new RoundRectangle2D.Float(x, y, CELL, CELL, 6, 6));
            x -= 4;
        }
        String less = "적음";
        x -= fm.stringWidth(less) - 3;
        g2.setColor(TEXT_SECONDARY);
        g2.drawString(less, x, y + (CELL + fm.getAscent()) / 2 - 1);
    }

    private void paintHover(Graphics2D g2) {
        int cx = cellX(hovered);
        int cy = cellY(hovered);
        g2.setColor(BG_INVERSE);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(cx + 1, cy + 1, CELL - 2, CELL - 2, 5, 5));

        StatsQuery.Day day = days.get(hovered);
        String date = hovered.getMonthValue() + "월 " + hovered.getDayOfMonth() + "일 ("
                + hovered.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.KOREAN) + ")";
        String rest = day == null ? " · 관람 없음"
                : " · " + day.count() + "편 · " + day.movies().stream().map(Movie::title).distinct()
                        .collect(Collectors.joining(", "));

        FontMetrics strong = g2.getFontMetrics(FilmoaFonts.captionSmallStrong());
        FontMetrics plain = g2.getFontMetrics(FilmoaFonts.captionSmall());
        int width = 20 + strong.stringWidth(date) + plain.stringWidth(rest);
        int height = 24;
        int x = Math.max(0, Math.min(cx + CELL / 2 - width / 2, getWidth() - width));
        int y = 0;
        g2.setColor(BG_INVERSE);
        g2.fill(new RoundRectangle2D.Float(x, y, width, height, 16, 16));
        int baseline = y + (height - strong.getHeight()) / 2 + strong.getAscent();
        g2.setFont(FilmoaFonts.captionSmallStrong());
        g2.setColor(TEXT_ON_DARK);
        g2.drawString(date, x + 10, baseline);
        g2.setFont(FilmoaFonts.captionSmall());
        g2.setColor(TEXT_ON_DARK_MUTED);
        g2.drawString(rest, x + 10 + strong.stringWidth(date), baseline);
    }

    /** 미리 보기·확인용: 특정 날에 마우스를 올린 상태로 만든다. */
    public void setHovered(LocalDate date) {
        this.hovered = date;
        repaint();
    }
}
