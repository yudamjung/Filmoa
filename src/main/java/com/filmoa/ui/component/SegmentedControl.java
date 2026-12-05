package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JToggleButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import static com.filmoa.ui.theme.FilmoaColors.BG_CONTROL;
import static com.filmoa.ui.theme.FilmoaColors.BG_RAISED;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_LABEL;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;

public class SegmentedControl extends RoundedPanel {

    private final List<Segment> segments = new ArrayList<>();
    private IntConsumer onChange = index -> { };

    public SegmentedControl(String... labels) {
        super(new FlowLayout(FlowLayout.LEFT, 2, 0), 9, BG_CONTROL);
        setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < labels.length; i++) {
            Segment segment = new Segment(labels[i]);
            int index = i;
            segment.addActionListener(e -> onChange.accept(index));
            group.add(segment);
            segments.add(segment);
            add(segment);
        }
        segments.getFirst().setSelected(true);
    }

    public void setOnChange(IntConsumer onChange) {
        this.onChange = onChange;
    }

    public void setSelectedIndex(int index) {
        segments.get(index).setSelected(true);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    private static final class Segment extends JToggleButton {

        Segment(String label) {
            super(label);
            setFocusable(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addItemListener(e -> repaint());
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(FilmoaFonts.bodyStrong());
            return new Dimension(fm.stringWidth(getText()) + 24, 28);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                boolean on = isSelected();
                if (on) {
                    g2.setColor(new Color(0, 0, 0, 30));
                    g2.fill(new RoundRectangle2D.Float(0, 1, getWidth(), getHeight() - 1, 14, 14));
                    g2.setColor(BG_RAISED);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight() - 1, 14, 14));
                }
                g2.setFont(on ? FilmoaFonts.bodyStrong() : FilmoaFonts.body());
                g2.setColor(on ? TEXT_PRIMARY : TEXT_LABEL);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);
            } finally {
                g2.dispose();
            }
        }
    }
}
