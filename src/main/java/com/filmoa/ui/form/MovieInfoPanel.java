package com.filmoa.ui.form;

import com.filmoa.model.FormField;
import com.filmoa.model.Movie;
import com.filmoa.model.MovieDraft;
import com.filmoa.tmdb.PosterLoader;
import com.filmoa.tmdb.TmdbGenres;
import com.filmoa.tmdb.TmdbMovie;
import com.filmoa.tmdb.TmdbSearchPanel;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.PosterView;
import com.filmoa.ui.component.RoundedPanel;
import com.filmoa.ui.component.WrapLayout;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.filmoa.ui.theme.FilmoaColors.*;

/** S02 '영화 정보' 열: TMDB 검색(키가 있을 때) · 포스터 · 제목 · 개봉 연도 · 장르. */
public class MovieInfoPanel extends JPanel {

    private final JTextField titleField = new JTextField();
    private final JLabel titleError = FormUi.errorLabel();
    private final JTextField yearField = new JTextField();
    private final JLabel yearError = FormUi.errorLabel();

    private final JPanel genreRow = new JPanel(new WrapLayout(5, 5));
    private final GenrePickerPopup genrePopup;
    private final JPanel posterSlot = new JPanel(new BorderLayout());

    private final TmdbSearchPanel search;
    private String posterPath;
    private Long tmdbId;

    public MovieInfoPanel(List<String> availableGenres, TmdbSearchPanel.Source source, boolean addMode) {
        setLayout(new BorderLayout());
        setOpaque(false);
        genrePopup = new GenrePickerPopup(availableGenres, this::updateGenres);
        search = source == null ? null : new TmdbSearchPanel(source);

        JPanel column = FormUi.column();
        FormUi.stack(column, FormUi.heading("영화 정보"), 14);
        if (search != null) {
            search.onSelect(this::applyTmdb);
            FormUi.stack(column, search, 14);
        }

        posterSlot.setOpaque(false);
        FilmoaButton browse = new FilmoaButton("파일 선택", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.SMALL);
        browse.addActionListener(e -> choosePosterFile());
        JPanel browseRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        browseRow.setOpaque(false);
        browseRow.add(browse);
        JPanel posterColumn = new JPanel(new BorderLayout(0, 6));
        posterColumn.setOpaque(false);
        posterColumn.add(posterSlot, BorderLayout.CENTER);
        posterColumn.add(browseRow, BorderLayout.SOUTH);

        FormUi.input(titleField, "영화 제목");
        FormUi.input(yearField, "예: 2010");
        JPanel fields = FormUi.column();
        FormUi.stack(fields, FormUi.fieldLabel("제목", true), 6);
        FormUi.stack(fields, titleField, 5);
        FormUi.stack(fields, titleError, 7);
        FormUi.stack(fields, FormUi.fieldLabel("개봉 연도", false), 6);
        FormUi.stack(fields, yearField, 5);
        FormUi.stack(fields, yearError, 0);

        JPanel posterRow = new JPanel(new BorderLayout(14, 0));
        posterRow.setOpaque(false);
        JPanel west = new JPanel(new BorderLayout());
        west.setOpaque(false);
        west.add(posterColumn, BorderLayout.NORTH);
        posterRow.add(west, BorderLayout.WEST);
        posterRow.add(fields, BorderLayout.CENTER);
        FormUi.stack(column, posterRow, 14);

        genreRow.setOpaque(false);
        FormUi.stack(column, FormUi.fieldLabel("장르", false), 6);
        FormUi.stack(column, genreRow, 5);
        FormUi.stack(column, FormUi.text("[장르 편집]에서 여러 개 고를 수 있어요.",
                FilmoaFonts.captionSmall(), TEXT_SECONDARY), 0);
        if (addMode) {
            FormUi.stack(column, FormUi.text("TMDB로 고르면 자동으로 채워져요.",
                    FilmoaFonts.captionSmall(), TEXT_SECONDARY), 0);
        }

        add(column, BorderLayout.NORTH);
        titleField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePosterTitle();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePosterTitle();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
        updateGenres();
        updatePoster();
    }

