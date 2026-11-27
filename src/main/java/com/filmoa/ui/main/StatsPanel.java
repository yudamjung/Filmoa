package com.filmoa.ui.main;

import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.Platform;
import com.filmoa.model.StatsQuery;
import com.filmoa.model.Viewing;
import com.filmoa.ui.component.EmptyStatePanel;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.PosterView;
import com.filmoa.ui.component.RoundedPanel;
import com.filmoa.ui.stats.BarChartPanel;
import com.filmoa.ui.stats.HeatmapPanel;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.filmoa.ui.theme.FilmoaColors.BG_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_DEFAULT;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;
import static com.filmoa.ui.theme.FilmoaColors.hex;

/**
 * S04 연도별 통계. 메인 창 CardLayout 안의 화면이라 크기는 메인 창과 같다.
 * 연도 선택 · 요약 숫자 3개 · 관람 달력(잔디) · 올해의 베스트 3 · 장르별 영화 수 · 플랫폼별 관람 횟수.
 * 기록이 없으면 빈 상태(내 영화로 가서 기록하기).
 */
class StatsPanel extends JPanel {

    private static final String CARD_STATS = "stats";
    private static final String CARD_EMPTY = "empty";

    private final MovieRepository repository;
    private final CardLayout cards = new CardLayout();

    private final JComboBox<Integer> yearCombo = new JComboBox<>();
    private final KpiCard movieKpi = new KpiCard("본 영화", "편", null);
    private final KpiCard viewingKpi = new KpiCard("관람 횟수", "회", "재관람 포함");
    private final KpiCard ratingKpi = new KpiCard("평균 별점", "점", "별점 있는 관람 평점 평균");
    private final HeatmapPanel heatmap = new HeatmapPanel();
    private final JPanel bestList = new JPanel();
    private final BarChartPanel genreChart = new BarChartPanel();
    private final BarChartPanel platformChart = new BarChartPanel();

    private List<Movie> movies = List.of();
    private List<Viewing> viewings = List.of();
    private boolean updatingYears;

    StatsPanel(MovieRepository repository, Runnable goToMovies) {
        this.repository = repository;
        setLayout(cards);
        setOpaque(false);

        EmptyStatePanel empty = new EmptyStatePanel();
        FilmoaButton go = new FilmoaButton("내 영화로 가서 기록하기", FilmoaButton.Kind.PRIMARY);
        go.addActionListener(e -> goToMovies.run());
        empty.show(FilmoaIcons.calendar(), "아직 통계를 낼 기록이 없어요",
                "영화를 기록하면 그해 몇 편을 봤는지,\n언제 봤는지가 잔디 달력으로 쌓여요.", go);

        add(buildStats(), CARD_STATS);
        add(empty, CARD_EMPTY);
    }

    /** 저장소에서 다시 읽고 다시 계산한다(통계 탭으로 올 때마다). */
    void refresh() {
        // TODO(MySQL): 집계 쿼리로 바꾸고 SwingWorker로 불러온다.
        movies = repository.findAll();
        viewings = repository.findAllViewings();
        List<Integer> years = StatsQuery.years(viewings);
        if (years.isEmpty()) {
            cards.show(this, CARD_EMPTY);
            return;
        }
        Integer current = (Integer) yearCombo.getSelectedItem();
        updatingYears = true;
        yearCombo.setModel(new DefaultComboBoxModel<>(years.toArray(Integer[]::new)));
        yearCombo.setSelectedItem(current != null && years.contains(current) ? current : years.getFirst());
        updatingYears = false;
        showYear((Integer) yearCombo.getSelectedItem());
        cards.show(this, CARD_STATS);
    }

