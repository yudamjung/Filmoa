package com.filmoa.ui.main;

import com.filmoa.model.MovieFilter;
import com.filmoa.ui.component.Chip;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.RoundedPanel;
import com.filmoa.ui.component.WrapLayout;
import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;

import static com.filmoa.ui.theme.FilmoaColors.BG_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DEFAULT;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_LABEL;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;
import static com.filmoa.ui.theme.FilmoaColors.hex;

/**
 * '상세 필터' 패널(보기/숨기기는 setVisible). 장르(내 기록에 있는 장르만, 하나 선택) · 최소 별점 · 관람 연도 · 조건 초기화.
 */
class DetailFilterPanel extends RoundedPanel {

    /** 바뀐 필터를 MyMoviesPanel에 알린다. 함수는 '지금 필터 → 새 필터'. */
    interface Listener {
        void onChange(UnaryOperator<MovieFilter> change);
    }

    private static final Double[] MIN_RATINGS = {null, 4.5, 4.0, 3.5, 3.0, 2.5, 2.0, 1.5, 1.0, 0.5};

    private final JPanel genreChips = new JPanel(new WrapLayout(5, 5));
    private final JComboBox<Double> minRating = new JComboBox<>(MIN_RATINGS);
    private final JComboBox<Integer> year = new JComboBox<>();
    private final Listener listener;
    private boolean updating;

    DetailFilterPanel(Listener listener) {
        super(new GridBagLayout(), 10, BG_SUBTLE);
        this.listener = listener;
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        genreChips.setOpaque(false);
        // 칩이 많아도 오른쪽 입력 칸(150·130)을 밀어내지 않도록, 장르 칸은 남는 폭을 받아 줄바꿈한다.
        JPanel genreColumn = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1, super.getPreferredSize().height);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }
        };
        genreChips.addComponentListener(new java.awt.event.ComponentAdapter() {
            private int lastWidth = -1;

            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (genreChips.getWidth() != lastWidth) {
                    lastWidth = genreChips.getWidth();
                    DetailFilterPanel.this.revalidate();
                }
            }
        });
        genreColumn.setOpaque(false);
        genreColumn.setLayout(new BoxLayout(genreColumn, BoxLayout.Y_AXIS));
        JPanel genreHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        genreHeader.setOpaque(false);
        genreHeader.add(label("장르", FilmoaFonts.rowLabel(), TEXT_LABEL));
        genreHeader.add(label(" · 내 기록에 있는 장르만, 하나 선택", FilmoaFonts.caption(), TEXT_SECONDARY));
        genreHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        genreChips.setAlignmentX(Component.LEFT_ALIGNMENT);
        genreColumn.add(genreHeader);
        genreColumn.add(Box.createVerticalStrut(6));
        genreColumn.add(genreChips);

        styleCombo(minRating);
        minRating.setRenderer((list, value, index, selected, focused) ->
                comboCell(list, value == null ? "전체 별점" : String.format(Locale.ROOT, "%.1f점 이상", value),
                        index, selected));
        minRating.addActionListener(e -> fire(f -> f.withMinRating((Double) minRating.getSelectedItem())));

        styleCombo(year);
        year.setRenderer((list, value, index, selected, focused) ->
                comboCell(list, value == null ? "전체 연도" : value + "년", index, selected));
        year.addActionListener(e -> fire(f -> f.withYear((Integer) year.getSelectedItem())));

        FilmoaButton reset = new FilmoaButton("조건 초기화", FilmoaButton.Kind.SECONDARY);
        reset.addActionListener(e -> fire(MovieFilter::withoutDetail));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.SOUTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 18);
        add(genreColumn, c);
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        add(field("최소 별점", minRating, 150), c);
        add(field("관람 연도", year, 130), c);
        c.insets = new Insets(0, 0, 0, 0);
        add(reset, c);
    }

    /** 장르 칩과 연도 목록을 내 기록에 맞춰 다시 만들고, 현재 필터를 반영한다. */
    void update(Map<String, Long> genreCounts, long total, List<Integer> years, MovieFilter filter) {
        updating = true;
        try {
            genreChips.removeAll();
            ButtonGroup group = new ButtonGroup();
            Chip all = new Chip("전체 장르", Chip.Kind.FILTER, total);
            all.setSelected(filter.genre() == null);
            all.addActionListener(e -> fire(f -> f.withGenre(null)));
            group.add(all);
            genreChips.add(all);
            genreCounts.forEach((genre, count) -> {
                Chip chip = new Chip(genre, Chip.Kind.FILTER, count);
                chip.setSelected(genre.equals(filter.genre()));
                chip.addActionListener(e -> fire(f -> f.withGenre(genre)));
                group.add(chip);
                genreChips.add(chip);
            });

            DefaultComboBoxModel<Integer> yearModel = new DefaultComboBoxModel<>();
            yearModel.addElement(null);
            years.forEach(yearModel::addElement);
            year.setModel(yearModel);
            year.setSelectedItem(filter.year());
            minRating.setSelectedItem(filter.minRating());
        } finally {
            updating = false;
        }
        revalidate();
        repaint();
    }

    private void fire(UnaryOperator<MovieFilter> change) {
        if (!updating) {
            listener.onChange(change);
        }
    }

    private static JLabel label(String text, java.awt.Font font, java.awt.Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private static JPanel field(String title, JComponent input, int width) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = label(title, FilmoaFonts.rowLabel(), TEXT_LABEL);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension size = new Dimension(width, 32);
        input.setPreferredSize(size);
        input.setMaximumSize(size);
        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        panel.add(input);
        panel.setMinimumSize(new Dimension(width, panel.getPreferredSize().height));
        return panel;
    }

    private static void styleCombo(JComboBox<?> combo) {
        combo.setFont(FilmoaFonts.body());
        combo.setForeground(TEXT_PRIMARY);
        combo.setFocusable(false);
        combo.putClientProperty(FlatClientProperties.STYLE,
                "arc:8; background:#FFFFFF; buttonBackground:#FFFFFF; buttonArrowColor:" + hex(TEXT_SECONDARY)
                        + "; borderColor:" + hex(BORDER_DEFAULT) + "; padding:0,4,0,4;");
    }

    private static Component comboCell(javax.swing.JList<?> list, String text, int index, boolean selected) {
        JLabel cell = new JLabel(text);
        cell.setFont(FilmoaFonts.body());
        cell.setOpaque(index >= 0 && selected);
        cell.setBackground(list.getSelectionBackground());
        cell.setForeground(index >= 0 && selected ? list.getSelectionForeground() : TEXT_PRIMARY);
        cell.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        return cell;
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
