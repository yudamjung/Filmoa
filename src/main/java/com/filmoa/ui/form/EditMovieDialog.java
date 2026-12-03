package com.filmoa.ui.form;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.RecordValidator;

public class EditMovieDialog extends JDialog {
    private static final Color ACCENT_COLOR = new Color(0xC4, 0x46, 0x1A);
    private static final Color DANGER_COLOR = new Color(0xC4, 0x1E, 0x1C);

    private final MovieRepository repo;
    private final Movie movie;
    private final MovieInfoPanel movieInfoPanel;
    private final JLabel summaryErrorLabel = new JLabel(" ");

    private boolean saved = false;

    public EditMovieDialog(Frame owner, MovieRepository repo, Movie movie) {
        super(owner, "작품 정보 수정", true);
        this.repo = repo;
        this.movie = movie;

        List<String> genres = (repo != null) ? safeAllGenres() : GenrePickerPopup.DEFAULT_GENRES;
        this.movieInfoPanel = new MovieInfoPanel(genres);

        // 기존 작품 정보 채우기
        if (movie != null) {
            movieInfoPanel.setInitialValues(
                    movie.title(),
                    movie.releaseYear(),
                    movie.genres(),
                    movie.posterPath(),
                    null
            );
        }

        initLayout();
        pack();
        setMinimumSize(new java.awt.Dimension(480, 340));
        setLocationRelativeTo(owner);
    }

    private List<String> safeAllGenres() {
        try {
            return repo.allGenres();
        } catch (Exception e) {
            return GenrePickerPopup.DEFAULT_GENRES;
        }
    }

    private void initLayout() {
        setLayout(new BorderLayout(0, 8));

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        content.add(movieInfoPanel, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBorder(BorderFactory.createEmptyBorder(8, 14, 12, 14));

        summaryErrorLabel.setForeground(DANGER_COLOR);
        bottomBar.add(summaryErrorLabel, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelBtn = new JButton("취소");
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = new JButton("저장");
        saveBtn.setBackground(ACCENT_COLOR);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> onSave());

        btnGroup.add(cancelBtn);
        btnGroup.add(saveBtn);
        bottomBar.add(btnGroup, BorderLayout.EAST);

        add(bottomBar, BorderLayout.SOUTH);
    }

    private void onSave() {
        RecordValidator.Result result = RecordValidator.checkMovie(
                movieInfoPanel.getTitleText(),
                movieInfoPanel.getYearText()
        );

        movieInfoPanel.showErrors(result.errors());

        if (!result.isValid()) {
            summaryErrorLabel.setText(result.errors().size() + "개 항목을 확인해 주세요");
            return;
        }
        summaryErrorLabel.setText(" ");

        MovieDraft draft = movieInfoPanel.toDraft();
        try {
            repo.updateMovie(movie.id(), draft);
            saved = true;
            dispose();
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this,
                    "수정에 실패했습니다: " + ex.getMessage(),
                    "수정 실패", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}