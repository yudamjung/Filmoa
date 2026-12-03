package com.filmoa.ui.form;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.filmoa.model.FormField;
import com.filmoa.model.MovieDraft;

public class MovieInfoPanel extends JPanel {
    private static final Color DANGER_COLOR = new Color(0xC4, 0x1E, 0x1C);

    private final JTextField titleField = new JTextField(24);
    private final JLabel titleError = createErrorLabel();

    private final JTextField yearField = new JTextField(8);
    private final JLabel yearError = createErrorLabel();

    private final JLabel selectedGenresLabel = new JLabel("선택된 장르 없음");
    private final GenrePickerPopup genrePopup;

    private final JTextField posterPathField = new JTextField(18);
    private Long tmdbId = null;

    public MovieInfoPanel(List<String> availableGenres) {
        setLayout(new GridBagLayout());
        setOpaque(false);
        setBorder(BorderFactory.createTitledBorder("영화 정보"));

        genrePopup = new GenrePickerPopup(availableGenres, this::updateGenreLabel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 2, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. 제목 (필수)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        add(new JLabel("제목 *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(titleField, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.insets = new Insets(0, 6, 6, 6);
        add(titleError, gbc);

        // 2. 개봉연도
        gbc.insets = new Insets(4, 6, 2, 6);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        add(new JLabel("개봉연도"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(yearField, gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.insets = new Insets(0, 6, 6, 6);
        add(yearError, gbc);

        // 3. 장르 선택
        gbc.insets = new Insets(4, 6, 6, 6);
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        add(new JLabel("장르"), gbc);

        JPanel genreRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        genreRow.setOpaque(false);
        JButton genreBtn = new JButton("장르 선택");
        genreBtn.addActionListener(e -> genrePopup.show(genreBtn, 0, genreBtn.getHeight()));
        selectedGenresLabel.setForeground(new Color(0x55, 0x55, 0x58));
        genreRow.add(genreBtn);
        genreRow.add(selectedGenresLabel);

        gbc.gridx = 1; gbc.weightx = 1.0;
        add(genreRow, gbc);

        // 4. 포스터 파일 경로
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        add(new JLabel("포스터"), gbc);

        JPanel posterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        posterRow.setOpaque(false);
        posterPathField.setEditable(false);
        JButton browseBtn = new JButton("파일 찾기...");
        browseBtn.addActionListener(e -> choosePosterFile());
        JButton clearPosterBtn = new JButton("지우기");
        clearPosterBtn.addActionListener(e -> posterPathField.setText(""));
        posterRow.add(posterPathField);
        posterRow.add(browseBtn);
        posterRow.add(clearPosterBtn);

        gbc.gridx = 1; gbc.weightx = 1.0;
        add(posterRow, gbc);
    }

    private void choosePosterFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("이미지 파일 (JPG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            posterPathField.setText(file.getAbsolutePath());
        }
    }

    private void updateGenreLabel() {
        List<String> selected = genrePopup.getSelectedGenres();
        selectedGenresLabel.setText(selected.isEmpty() ? "선택된 장르 없음" : String.join(", ", selected));
    }

    public String getTitleText() {
        return titleField.getText();
    }

    public String getYearText() {
        return yearField.getText();
    }

    public MovieDraft toDraft() {
        String title = titleField.getText().trim();
        Integer year = null;
        String yText = yearField.getText().trim();
        if (!yText.isEmpty()) {
            try {
                year = Integer.parseInt(yText);
            } catch (NumberFormatException ignored) {}
        }
        String poster = posterPathField.getText().trim();
        return new MovieDraft(
                title,
                year,
                genrePopup.getSelectedGenres(),
                poster.isEmpty() ? null : poster,
                tmdbId
        );
    }

    public void setInitialValues(String title, Integer year, List<String> genres, String posterPath, Long tmdbId) {
        titleField.setText(title == null ? "" : title);
        yearField.setText(year == null ? "" : String.valueOf(year));
        genrePopup.setSelectedGenres(genres);
        updateGenreLabel();
        posterPathField.setText(posterPath == null ? "" : posterPath);
        this.tmdbId = tmdbId;
    }

    public void showErrors(Map<FormField, String> errors) {
        titleError.setText(errors.getOrDefault(FormField.TITLE, " "));
        yearError.setText(errors.getOrDefault(FormField.RELEASE_YEAR, " "));
    }

    private static JLabel createErrorLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(DANGER_COLOR);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 11f));
        return label;
    }
}