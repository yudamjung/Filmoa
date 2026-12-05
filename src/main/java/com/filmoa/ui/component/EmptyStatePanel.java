package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import static com.filmoa.ui.theme.FilmoaColors.BG_ACCENT_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

public class EmptyStatePanel extends JPanel {

    private final JPanel column = new JPanel();

    public EmptyStatePanel() {
        super(new GridBagLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 24, 40, 24));
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        add(column);
    }

    public void show(Icon icon, String title, String description, JComponent action) {
        column.removeAll();

        RoundedPanel tile = new RoundedPanel(new GridBagLayout(), 18, BG_ACCENT_SUBTLE);
        tile.add(new JLabel(icon));
        fix(tile, new Dimension(64, 64));
        addCentered(tile);
        column.add(Box.createVerticalStrut(16));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FilmoaFonts.h3());
        titleLabel.setForeground(TEXT_PRIMARY);
        addCentered(titleLabel);
        column.add(Box.createVerticalStrut(10));

        for (String line : description.split("\n")) {
            JLabel lineLabel = new JLabel(line);
            lineLabel.setFont(FilmoaFonts.body());
            lineLabel.setForeground(TEXT_SECONDARY);
            int padding = Math.max(0, 21 - lineLabel.getPreferredSize().height);
            lineLabel.setBorder(BorderFactory.createEmptyBorder(padding / 2, 0, padding - padding / 2, 0));
            addCentered(lineLabel);
        }

        if (action != null) {
            column.add(Box.createVerticalStrut(18));
            addCentered(action);
        }
        revalidate();
        repaint();
    }

    private void addCentered(JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(component);
    }

    private static void fix(JComponent component, Dimension size) {
        component.setPreferredSize(size);
        component.setMinimumSize(size);
        component.setMaximumSize(size);
    }
}
