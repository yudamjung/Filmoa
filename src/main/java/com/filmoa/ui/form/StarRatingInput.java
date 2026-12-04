package com.filmoa.ui.form;

import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.StarRating;
import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

import static com.filmoa.ui.theme.FilmoaColors.*;

/** 별점 입력. 별 왼쪽 절반 = n−0.5점, 오른쪽 절반 = n점(클릭·드래그), [지우기] = 별점 없음. */
public class StarRatingInput extends JPanel {

    private static final int SIZE = 22;
    private static final int STEP = SIZE + 2; // StarRating의 별 간격

    private Double rating = null; // 0.5 ~ 5.0 (미입력 시 null)
    private final StarRating stars = new StarRating(SIZE);
    private final JLabel valueLabel = new JLabel();

    public StarRatingInput() {
        setLayout(new java.awt.BorderLayout(0, 5));
        setOpaque(false);

        stars.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter pick = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                pickAt(e.getX());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                pickAt(e.getX());
            }
        };
        stars.addMouseListener(pick);
        stars.addMouseMotionListener(pick);

        FilmoaButton clear = new FilmoaButton("지우기", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.SMALL);
        clear.setFocusable(false);
        clear.addActionListener(e -> setRating(null));

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(stars);
        row.add(Box.createHorizontalStrut(10));
        row.add(valueLabel);
        row.add(Box.createHorizontalGlue());
        row.add(clear);

        add(row, java.awt.BorderLayout.CENTER);
        add(FormUi.text("별 왼쪽 절반 0.5점 · 오른쪽 절반 1점", FilmoaFonts.captionSmall(), TEXT_SECONDARY),
                java.awt.BorderLayout.SOUTH);
        setRating(null);
    }

    private void pickAt(int x) {
        int index = Math.max(0, Math.min(4, x / STEP));
        setRating(index + (x - index * STEP < SIZE / 2.0 ? 0.5 : 1.0));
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
        stars.setRating(rating);
        valueLabel.setText(rating == null ? "별점 없음" : String.format(Locale.ROOT, "%.1f", rating));
        valueLabel.setFont(rating == null ? FilmoaFonts.caption() : FilmoaFonts.popupTitle());
        valueLabel.setForeground(rating == null ? TEXT_SECONDARY : TEXT_PRIMARY);
    }
}
