package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.Icon;
import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;

/**
 * StarRatingPanel(읽기 전용). 별 5개를 0.5 단위로 Full / Half / Empty로 그린다. 별 사이 2px.
 * 별점이 없으면(null) 빈 별 5개.
 */
public class StarRating extends JComponent {

    private static final int GAP = 2;

    private final Icon full;
    private final Icon half;
    private final Icon empty;
    private final int size;
    private Double rating;

    public StarRating(int size) {
        this.size = size;
        this.full = FilmoaIcons.star(size);
        this.half = FilmoaIcons.starHalf(size);
        this.empty = FilmoaIcons.starEmpty(size);
        setOpaque(false);
    }

    public void setRating(Double rating) {
        this.rating = rating;
        setToolTipText(rating == null ? "별점 없음" : rating + "점");
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size * 5 + GAP * 4, size);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        double value = rating == null ? 0 : rating;
        int y = (getHeight() - size) / 2;
        for (int i = 0; i < 5; i++) {
            Icon icon = value >= i + 1 ? full : value >= i + 0.5 ? half : empty;
            icon.paintIcon(this, g, i * (size + GAP), y);
        }
    }
}
