package com.filmoa.ui.form;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.ViewingDraft;
import com.filmoa.tmdb.TmdbSearchPanel;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.Popups;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;
import java.util.OptionalLong;

import static com.filmoa.ui.theme.FilmoaColors.*;

/** S02 영화 기록 추가(모달 900×640, 크기 고정): 왼쪽 영화 정보 · 오른쪽 첫 관람. */
public class AddRecordDialog extends JDialog {

    private final MovieRepository repo;
    private final MovieInfoPanel movieInfoPanel;
    private final ViewingFieldsPanel viewingFieldsPanel = new ViewingFieldsPanel("첫 관람");
    private final JPanel errorBanner = new JPanel(new BorderLayout());

    private boolean saved = false;
    private long savedMovieId = -1L;

    public AddRecordDialog(Frame owner, MovieRepository repo) {
        super(owner, "영화 기록 추가", true);
        this.repo = repo;
        this.movieInfoPanel = new MovieInfoPanel(FormSupport.genres(repo), TmdbSearchPanel.defaultSource(), true);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 28));
        left.add(movieInfoPanel);
        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, 28, 0, 0)));
        right.add(viewingFieldsPanel);
        JPanel columns = new JPanel(new GridLayout(1, 2));
        columns.setOpaque(false);
        columns.add(left);
        columns.add(right);

        errorBanner.setOpaque(false);
        errorBanner.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        errorBanner.setVisible(false);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 22, 8, 22));
        body.add(errorBanner, BorderLayout.NORTH);
        body.add(columns, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_WINDOW);
        content.add(body, BorderLayout.CENTER);
        content.add(FormUi.footer("제목 · 관람일 · 관람 플랫폼", this::dispose, this::onSave), BorderLayout.SOUTH);
        content.setPreferredSize(new Dimension(900, 608)); // 디자인 창 640은 제목줄 32 포함
        setContentPane(content);
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onSave() {
        ViewingDraft viewingDraft = viewingFieldsPanel.toDraft();
        RecordValidator.Result result = RecordValidator.checkNewRecord(
                movieInfoPanel.getTitleText(),
                movieInfoPanel.getYearText(),
                viewingDraft
        );
        movieInfoPanel.showErrors(result.errors());
        viewingFieldsPanel.showErrors(result.errors());
        FormSupport.showSummary(errorBanner, result.errors().size());
        if (!result.isValid()) {
            return;
        }

        MovieDraft movieDraft = movieInfoPanel.toDraft();
        try {
            OptionalLong id = RecordSaver.save(repo, movieDraft, viewingDraft, this::askDuplicate);
            if (id.isPresent()) { // 팝업에서 취소하면 입력을 그대로 두고 창에 남는다
                savedMovieId = id.getAsLong();
                saved = true;
                dispose();
            }
        } catch (DataAccessException ex) {
            System.err.println("[Filmoa] 저장 실패: " + ex.getMessage() + " / " + ex.getCause());
            Popups.saveFailed(this); // P7
        }
    }

    /** P1(같은 TMDB 영화) · P2(같은 제목) 팝업. Esc나 창 닫기는 취소. */
    private RecordSaver.Choice askDuplicate(RecordSaver.Duplicate duplicate) {
        Movie movie = duplicate.movie();
        String name = FormSupport.displayName(movie);
        FilmoaButton cancel = new FilmoaButton("취소", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.SMALL);
        FilmoaButton asNew = new FilmoaButton("새 작품으로 저장", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.SMALL);
        FilmoaButton add = new FilmoaButton("기존 작품에 관람 추가", FilmoaButton.Kind.PRIMARY, FilmoaButton.Size.SMALL);
        FilmoaButton clicked = duplicate.sameTmdb()
                ? Popups.show(this, Popups.Kind.INFO, name + "은 이미 기록되어 있어요",
                        "다시 보신 건가요? 이번에 입력한 관람을 기존 작품의 관람 기록으로 더해요. "
                                + "같은 영화라 새 작품으로는 저장할 수 없어요.", cancel, add)
                : Popups.show(this, Popups.Kind.INFO, "같은 제목의 영화가 이미 있어요",
                        name + "과 같은 영화인가요? 다른 영화라면 새 작품으로 저장하세요.", cancel, asNew, add);
        if (clicked == add) {
            return RecordSaver.Choice.ADD_TO_EXISTING;
        }
        return clicked == asNew ? RecordSaver.Choice.SAVE_AS_NEW : RecordSaver.Choice.CANCEL;
    }

    public boolean isSaved() {
        return saved;
    }

    public long savedMovieId() {
        return savedMovieId;
    }
}
