package com.filmoa.ui.main;

import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.MovieFilter;
import com.filmoa.model.MovieQuery;
import com.filmoa.model.Platform;
import com.filmoa.model.SortOrder;
import com.filmoa.ui.MovieActions;
import com.filmoa.ui.component.Chip;
import com.filmoa.ui.component.EmptyStatePanel;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.MovieCard;
import com.filmoa.ui.component.Popups;
import com.filmoa.ui.component.PosterGridLayout;
import com.filmoa.ui.detail.MovieDetailDialog;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;
import com.filmoa.ui.form.EditMovieDialog;
import javax.swing.SwingUtilities;

import static com.filmoa.ui.theme.FilmoaColors.BG_FOOTER;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * S01 내 영화. 플랫폼 칩 · 정렬 칩 · 상세 필터 · 연도별 포스터 그리드 · 하단 상태 바.
 * 빈 상태는 두 가지: 첫 실행(기록 0편, 칩 줄 숨김)과 결과 없음(조건 초기화 버튼).
 */
public class MyMoviesPanel extends JPanel {

    private static final int COLUMNS = 6;
    private static final String CARD_LIST = "list";
    private static final String CARD_EMPTY = "empty";

    private final MovieRepository repository;
    private final Runnable onAddRecord;
    private Runnable onQueryCleared = () -> { };

    private List<Movie> allMovies = List.of();
    private MovieFilter filter = MovieFilter.NONE;
    private SortOrder sort = SortOrder.RECENT;
    private Movie selected;
    private boolean detailFilterOpen;
    private final List<MovieCard> cards = new ArrayList<>();

    // 칩 줄
    private final JPanel chipRows = new JPanel();
    private final Chip allPlatformsChip = new Chip("전체", Chip.Kind.FILTER, 0L);
    private final Map<Platform, Chip> platformChips = new EnumMap<>(Platform.class);
    private final Map<SortOrder, Chip> sortChips = new EnumMap<>(SortOrder.class);
    private final Chip detailFilterChip = new Chip("상세 필터", Chip.Kind.FILTER);
    private final DetailFilterPanel detailFilterPanel;
    private final Component detailFilterGap = Box.createVerticalStrut(4);

    // 본문
    private final CardLayout bodyCards = new CardLayout();
    private final JPanel body = new JPanel(bodyCards);
    private final ContentPanel content = new ContentPanel();
    private final EmptyStatePanel emptyState = new EmptyStatePanel();

    // 하단 상태 바
    private final JLabel statusLabel = new JLabel();
    private final FilmoaButton detailButton = new FilmoaButton("상세", FilmoaButton.Kind.SECONDARY);
    private final FilmoaButton editButton = new FilmoaButton("수정", FilmoaButton.Kind.SECONDARY,
            FilmoaIcons.edit(), FilmoaIcons.editDisabled());
    private final FilmoaButton deleteButton = new FilmoaButton("삭제", FilmoaButton.Kind.DANGER,
            FilmoaIcons.trashDanger(), FilmoaIcons.trashDisabled());

