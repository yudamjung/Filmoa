package com.filmoa.ui.component;

import com.filmoa.model.Movie;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * Figma 'Movie Card'(MovieCardPanel). 포스터(2:3) + 제목·장르(한 줄 말줄임) + 관람 월일·별점.
 * 클릭하면 선택(앰버 링), 더블클릭하면 상세를 연다. 폭은 PosterGridLayout이 정한다.
 */
public class MovieCard extends JPanel {

    private static final DateTimeFormatter MONTH_DAY = DateTimeFormatter.ofPattern("MM.dd");
    private static final int POSTER_GAP = 6;
    private static final int META_TOP = 4;

    private final Movie movie;
    private final PosterView poster;
    private final JLabel title = new JLabel();
    private final JLabel genre = new JLabel();
    private final JLabel date = new JLabel();
    private final JLabel rating = new JLabel();

    public MovieCard(Movie movie, Consumer<Movie> onSelect, Consumer<Movie> onOpen) {
        this(movie, null, onSelect, onOpen);
    }

    /**
     * @param year 연도 구역·관람 연도 필터의 연도. 고르면 그해 마지막 관람일과 그해 별점을 보이고,
     *             null이면 최근 관람일과 대표 별점을 보인다
     */
    public MovieCard(Movie movie, Integer year, Consumer<Movie> onSelect, Consumer<Movie> onOpen) {
        super(null);
        this.movie = movie;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(movie.title());

        poster = new PosterView(movie);

        title.setText(movie.title());
        title.setFont(FilmoaFonts.bodyStrong());
        title.setForeground(TEXT_PRIMARY);

        genre.setText(movie.genreText());
        genre.setFont(FilmoaFonts.captionSmall());
        genre.setForeground(TEXT_SECONDARY);

        date.setText(movie.lastWatchedFor(year).format(MONTH_DAY));
        Double shownRating = movie.ratingFor(year);
        date.setFont(FilmoaFonts.caption());
        date.setForeground(TEXT_SECONDARY);

        if (shownRating != null) {
            rating.setIcon(FilmoaIcons.star(12));
            rating.setIconTextGap(3);
            rating.setText(String.format(Locale.ROOT, "%.1f", shownRating));
            rating.setFont(FilmoaFonts.label());
            rating.setForeground(TEXT_PRIMARY);
        } else {
            rating.setText("별점 없음");
            rating.setFont(FilmoaFonts.caption());
            rating.setForeground(TEXT_SECONDARY);
        }

        add(poster);
        add(title);
        add(genre);
        add(date);
        add(rating);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    onSelect.accept(movie);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    onOpen.accept(movie);
                }
            }
        });
    }

    public Movie movie() {
        return movie;
    }

    public void setSelected(boolean selected) {
        poster.setSelected(selected);
    }

    /** 폭이 정해지면 높이는 포스터(폭 × 1.5) + 정보 줄로 정해진다. */
    public int heightForWidth(int width) {
        return posterHeight(width) + POSTER_GAP + infoHeight();
    }

    private static int posterHeight(int width) {
        return Math.round(width * 1.5f);
    }

    private int infoHeight() {
        return title.getPreferredSize().height + genre.getPreferredSize().height + META_TOP
                + Math.max(date.getPreferredSize().height, rating.getPreferredSize().height);
    }

    @Override
    public Dimension getPreferredSize() {
        int width = getWidth() > 0 ? getWidth() : 147;
        return new Dimension(width, heightForWidth(width));
    }

    @Override
    public void doLayout() {
        int w = getWidth();
        int y = 0;
        int ph = posterHeight(w);
        poster.setBounds(0, y, w, ph);
        y += ph + POSTER_GAP;
        int th = title.getPreferredSize().height;
        title.setBounds(0, y, w, th);
        y += th;
        int gh = genre.getPreferredSize().height;
        genre.setBounds(0, y, w, gh);
        y += gh + META_TOP;
        Dimension rd = rating.getPreferredSize();
        Dimension dd = date.getPreferredSize();
        int mh = Math.max(rd.height, dd.height);
        rating.setBounds(w - rd.width, y, rd.width, mh);
        date.setBounds(0, y, Math.max(0, w - rd.width - 4), mh);
    }
}