    private void showYear(int year) {
        StatsQuery.YearStats stats = StatsQuery.forYear(year, movies, viewings);
        movieKpi.setValue(String.valueOf(stats.movieCount()));
        viewingKpi.setValue(String.valueOf(stats.viewingCount()));
        ratingKpi.setValue(stats.averageRating().isPresent()
                ? String.format(Locale.ROOT, "%.1f", stats.averageRating().getAsDouble()) : "-");
        heatmap.setData(year, stats.days());

        bestList.removeAll();
        if (stats.best().isEmpty()) {
            bestList.add(label("별점을 남긴 관람이 없어요", FilmoaFonts.caption(), TEXT_SECONDARY));
        }
        for (int i = 0; i < stats.best().size(); i++) {
            if (i > 0) {
                bestList.add(Box.createVerticalStrut(8));
            }
            bestList.add(bestRow(i + 1, stats.best().get(i)));
        }
        genreChart.setData(stats.genres());
        Map<String, Long> platforms = new LinkedHashMap<>();
        stats.platforms().forEach((Platform p, Long count) -> platforms.put(p.label(), count));
        platformChart.setData(platforms);
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------ 구성

    private JComponent buildStats() {
        ContentPanel content = new ContentPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_WINDOW);
        content.setBorder(BorderFactory.createEmptyBorder(14, 24, 12, 24));

        // 연도 선택
        yearCombo.setFont(FilmoaFonts.body());
        yearCombo.setForeground(TEXT_PRIMARY);
        yearCombo.setFocusable(false);
        yearCombo.putClientProperty(FlatClientProperties.STYLE,
                "arc:8; background:#FFFFFF; buttonBackground:#FFFFFF; buttonArrowColor:" + hex(TEXT_SECONDARY)
                        + "; borderColor:" + hex(BORDER_DEFAULT) + "; padding:0,4,0,4;");
        yearCombo.setRenderer((list, value, index, selected, focused) -> {
            JLabel cell = new JLabel(value == null ? "" : value + "년");
            cell.setFont(FilmoaFonts.body());
            cell.setOpaque(index >= 0 && selected);
            cell.setBackground(list.getSelectionBackground());
            cell.setForeground(index >= 0 && selected ? list.getSelectionForeground() : TEXT_PRIMARY);
            cell.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return cell;
        });
        Dimension comboSize = new Dimension(120, 32);
        yearCombo.setPreferredSize(comboSize);
        yearCombo.setMaximumSize(comboSize);
        yearCombo.addActionListener(e -> {
            if (!updatingYears && yearCombo.getSelectedItem() != null) {
                showYear((Integer) yearCombo.getSelectedItem());
            }
        });
        JPanel yearRow = row();
        yearRow.add(yearCombo);
        yearRow.add(Box.createHorizontalStrut(10));
        yearRow.add(label("관람일 기준 · 기록이 있는 연도만 고를 수 있어요", FilmoaFonts.caption(), TEXT_SECONDARY));
        yearRow.add(Box.createHorizontalGlue());

        // 요약 숫자
        JPanel kpis = new JPanel(new GridLayout(1, 3, 14, 0));
        kpis.setOpaque(false);
        kpis.add(movieKpi);
        kpis.add(viewingKpi);
        kpis.add(ratingKpi);
        fixHeight(kpis);

        // 관람 달력
        RoundedPanel heatCard = outlinedCard("관람 달력");
        heatCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        heatmap.setAlignmentX(LEFT_ALIGNMENT);
        heatCard.add(heatmap);
        fixHeight(heatCard);

        // 아래 카드 3개
        bestList.setOpaque(false);
        bestList.setLayout(new BoxLayout(bestList, BoxLayout.Y_AXIS));
        bestList.setAlignmentX(LEFT_ALIGNMENT);
        genreChart.setAlignmentX(LEFT_ALIGNMENT);
        platformChart.setAlignmentX(LEFT_ALIGNMENT);
        RoundedPanel bestCard = outlinedCard("올해의 베스트 3");
        bestCard.add(bestList);
        RoundedPanel genreCard = outlinedCard("장르별 영화 수");
        genreCard.add(genreChart);
        RoundedPanel platformCard = outlinedCard("플랫폼별 관람 횟수");
        platformCard.add(platformChart);
        JPanel bottom = new JPanel(new GridLayout(1, 3, 14, 0)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        bottom.setOpaque(false);
        // 카드마다 내용 높이가 달라서 위에 붙여 둔다(디자인처럼 카드 높이가 제각각).
        bottom.add(topAligned(bestCard));
        bottom.add(topAligned(genreCard));
        bottom.add(topAligned(platformCard));
        bottom.setAlignmentX(LEFT_ALIGNMENT);

        for (JComponent c : new JComponent[]{yearRow, kpis, heatCard}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        content.add(yearRow);
        content.add(Box.createVerticalStrut(12));
        content.add(kpis);
        content.add(Box.createVerticalStrut(12));
        content.add(heatCard);
        content.add(Box.createVerticalStrut(12));
        content.add(bottom);
        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_WINDOW);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return scroll;
    }

    private JComponent bestRow(int rank, StatsQuery.Best best) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel rankLabel = label(String.valueOf(rank), FilmoaFonts.bodyStrong(), TEXT_ACCENT);
        rankLabel.setPreferredSize(new Dimension(26, 34));
        rankLabel.setMaximumSize(new Dimension(26, 34));
        JLabel title = label(best.movie().title(), FilmoaFonts.bodyStrong(), TEXT_PRIMARY);
        title.setMinimumSize(new Dimension(20, 16));
        JLabel rating = label(String.format(Locale.ROOT, "%.1f", best.rating()), FilmoaFonts.rowLabel(), TEXT_PRIMARY);
        rating.setIcon(FilmoaIcons.star(12));
        rating.setIconTextGap(3);
        row.add(rankLabel);
        row.add(new PosterView(best.movie(), PosterView.Style.THUMB));
        row.add(Box.createHorizontalStrut(10));
        row.add(title);
        row.add(Box.createHorizontalGlue());
        row.add(Box.createHorizontalStrut(8));
        row.add(rating);
        return row;
    }

