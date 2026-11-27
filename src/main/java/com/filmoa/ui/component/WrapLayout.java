package com.filmoa.ui.component;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/** 왼쪽부터 채우고 넘치면 다음 줄로 내리는 레이아웃(장르 칩). FlowLayout과 달리 바깥 여백을 두지 않는다. */
public class WrapLayout implements LayoutManager {

    private final int hgap;
    private final int vgap;

    public WrapLayout(int hgap, int vgap) {
        this.hgap = hgap;
        this.vgap = vgap;
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        return layout(parent, false);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return layout(parent, false);
    }

    @Override
    public void layoutContainer(Container parent) {
        layout(parent, true);
    }

    private Dimension layout(Container parent, boolean apply) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int maxWidth = parent.getWidth() > 0 ? parent.getWidth() - in.left - in.right : Integer.MAX_VALUE;
            int x = 0;
            int y = 0;
            int rowHeight = 0;
            int widest = 0;
            for (Component c : parent.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = c.getPreferredSize();
                if (x > 0 && x + d.width > maxWidth) {
                    x = 0;
                    y += rowHeight + vgap;
                    rowHeight = 0;
                }
                if (apply) {
                    c.setBounds(in.left + x, in.top + y, d.width, d.height);
                }
                x += d.width + hgap;
                widest = Math.max(widest, x - hgap);
                rowHeight = Math.max(rowHeight, d.height);
            }
            return new Dimension(widest + in.left + in.right, y + rowHeight + in.top + in.bottom);
        }
    }
}
