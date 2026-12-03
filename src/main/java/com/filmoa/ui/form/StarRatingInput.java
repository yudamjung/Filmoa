package com.filmoa.ui.form;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class StarRatingInput extends JPanel {
    private Double rating = null; // 0.5 ~ 5.0 (미입력 시 null)
    private final StarCanvas canvas;
    private final JLabel valueLabel;

    public StarRatingInput() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        setOpaque(false);

        canvas = new StarCanvas();
        valueLabel = new JLabel("미입력");
        valueLabel.setForeground(new Color(0x8E, 0x8E, 0x93));

        JButton clearBtn = new JButton("지우기");
        clearBtn.setFocusable(false);
        clearBtn.addActionListener(e -> setRating(null));

        add(canvas);
        add(valueLabel);
        add(clearBtn);
    }

    public Double getRating() {
        return rating;
    }

    // DB 저장용 ×2 정수 (1~10) 반환, 미입력 시 null
    public Integer getRatingAsInt() {
        return (rating == null) ? null : (int) Math.round(rating * 2);
    }

    public void setRating(Double rating) {
        this.rating = rating;
        valueLabel.setText(rating == null ? "미입력" : String.format("%.1f", rating));
        canvas.repaint();
    }

    private class StarCanvas extends JPanel {
        private static final int STAR_COUNT = 5;
        private static final int STAR_SIZE = 24;
        private static final int GAP = 4;

        StarCanvas() {
            setPreferredSize(new Dimension(STAR_COUNT * STAR_SIZE + (STAR_COUNT - 1) * GAP, STAR_SIZE + 4));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int step = STAR_SIZE + GAP;
                    int index = e.getX() / step;
                    if (index < 0 || index >= STAR_COUNT) return;

                    int localX = e.getX() - (index * step);
                    if (localX > STAR_SIZE) return;

                    double half = (localX < STAR_SIZE / 2.0) ? 0.5 : 1.0;
                    setRating(index + half);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color activeColor = new Color(0xE8, 0xA3, 0x17); // 기획서 rating/star 색상
            Color emptyColor = new Color(0xE5, 0xE5, 0xEA);  // 기획서 rating/empty 색상
            double val = (rating == null) ? 0.0 : rating;

            for (int i = 0; i < STAR_COUNT; i++) {
                int x = i * (STAR_SIZE + GAP);
                Path2D star = createStarPath(x + STAR_SIZE / 2.0, STAR_SIZE / 2.0 + 2, STAR_SIZE / 2.0);

                // 1. 빈 별 배경
                g2.setColor(emptyColor);
                g2.fill(star);

                // 2. 채워진 비율 계산 (1.0 또는 0.5)
                double fill = Math.max(0.0, Math.min(1.0, val - i));
                if (fill > 0) {
                    Graphics2D clipG = (Graphics2D) g2.create();
                    clipG.clip(new Rectangle2D.Double(x, 0, STAR_SIZE * fill, STAR_SIZE + 4));
                    clipG.setColor(activeColor);
                    clipG.fill(star);
                    clipG.dispose();
                }

                g2.setColor(new Color(0xD1, 0xD1, 0xD6));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(star);
            }
            g2.dispose();
        }

        private Path2D createStarPath(double cx, double cy, double outerR) {
            double innerR = outerR * 0.45;
            Path2D path = new Path2D.Double();
            for (int i = 0; i < 10; i++) {
                double angle = Math.toRadians(-90 + i * 36);
                double r = (i % 2 == 0) ? outerR : innerR;
                double px = cx + Math.cos(angle) * r;
                double py = cy + Math.sin(angle) * r;
                if (i == 0) path.moveTo(px, py);
                else path.lineTo(px, py);
            }
            path.closePath();
            return path;
        }
    }
}