    /** 흰 바탕 + #E5E5EA 테두리 카드(모서리 12, 여백 12/16, 제목 13 Bold, 간격 8). */
    private static RoundedPanel outlinedCard(String title) {
        RoundedPanel card = new RoundedPanel(null, 12, BG_WINDOW);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorderColor(BORDER_SUBTLE);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel label = label(title, FilmoaFonts.bodyStrong(), TEXT_PRIMARY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        card.add(label);
        card.add(Box.createVerticalStrut(8));
        return card;
    }

    private static JComponent topAligned(JComponent card) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);
        return wrap;
    }

    private static JPanel row() {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        fixHeight(row);
        return row;
    }

    private static void fixHeight(JComponent component) {
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
    }

    private static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** 요약 숫자 카드(#F5F5F7, 모서리 12, 여백 12/16). 숫자 24 Bold + 단위 13 + 보조 설명. */
    private static final class KpiCard extends RoundedPanel {

        private final JLabel value = label("0", FilmoaFonts.kpi(), TEXT_PRIMARY);

        KpiCard(String title, String unit, String note) {
            super(null, 12, BG_SUBTLE);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            JLabel titleLabel = label(title, FilmoaFonts.caption(), TEXT_SECONDARY);
            FlowLayout flow = new FlowLayout(FlowLayout.LEFT, 0, 0);
            flow.setAlignOnBaseline(true);
            JPanel line = new JPanel(flow);
            line.setOpaque(false);
            line.add(value);
            line.add(Box.createHorizontalStrut(3));
            line.add(label(unit, FilmoaFonts.bodyStrong(), TEXT_PRIMARY));
            if (note != null) {
                line.add(Box.createHorizontalStrut(10));
                line.add(label(note, FilmoaFonts.captionSmall(), TEXT_SECONDARY));
            }
            titleLabel.setAlignmentX(LEFT_ALIGNMENT);
            line.setAlignmentX(LEFT_ALIGNMENT);
            add(titleLabel);
            add(Box.createVerticalStrut(2));
            add(line);
        }

        void setValue(String text) {
            value.setText(text);
        }
    }

    /** 스크롤 본문: 폭은 창에 맞추되 잔디가 들어갈 최소 폭은 지킨다. */
    private static final class ContentPanel extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL ? visibleRect.height - 48 : visibleRect.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport viewport && viewport.getWidth() >= getMinimumSize().width;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport viewport && viewport.getHeight() > getPreferredSize().height;
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(getPreferredSize().width, 0);
        }
    }
}
