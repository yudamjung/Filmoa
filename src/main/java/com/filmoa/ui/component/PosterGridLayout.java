package com.filmoa.ui.component;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * 포스터 카드 그리드. GridLayout(0, 6)처럼 6열 고정이지만, 행 높이를 카드 폭에 맞춰(포스터 2:3) 계산한다.
 * 창을 넓히면 카드 폭이 늘어난다.
 */
public class PosterGridLayout implements LayoutManager {

    /** 창 폭 1000 기준 콘텐츠 폭(좌우 여백 24 제외). 아직 폭이 정해지지 않았을 때 쓴다. */
    private static final int DEFAULT_WIDTH = 952;

    private final int columns;
    private final int hgap;
    private final int vgap;

    public PosterGridLayout(int columns, int hgap, int vgap) {
        this.columns = columns;
        this.hgap = hgap;
        this.vgap = vgap;
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }

    private int columnWidth(Container parent) {
        Insets in = parent.getInsets();
        int width = parent.getWidth() > 0 ? parent.getWidth() - in.left - in.right : DEFAULT_WIDTH;
        return Math.max(1, (width - hgap * (columns - 1)) / columns);
    }

    private static int cellHeight(Component c, int width) {
        return c instanceof MovieCard card ? card.heightForWidth(width) : c.getPreferredSize().height;
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int colWidth = columnWidth(parent);
            Component[] items = parent.getComponents();
            int height = 0;
            for (int row = 0; row * columns < items.length; row++) {
                int rowHeight = 0;
                for (int i = row * columns; i < Math.min(items.length, (row + 1) * columns); i++) {
                    rowHeight = Math.max(rowHeight, cellHeight(items[i], colWidth));
                }
                height += (row > 0 ? vgap : 0) + rowHeight;
            }
            int width = colWidth * columns + hgap * (columns - 1);
            return new Dimension(width + in.left + in.right, height + in.top + in.bottom);
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return new Dimension(0, preferredLayoutSize(parent).height);
    }

    @Override
    public void layoutContainer(Container parent) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int colWidth = columnWidth(parent);
            Component[] items = parent.getComponents();
            int y = in.top;
            for (int row = 0; row * columns < items.length; row++) {
                int rowHeight = 0;
                for (int i = row * columns; i < Math.min(items.length, (row + 1) * columns); i++) {
                    int col = i - row * columns;
                    int h = cellHeight(items[i], colWidth);
                    items[i].setBounds(in.left + col * (colWidth + hgap), y, colWidth, h);
                    rowHeight = Math.max(rowHeight, h);
                }
                y += rowHeight + vgap;
            }
        }
    }
}
