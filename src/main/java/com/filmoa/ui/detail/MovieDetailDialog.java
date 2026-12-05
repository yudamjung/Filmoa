package com.filmoa.ui.detail;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.Viewing;
import com.filmoa.ui.MovieActions;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.Popups;
import com.filmoa.ui.component.PosterView;
import com.filmoa.ui.component.StarRating;
import com.filmoa.ui.component.Tag;
import com.filmoa.ui.component.TextBlock;
import com.filmoa.ui.form.EditMovieDialog;
import com.filmoa.ui.form.ViewingDialog;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.BORDER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_REVIEW;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * S03 작품 상세(JDialog 모달, BorderLayout). 920×620으로 열고 크기 조절 가능(최소 820×560).
 * 위: 포스터·제목·대표 별점·작품 버튼 / 왼쪽: 관람 기록 목록 / 오른쪽: 선택한 관람의 감상(길면 이 영역만 스크롤).
 */
public class MovieDetailDialog extends JDialog {

    private final MovieRepository repository;
    private final long movieId;
    private Movie movie;
    private List<Viewing> viewings = List.of();
    private boolean changed;

    private final JPanel header = new JPanel(new BorderLayout(18, 0));
    private final JLabel listTitle = new JLabel();
    private final DefaultListModel<Viewing> listModel = new DefaultListModel<>();
    private final JList<Viewing> list = new JList<>(listModel);
    private final ReviewPanel review = new ReviewPanel();
    private final JScrollPane reviewScroll = new JScrollPane(review);

