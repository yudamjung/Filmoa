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

/**
 * Figma 'Empty State'(EmptyStatePanel). 아이콘 칸 64(앰버 옅은 바탕) + 제목 18 Bold
 * + 설명 13 #6E6E73(줄간격 160%) + 버튼. 목록·통계가 비었을 때 쓴다.
 */
public class EmptyStatePanel extends JPanel {

    private final JPanel column = new JPanel();

    public EmptyStatePanel() {
        super(new GridBagLayout());
        setOpaque(false);
        // 디자인의 pb-40: 가운데보다 살짝 위에 놓는다.
        setBorder(BorderFactory.createEmptyBorder(0, 24, 40, 24));
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        add(column);
    }

    /**
     * @param description 줄바꿈(\n)으로 줄을 나눈다.
     * @param action      아래 버튼(없으면 null)
     */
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

        // 13px × 160% ≈ 21px 줄간격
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