    public MyMoviesPanel(MovieRepository repository, Runnable onAddRecord) {
        super(new BorderLayout());
        this.repository = repository;
        this.onAddRecord = onAddRecord;
        setBackground(BG_WINDOW);

        detailFilterPanel = new DetailFilterPanel(this::changeFilter);

        add(buildChipRows(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        reload();
    }

    /** '조건 초기화'로 검색어까지 지웠을 때 상단 검색창도 비우도록 알린다. */
    public void setOnQueryCleared(Runnable onQueryCleared) {
        this.onQueryCleared = onQueryCleared;
    }

    /** 상단 검색창에서 Enter. */
    public void search(String query) {
        changeFilter(f -> f.withQuery(query));
    }

    /** 저장소에서 다시 읽는다(기록 추가·수정·삭제 후). */
    public void reload() {
        // TODO(MySQL): DB 조회는 SwingWorker로 옮겨 EDT를 막지 않게 하고, 실패하면 오류 배너를 보여 준다.
        allMovies = repository.findAll();
        // 장르가 TMDB 값으로 바뀌어 선택한 장르가 없어졌으면 장르 필터를 푼다.
        if (filter.genre() != null && !MovieQuery.countByGenre(allMovies).containsKey(filter.genre())) {
            filter = filter.withGenre(null);
        }
        refresh();
    }

    // ---------------------------------------------------------------- 구성

    private JComponent buildChipRows() {
        chipRows.setOpaque(false);
        chipRows.setLayout(new BoxLayout(chipRows, BoxLayout.Y_AXIS));

        // 플랫폼 칩 줄 (JPanel FlowLayout, 하나만 선택)
        JPanel platformRow = row(44, 0);
        platformRow.add(rowLabel("플랫폼"));
        platformRow.add(Box.createHorizontalStrut(10));
        ButtonGroup platformGroup = new ButtonGroup();
        addChip(platformRow, platformGroup, allPlatformsChip, () -> changeFilter(f -> f.withPlatform(null)));
        for (Platform platform : Platform.values()) {
            Chip chip = new Chip(platform.label(), Chip.Kind.FILTER, 0L);
            platformChips.put(platform, chip);
            platformRow.add(Box.createHorizontalStrut(6));
            addChip(platformRow, platformGroup, chip, () -> changeFilter(f -> f.withPlatform(platform)));
        }
        platformRow.add(Box.createHorizontalGlue());

        // 정렬 칩 줄 + 상세 필터
        JPanel sortRow = row(40, 4);
        sortRow.add(rowLabel("정렬"));
        sortRow.add(Box.createHorizontalStrut(10));
        ButtonGroup sortGroup = new ButtonGroup();
        for (SortOrder order : SortOrder.values()) {
            Chip chip = new Chip(order.label(), Chip.Kind.SORT);
            sortChips.put(order, chip);
            if (order.ordinal() > 0) {
                sortRow.add(Box.createHorizontalStrut(6));
            }
            addChip(sortRow, sortGroup, chip, () -> changeSort(order));
        }
        sortRow.add(Box.createHorizontalGlue());
        detailFilterChip.setIcons(FilmoaIcons.filter(), FilmoaIcons.filterOnDark());
        detailFilterChip.addActionListener(e -> {
            detailFilterOpen = !detailFilterOpen;
            refresh();
        });
        sortRow.add(detailFilterChip);

        detailFilterPanel.setAlignmentX(LEFT_ALIGNMENT);
        chipRows.add(platformRow);
        chipRows.add(sortRow);
        chipRows.add(detailFilterPanel);
        chipRows.add(detailFilterGap);
        return chipRows;
    }

    private static void addChip(JPanel row, ButtonGroup group, Chip chip, Runnable action) {
        group.add(chip);
        chip.addActionListener(e -> action.run());
        row.add(chip);
    }

    private static JPanel row(int height, int bottomPadding) {
        JPanel row = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width, height);
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, height);
            }
        };
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setBorder(BorderFactory.createEmptyBorder(0, 24, bottomPadding, 24));
        row.setAlignmentX(LEFT_ALIGNMENT);
        return row;
    }

    private static JLabel rowLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FilmoaFonts.rowLabel());
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    private JComponent buildBody() {
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_WINDOW);
        content.setBorder(BorderFactory.createEmptyBorder(12, 24, 24, 24));
        content.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                select(null); // 빈 곳을 누르면 선택 해제
            }
        });

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_WINDOW);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        body.setOpaque(false);
        body.add(scroll, CARD_LIST);
        body.add(emptyState, CARD_EMPTY);
        return body;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setBackground(BG_FOOTER);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));
        footer.setPreferredSize(new Dimension(0, 52));

        statusLabel.setFont(FilmoaFonts.caption());
        statusLabel.setForeground(TEXT_SECONDARY);

        detailButton.addActionListener(e -> openDetail(selected));
        editButton.addActionListener(e -> openEdit(selected));
        deleteButton.addActionListener(e -> confirmDelete(selected));

        footer.add(statusLabel);
        footer.add(Box.createHorizontalGlue());
        footer.add(detailButton);
        footer.add(Box.createHorizontalStrut(8));
        footer.add(editButton);
        footer.add(Box.createHorizontalStrut(8));
        footer.add(deleteButton);
        return footer;
    }

    // ---------------------------------------------------------------- 상태 변경

    private void changeFilter(UnaryOperator<MovieFilter> change) {
        filter = change.apply(filter);
        refresh();
    }

    private void changeSort(SortOrder order) {
        sort = order;
        refresh();
    }

    private void resetConditions() {
        boolean hadQuery = filter.query() != null;
        filter = MovieFilter.NONE;
        if (hadQuery) {
            onQueryCleared.run();
        }
        refresh();
    }

    private void refresh() {
        long total = allMovies.size();
        List<Movie> visible = MovieQuery.apply(allMovies, filter, sort);
        if (selected != null && visible.stream().noneMatch(m -> m.id() == selected.id())) {
            selected = null;
        }

        updateChips(total);
        chipRows.setVisible(total > 0); // 첫 실행에서는 칩 줄을 숨긴다

        if (total == 0) {
            showFirstRunEmpty();
        } else if (visible.isEmpty()) {
            showNoResultEmpty();
        } else {
            showMovies(visible);
        }
        updateFooter(total, visible.size());
        revalidate();
        repaint();
    }

    private void updateChips(long total) {
        Map<Platform, Long> counts = MovieQuery.countByPlatform(allMovies);
        allPlatformsChip.setCount(total);
        allPlatformsChip.setSelected(filter.platform() == null);
        platformChips.forEach((platform, chip) -> {
            chip.setCount(counts.get(platform));
            chip.setSelected(platform == filter.platform());
        });
        sortChips.forEach((order, chip) -> chip.setSelected(order == sort));

        int detailCount = filter.detailCount();
        detailFilterChip.setText(detailCount > 0 ? "상세 필터 · " + detailCount : "상세 필터");
        detailFilterChip.setSelected(detailFilterOpen || detailCount > 0);
        detailFilterPanel.setVisible(detailFilterOpen);
        detailFilterGap.setVisible(detailFilterOpen);

        List<Integer> years = MovieQuery.watchedYears(allMovies);
        detailFilterPanel.update(MovieQuery.countByGenre(allMovies), total, years, filter);
    }

    private void showFirstRunEmpty() {
        FilmoaButton add = new FilmoaButton("첫 영화 기록하기", FilmoaButton.Kind.PRIMARY, FilmoaIcons.plus(), null);
        add.addActionListener(e -> onAddRecord.run());
        emptyState.show(FilmoaIcons.emptyFilm(), "아직 기록이 없어요",
                "극장에서 봤든 OTT에서 봤든, 본 영화를 남기면\n연도별로 차곡차곡 쌓여요.", add);
        bodyCards.show(body, CARD_EMPTY);
    }

    private void showNoResultEmpty() {
        FilmoaButton reset = new FilmoaButton("조건 초기화", FilmoaButton.Kind.SECONDARY);
        reset.addActionListener(e -> resetConditions());
        emptyState.show(FilmoaIcons.emptySearch(), "조건에 맞는 영화가 없어요",
                String.join(" · ", conditionParts(true)) + " 조건으로 찾은 기록이 없어요.\n"
                        + "검색어나 플랫폼을 바꿔 보세요.", reset);
        bodyCards.show(body, CARD_EMPTY);
    }

    private void showMovies(List<Movie> visible) {
        content.removeAll();
        cards.clear();
        if (sort.groupedByYear()) {
            boolean first = true;
            for (Map.Entry<Integer, List<Movie>> group : MovieQuery.groupByYear(visible, filter.year()).entrySet()) {
                content.add(Box.createVerticalStrut(first ? 2 : 24));
                content.add(yearHeader(group.getKey(), group.getValue().size()));
                content.add(Box.createVerticalStrut(12));
                content.add(grid(group.getValue(), group.getKey()));
                first = false;
            }
        } else {
            if (sort == SortOrder.RATING) {
                JLabel hint = new JLabel("별점 높은 순에서는 연도 구역 없이 이어서 보여요 · 별점 없는 영화는 맨 뒤");
                hint.setFont(FilmoaFonts.caption());
                hint.setForeground(TEXT_SECONDARY);
                hint.setAlignmentX(LEFT_ALIGNMENT);
                content.add(hint);
                content.add(Box.createVerticalStrut(12));
            }
            content.add(grid(visible, filter.year()));
        }
        content.add(Box.createVerticalGlue());
        cards.forEach(card -> card.setSelected(selected != null && card.movie().id() == selected.id()));
        bodyCards.show(body, CARD_LIST);
    }

    private JComponent yearHeader(int year, int count) {
        FlowLayout layout = new FlowLayout(FlowLayout.LEFT, 0, 0);
        layout.setAlignOnBaseline(true);
        JPanel header = new FixedHeightPanel(layout);
        JLabel yearLabel = new JLabel(year + "년");
        yearLabel.setFont(FilmoaFonts.h2());
        yearLabel.setForeground(TEXT_PRIMARY);
        JLabel countLabel = new JLabel(count + "편");
        countLabel.setFont(FilmoaFonts.caption());
        countLabel.setForeground(TEXT_SECONDARY);
        header.add(yearLabel);
        header.add(Box.createHorizontalStrut(8));
        header.add(countLabel);
        return header;
    }

    /** @param year 연도 구역이나 관람 연도 필터의 연도(카드에 그해 관람일·별점을 보인다). 없으면 null */
    private JComponent grid(List<Movie> movies, Integer year) {
        JPanel grid = new FixedHeightPanel(new PosterGridLayout(COLUMNS, 14, 20));
        for (Movie movie : movies) {
            MovieCard card = new MovieCard(movie, year, this::select, this::openDetail);
            cards.add(card); // 여러 해에 본 작품은 카드가 구역마다 하나씩 있다
            grid.add(card);
        }
        // 폭이 바뀌면 카드 높이(포스터 2:3)도 바뀌므로 다시 배치한다.
        grid.addComponentListener(new ComponentAdapter() {
            private int lastWidth = -1;

            @Override
            public void componentResized(ComponentEvent e) {
                if (grid.getWidth() != lastWidth) {
                    lastWidth = grid.getWidth();
                    grid.revalidate();
                }
            }
        });
        return grid;
    }

    private void select(Movie movie) {
        selected = movie;
        cards.forEach(card -> card.setSelected(movie != null && card.movie().id() == movie.id()));
        updateFooter(allMovies.size(), -1);
    }

    // ---------------------------------------------------------------- 하단 상태 바

    private void updateFooter(long total, int visibleCount) {
        boolean hasSelection = selected != null;
        detailButton.setEnabled(hasSelection);
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);

        if (hasSelection) {
            statusLabel.setText("‘" + selected.title() + "’ 선택됨 · 더블클릭하면 상세가 열려요");
            return;
        }
        int count = visibleCount >= 0 ? visibleCount : MovieQuery.apply(allMovies, filter, sort).size();
        statusLabel.setText(statusText(total, count));
    }

    private String statusText(long total, int count) {
        if (total == 0) {
            return "영화 0편";
        }
        if (count == 0) {
            return "0편 · 전체 " + total + "편 중";
        }
        if (filter.query() != null || filter.detailCount() > 0) {
            return String.join(" · ", conditionParts(false)) + " → " + count + "편";
        }
        if (filter.platform() != null) {
            return filter.platform().label() + "에서 본 영화 " + count + "편 · " + sort.label();
        }
        return "영화 " + count + "편 · " + sort.label();
    }

    /** "‘결심’ 검색 · 로맨스 · 3.5점 이상"처럼 지금 조건을 사람이 읽는 말로. */
    private List<String> conditionParts(boolean forEmptyState) {
        List<String> parts = new ArrayList<>();
        if (filter.query() != null) {
            parts.add("‘" + filter.query() + "’" + (forEmptyState ? "" : " 검색"));
        }
        if (filter.platform() != null) {
            parts.add(filter.platform().label());
        }
        if (filter.genre() != null) {
            parts.add(filter.genre());
        }
        if (filter.minRating() != null) {
            parts.add(String.format(Locale.ROOT, "%.1f점 이상", filter.minRating()));
        }
        if (filter.year() != null) {
            parts.add(filter.year() + "년");
        }
        return parts;
    }

    // ---------------------------------------------------------------- 다른 화면으로

    private void openDetail(Movie movie) {
        if (movie == null) {
            return;
        }
        if (MovieDetailDialog.open(this, repository, movie.id())) {
            reload(); // 상세에서 지우거나 고쳤으면 목록을 다시 그린다
        }
    }

    private void openEdit(Movie movie) {
        if (movie == null) {
            return;
        }
        java.awt.Frame owner = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        EditMovieDialog dialog = new EditMovieDialog(owner, repository, movie);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            reload();
        }
    }
    
    private void confirmDelete(Movie movie) {
        if (movie != null && MovieActions.deleteMovie(this, repository, movie)) {
            selected = null;
            reload();
        }
    }

    // ---------------------------------------------------------------- 보조 클래스

    /** 세로 BoxLayout 안에서 남는 높이를 가져가지 않는 패널. */
    private static final class FixedHeightPanel extends JPanel {
        FixedHeightPanel(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    /** 스크롤 영역 본문. 폭은 창에 맞추고, 내용이 짧으면 아래 빈 곳까지 채워 클릭을 받는다. */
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
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport viewport && viewport.getHeight() > getPreferredSize().height;
        }
    }
}