    /** 상세를 열고, 닫힌 뒤 목록을 다시 그려야 하면(삭제 등) true. */
    public static boolean open(Component parent, MovieRepository repository, long movieId) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        MovieDetailDialog dialog = new MovieDetailDialog(owner, repository, movieId);
        dialog.setVisible(true);
        return dialog.changed;
    }

    public MovieDetailDialog(Window owner, MovieRepository repository, long movieId) {
        super(owner, "작품 상세", ModalityType.APPLICATION_MODAL);
        this.repository = repository;
        this.movieId = movieId;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_WINDOW);
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        content.add(header, BorderLayout.NORTH);
        content.add(buildViewingList(), BorderLayout.WEST);
        content.add(buildReviewArea(), BorderLayout.CENTER);
        // 디자인 창 620은 제목줄 32 포함
        content.setPreferredSize(new Dimension(920, 588));
        setContentPane(content);

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        reload(null);
        pack();
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(owner);
    }

    // ------------------------------------------------------------ 데이터

    /** 저장소에서 다시 읽는다. keepViewingId가 있으면 그 관람을, 없으면 최신 관람을 고른다. */
    private void reload(Long keepViewingId) {
        // TODO(MySQL): 조회가 느려지면 SwingWorker로 옮긴다.
        movie = repository.findById(movieId).orElse(null);
        if (movie == null) {
            dispose();
            return;
        }
        viewings = repository.findViewings(movieId);
        rebuildHeader();

        listTitle.setText("관람 기록 " + viewings.size());
        listModel.clear();
        viewings.forEach(listModel::addElement);
        int index = 0;
        if (keepViewingId != null) {
            for (int i = 0; i < viewings.size(); i++) {
                if (viewings.get(i).id() == keepViewingId) {
                    index = i;
                }
            }
        }
        list.setSelectedIndex(index);
        showViewing(list.getSelectedValue());
    }

    /** 1차·2차… (날짜순). 목록은 최근 관람부터라 뒤에서 센다. */
    private int ordinalOf(Viewing viewing) {
        return viewings.size() - viewings.indexOf(viewing);
    }

    // ------------------------------------------------------------ 위쪽 헤더

    private void rebuildHeader() {
        header.removeAll();
        header.add(new PosterView(movie, PosterView.Style.DETAIL), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(movie.title());
        title.setFont(FilmoaFonts.h1());
        title.setForeground(TEXT_PRIMARY);
        List<String> metaParts = new ArrayList<>();
        if (movie.releaseYear() != null) {
            metaParts.add(String.valueOf(movie.releaseYear()));
        }
        metaParts.addAll(movie.genres());
        JLabel meta = label(String.join(" · ", metaParts), FilmoaFonts.body(), TEXT_SECONDARY);

        JPanel ratingRow = new JPanel();
        ratingRow.setOpaque(false);
        ratingRow.setLayout(new BoxLayout(ratingRow, BoxLayout.X_AXIS));
        if (movie.hasRating()) {
            StarRating stars = new StarRating(16);
            stars.setRating(movie.rating());
            ratingRow.add(stars);
            ratingRow.add(Box.createHorizontalStrut(8));
            ratingRow.add(label(String.format(Locale.ROOT, "%.1f", movie.rating()), FilmoaFonts.h4(), TEXT_PRIMARY));
        } else {
            ratingRow.add(label("별점 없음", FilmoaFonts.body(), TEXT_SECONDARY));
        }
        ratingRow.add(Box.createHorizontalStrut(8));
        ratingRow.add(label("대표 별점 · 최근 별점 기준 · 관람 " + movie.watchCount() + "회",
                FilmoaFonts.caption(), TEXT_SECONDARY));

        for (JComponent c : new JComponent[]{title, meta, ratingRow}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        info.add(Box.createVerticalGlue());
        info.add(title);
        info.add(Box.createVerticalStrut(6));
        info.add(meta);
        info.add(Box.createVerticalStrut(10));
        info.add(ratingRow);
        info.add(Box.createVerticalGlue());
        header.add(info, BorderLayout.CENTER);

        FilmoaButton edit = new FilmoaButton("작품 정보 수정", FilmoaButton.Kind.SECONDARY, FilmoaIcons.edit(), null);
        edit.addActionListener(e -> editMovie());
        FilmoaButton delete = new FilmoaButton("작품 삭제", FilmoaButton.Kind.DANGER, FilmoaIcons.trashDanger(), null);
        delete.addActionListener(e -> deleteMovie());
        // TODO(F13 티켓 PNG, Could): '티켓으로 저장' 버튼은 기능이 생기면 이 버튼들 아래에 점선 버튼으로 추가한다.
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(edit);
        buttons.add(delete);
        JPanel east = new JPanel(new BorderLayout());
        east.setOpaque(false);
        east.add(buttons, BorderLayout.NORTH);
        header.add(east, BorderLayout.EAST);

        header.revalidate();
        header.repaint();
    }

    // ------------------------------------------------------------ 왼쪽 관람 목록

    private JComponent buildViewingList() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(16, 22, 8, 16)));

        listTitle.setFont(FilmoaFonts.bodyStrong());
        listTitle.setForeground(TEXT_PRIMARY);
        FilmoaButton add = new FilmoaButton("관람 추가", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.COMPACT,
                FilmoaIcons.plusDark(), null);
        add.addActionListener(e -> openViewing(null));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(listTitle, BorderLayout.WEST);
        top.add(add, BorderLayout.EAST);

        list.setCellRenderer(new ViewingCellRenderer(this::ordinalOf));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setOpaque(false);
        list.setBackground(BG_WINDOW);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showViewing(list.getSelectedValue());
            }
        });
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_WINDOW);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ------------------------------------------------------------ 오른쪽 감상

    private JComponent buildReviewArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        reviewScroll.setBorder(BorderFactory.createEmptyBorder());
        reviewScroll.getViewport().setBackground(BG_WINDOW);
        reviewScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        reviewScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 56));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, 14, 0, 14)));
        FilmoaButton edit = new FilmoaButton("관람 수정", FilmoaButton.Kind.SECONDARY, FilmoaIcons.edit(), null);
        edit.addActionListener(e -> {
            if (list.getSelectedValue() != null) {
                openViewing(list.getSelectedValue());
            }
        });
        FilmoaButton delete = new FilmoaButton("관람 삭제", FilmoaButton.Kind.DANGER, FilmoaIcons.trashDanger(), null);
        delete.addActionListener(e -> deleteViewing(list.getSelectedValue()));
        bar.add(edit);
        bar.add(delete);

        panel.add(reviewScroll, BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);
        return panel;
    }

    private void showViewing(Viewing viewing) {
        review.display(viewing, viewing == null ? 0 : ordinalOf(viewing));
        SwingUtilities.invokeLater(() -> reviewScroll.getVerticalScrollBar().setValue(0));
    }

    /** 감상 영역. 폭은 창에 맞추고, 길면 세로로 스크롤한다. */
    private static final class ReviewPanel extends JPanel implements Scrollable {

        ReviewPanel() {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        }

        void display(Viewing viewing, int ordinal) {
            removeAll();
            if (viewing == null) {
                revalidate();
                repaint();
                return;
            }
            JPanel top = new JPanel();
            top.setOpaque(false);
            top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
            top.add(new Tag(ordinal + "차 관람"));
            top.add(Box.createHorizontalStrut(10));
            top.add(label(viewing.watchedOn().format(ViewingCellRenderer.DATE) + " · " + viewing.platform().label(),
                    FilmoaFonts.caption(), TEXT_SECONDARY));
            top.add(Box.createHorizontalGlue());
            StarRating stars = new StarRating(15);
            stars.setRating(viewing.rating());
            top.add(stars);
            add(top, BorderLayout.NORTH);

            if (!viewing.hasNote()) {
                JPanel empty = new JPanel(new GridBagLayout());
                empty.setOpaque(false);
                JPanel lines = new JPanel();
                lines.setOpaque(false);
                lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));
                JLabel title = label("이 관람에는 감상을 남기지 않았어요", FilmoaFonts.bodyStrong(), TEXT_PRIMARY);
                JLabel sub = label("관람 수정에서 별점과 감상을 더할 수 있어요", FilmoaFonts.caption(), TEXT_SECONDARY);
                title.setAlignmentX(CENTER_ALIGNMENT);
                sub.setAlignmentX(CENTER_ALIGNMENT);
                lines.add(title);
                lines.add(Box.createVerticalStrut(6));
                lines.add(sub);
                empty.add(lines);
                add(empty, BorderLayout.CENTER);
            } else {
                JPanel body = new JPanel();
                body.setOpaque(false);
                body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
                body.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
                if (viewing.oneLiner() != null) {
                    TextBlock quote = new TextBlock("“" + viewing.oneLiner() + "”", FilmoaFonts.quote(), TEXT_PRIMARY,
                            1.45f, StyleConstants.ALIGN_LEFT);
                    quote.setAlignmentX(LEFT_ALIGNMENT);
                    body.add(quote);
                }
                if (viewing.oneLiner() != null && viewing.review() != null) {
                    body.add(Box.createVerticalStrut(12));
                }
                if (viewing.review() != null) {
                    TextBlock text = new TextBlock(viewing.review(), FilmoaFonts.review(), TEXT_REVIEW,
                            1.75f, StyleConstants.ALIGN_LEFT);
                    text.setAlignmentX(LEFT_ALIGNMENT);
                    body.add(text);
                }
                body.add(Box.createVerticalGlue());
                add(body, BorderLayout.CENTER);
            }
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL ? visibleRect.height - 32 : visibleRect.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            // 내용이 짧으면 창 높이를 채워 '감상 없음' 안내가 가운데 오도록 한다.
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }

    // ------------------------------------------------------------ 추가·수정

    /** S03-1. editing이 null이면 관람 추가. 저장하면 그 관람을 골라 다시 보여 준다. */
    private void openViewing(Viewing editing) {
        ViewingDialog dialog = new ViewingDialog(this, repository, movie, editing);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            changed = true;
            reload(dialog.savedViewingId());
        }
    }

    private void editMovie() {
        Viewing current = list.getSelectedValue();
        EditMovieDialog dialog = new EditMovieDialog(this, repository, movie);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            changed = true;
            reload(current == null ? null : current.id());
        }
    }

    // ------------------------------------------------------------ 삭제

    private void deleteMovie() {
        if (MovieActions.deleteMovie(this, repository, movie)) {
            changed = true;
            dispose();
        }
    }

    private void deleteViewing(Viewing viewing) {
        if (viewing == null) {
            return;
        }
        if (viewings.size() <= 1) {
            // P6 · 마지막 관람은 단독으로 지울 수 없다 → 작품 삭제(P4)로 안내
            boolean deleteWholeMovie = Popups.confirmWarning(this, "마지막 관람 기록은 단독으로 삭제할 수 없어요",
                    "작품에는 관람 기록이 하나 이상 있어야 해요. 작품을 통째로 삭제할까요?", "작품 삭제");
            if (deleteWholeMovie) {
                deleteMovie();
            }
            return;
        }
        // P5 · 관람 삭제 확인
        String when = viewing.watchedOn().format(ViewingCellRenderer.DATE) + " " + viewing.platform().label();
        boolean confirmed = Popups.confirmDanger(this, "이 관람 기록을 삭제할까요?",
                when + " 관람의 별점과 감상이 삭제돼요. 대표 별점은 남은 관람 기준으로 바뀌어요.", "삭제");
        if (!confirmed) {
            return;
        }
        try {
            // TODO(MySQL): DELETE FROM viewing WHERE id = ? (대표 별점은 남은 관람으로 다시 계산)
            repository.deleteViewing(viewing.id());
            changed = true;
            reload(null);
        } catch (DataAccessException e) {
            Popups.deleteFailed(this); // P8
        }
    }

    private static JLabel label(String text, java.awt.Font font, java.awt.Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }
}
