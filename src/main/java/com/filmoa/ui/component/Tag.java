package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.FlowLayout;

import static com.filmoa.ui.theme.FilmoaColors.BG_CONTROL;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_LABEL;

public class Tag extends RoundedPanel {

    private final JLabel label = new JLabel();

    public Tag(String text) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0), 5, BG_CONTROL);
        setBorder(BorderFactory.createEmptyBorder(2, 7, 2, 7));
        label.setFont(FilmoaFonts.captionSmallStrong());
        label.setForeground(TEXT_LABEL);
        add(label);
        setText(text);
    }

    public void setText(String text) {
        label.setText(text);
        revalidate();
    }

    @Override
    public java.awt.Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