    /** TMDB 결과를 고르면 제목·개봉 연도·장르·포스터를 채운다. 채운 값은 직접 고칠 수 있다. */
    private void applyTmdb(TmdbMovie movie) {
        setInitialValues(movie.title(), movie.releaseYear(), TmdbGenres.names(movie.genreIds()),
                movie.posterPath(), movie.tmdbId());
        if (PosterLoader.isTmdbPath(movie.posterPath())) {
            PosterLoader.get().load(movie.posterPath(), image -> { }, () -> {
                if (movie.posterPath().equals(posterPath)) {
                    posterPath = null; // 안내 문구대로 포스터 없이 저장한다
                    updatePoster();
                    search.showPosterFailed();
                }
            });
        }
    }

    private void choosePosterFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("이미지 (jpg, png)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            posterPath = file.getAbsolutePath();
            updatePoster();
        }
    }

    private void updatePosterTitle() {
        if (posterPath != null) {
            updatePoster();
        }
    }

    private void updatePoster() {
        String title = titleField.getText().strip();
        Movie preview = new Movie(0, null, title.isEmpty() ? " " : title, null, List.of(), LocalDate.now(), null,
                Set.of(), 1, posterPath);
        posterSlot.removeAll();
        posterSlot.add(new PosterView(preview, PosterView.Style.FORM));
        posterSlot.revalidate();
        posterSlot.repaint();
    }

    private void updateGenres() {
        genreRow.removeAll();
        List<String> selected = genrePopup.getSelectedGenres();
        if (selected.isEmpty()) {
            JLabel none = FormUi.text("장르 없음", FilmoaFonts.caption(), TEXT_SECONDARY);
            none.setPreferredSize(new Dimension(none.getPreferredSize().width, 26));
            genreRow.add(none);
        } else {
            selected.forEach(genre -> genreRow.add(genreChip(genre)));
        }
        FilmoaButton edit = new FilmoaButton(selected.isEmpty() ? "장르 선택" : "장르 편집", FilmoaButton.Kind.SECONDARY,
                FilmoaButton.Size.SMALL, selected.isEmpty() ? FilmoaIcons.plusDark() : FilmoaIcons.edit(), null);
        edit.addActionListener(e -> genrePopup.show(edit, 0, edit.getHeight() + 4));
        genreRow.add(edit);
        genreRow.revalidate();
        genreRow.repaint();
    }

    private static JPanel genreChip(String genre) {
        RoundedPanel chip = new RoundedPanel(new BorderLayout(), 12, BG_INVERSE);
        chip.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        chip.add(FormUi.text(genre, FilmoaFonts.captionSmallStrong(), TEXT_ON_DARK));
        chip.setPreferredSize(new Dimension(chip.getPreferredSize().width, 24));
        return chip;
    }

    public String getTitleText() {
        return titleField.getText();
    }

    public String getYearText() {
        return yearField.getText();
    }

    public MovieDraft toDraft() {
        Integer year = null;
        String yearText = yearField.getText().strip();
        if (!yearText.isEmpty()) {
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException ignored) {
                // RecordValidator가 먼저 걸러 낸다
            }
        }
        return new MovieDraft(titleField.getText().strip(), year, genrePopup.getSelectedGenres(), posterPath, tmdbId);
    }

    public void setInitialValues(String title, Integer year, List<String> genres, String posterPath, Long tmdbId) {
        this.posterPath = posterPath;
        this.tmdbId = tmdbId;
        titleField.setText(title == null ? "" : title);
        yearField.setText(year == null ? "" : String.valueOf(year));
        genrePopup.setSelectedGenres(genres);
        updateGenres();
        updatePoster();
    }

    public void showErrors(Map<FormField, String> errors) {
        FormUi.showError(titleField, titleError, errors.get(FormField.TITLE));
        FormUi.showError(yearField, yearError, errors.get(FormField.RELEASE_YEAR));
        revalidate();
    }
}
