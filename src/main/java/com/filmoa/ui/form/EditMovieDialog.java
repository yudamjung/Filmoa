package com.filmoa.ui.form;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.RecordValidator;
import com.filmoa.tmdb.TmdbSearchPanel;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.Popups;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.util.Objects;
import java.util.Optional;

import static com.filmoa.ui.theme.FilmoaColors.*;

/** S02 작품 정보 수정(모달 520×640, 크기 고정). 관람 기록은 여기서 고치지 않는다. */
public class EditMovieDialog extends JDialog {

    private final MovieRepository repo;
    private final Movie movie;
    private final MovieInfoPanel movieInfoPanel;
    private final JPanel errorBanner = new JPanel(new BorderLayout());

    private boolean saved = false;

    public EditMovieDialog(Window owner, MovieRepository repo, Movie movie) {
        super(owner, "작품 정보 수정", ModalityType.APPLICATION_MODAL);
        this.repo = repo;
        this.movie = movie;
        this.movieInfoPanel = new MovieInfoPanel(FormSupport.genres(repo), TmdbSearchPanel.defaultSource(), false);
        movieInfoPanel.setInitialValues(movie.title(), movie.releaseYear(), movie.genres(), movie.posterPath(),
                movie.tmdbId());

        errorBanner.setOpaque(false);
        errorBanner.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        errorBanner.setVisible(false);
        JPanel notice = new JPanel(new BorderLayout());
        notice.setOpaque(false);
        notice.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        notice.add(FormUi.banner(BG_SUBTLE, FilmoaIcons.infoGray(),
                "작품 정보만 고쳐요. 관람일·별점·감상은 상세 화면의 관람 기록에서 고칠 수 있어요.",
                FilmoaFonts.caption(), TEXT_SECONDARY));
        JPanel banners = FormUi.column();
        banners.add(errorBanner);
        banners.add(notice);
        errorBanner.setAlignmentX(LEFT_ALIGNMENT);
        notice.setAlignmentX(LEFT_ALIGNMENT);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        body.add(banners, BorderLayout.NORTH);
        body.add(movieInfoPanel, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_WINDOW);
        content.add(body, BorderLayout.CENTER);
        content.add(FormUi.footer("제목", this::dispose, this::onSave), BorderLayout.SOUTH);
        content.setPreferredSize(new Dimension(520, 608));
        setContentPane(content);
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onSave() {
        RecordValidator.Result result = RecordValidator.checkMovie(
                movieInfoPanel.getTitleText(),
                movieInfoPanel.getYearText()
        );
        movieInfoPanel.showErrors(result.errors());
        FormSupport.showSummary(errorBanner, result.errors().size());
        if (!result.isValid()) {
            return;
        }

        MovieDraft draft = movieInfoPanel.toDraft();
        try {
            Optional<Movie> other = conflict(draft);
            if (other.isPresent()) {
                showConflict(other.get()); // P3
                return;
            }
            repo.updateMovie(movie.id(), draft);
            saved = true;
            dispose();
        } catch (DataAccessException ex) {
            System.err.println("[Filmoa] 수정 실패: " + ex.getMessage() + " / " + ex.getCause());
            Popups.saveFailed(this); // P7
        }
    }

    /** 고친 내용이 다른 작품과 겹치는지. 제목·연도를 그대로 두면 예전부터 있던 같은 이름은 문제 삼지 않는다. */
    private Optional<Movie> conflict(MovieDraft draft) {
        if (draft.tmdbId() != null) {
            Optional<Movie> same = repo.findByTmdbId(draft.tmdbId()).filter(m -> m.id() != movie.id());
            if (same.isPresent()) {
                return same;
            }
        }
        boolean renamed = !RecordValidator.titleKey(draft.title()).equals(RecordValidator.titleKey(movie.title()))
                || !Objects.equals(draft.releaseYear(), movie.releaseYear());
        return renamed ? repo.findSameTitle(draft.title(), draft.releaseYear(), movie.id()) : Optional.empty();
    }

    private void showConflict(Movie other) {
        Popups.show(this, Popups.Kind.WARNING, "같은 영화가 이미 있어요",
                FormSupport.displayName(other) + "이 이미 기록되어 있어 이 내용으로 저장할 수 없어요. 제목이나 개봉연도를 확인해 주세요.",
                new FilmoaButton("확인", FilmoaButton.Kind.PRIMARY, FilmoaButton.Size.SMALL));
    }

    public boolean isSaved() {
        return saved;
    }
}
