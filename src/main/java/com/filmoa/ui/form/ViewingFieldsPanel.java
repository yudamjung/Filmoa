package com.filmoa.ui.form;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

import com.filmoa.model.FormField;
import com.filmoa.model.Platform;
import com.filmoa.model.ViewingDraft;

public class ViewingFieldsPanel extends JPanel {
    private static final Color DANGER_COLOR = new Color(0xC4, 0x1E, 0x1C);

    private final JSpinner dateSpinner;
    private final JLabel dateError = createErrorLabel();

    private final JComboBox<Platform> platformCombo;
    private final JLabel platformError = createErrorLabel();

    private final StarRatingInput starRatingInput = new StarRatingInput();

    private final JTextField oneLinerField = new JTextField(24);
    private final JLabel oneLinerError = createErrorLabel();

    private final JTextArea reviewArea = new JTextArea(4, 24);

    public ViewingFieldsPanel(String borderTitle) {
        setLayout(new GridBagLayout());
        setOpaque(false);
        if (borderTitle != null) {
            setBorder(BorderFactory.createTitledBorder(borderTitle));
        }

        // 관람일 Spinner (기본값: 오늘)
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);

        // 플랫폼 10개 콤보박스 (맨 앞에 null을 넣어 미선택 상태 표현)
        platformCombo = new JComboBox<>();
        platformCombo.addItem(null);
        for (Platform p : Platform.values()) {
            platformCombo.addItem(p);
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 2, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. 관람일 (필수)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        add(new JLabel("관람일 *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(dateSpinner, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.insets = new Insets(0, 6, 6, 6);
        add(dateError, gbc);

        // 2. 관람 플랫폼 (필수)
        gbc.insets = new Insets(4, 6, 2, 6);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        add(new JLabel("플랫폼 *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(platformCombo, gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.insets = new Insets(0, 6, 6, 6);
        add(platformError, gbc);

        // 3. 별점
        gbc.insets = new Insets(4, 6, 6, 6);
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        add(new JLabel("별점"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(starRatingInput, gbc);

        // 4. 한줄평
        gbc.insets = new Insets(4, 6, 2, 6);
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        add(new JLabel("한줄평"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(oneLinerField, gbc);

        gbc.gridx = 1; gbc.gridy = 6; gbc.insets = new Insets(0, 6, 6, 6);
        add(oneLinerError, gbc);

        // 5. 리뷰
        gbc.insets = new Insets(4, 6, 6, 6);
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        add(new JLabel("리뷰"), gbc);

        reviewArea.setLineWrap(true);
        reviewArea.setWrapStyleWord(true);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        add(new JScrollPane(reviewArea), gbc);
    }

    public ViewingDraft toDraft() {
        Date rawDate = (Date) dateSpinner.getValue();
        LocalDate watchedOn = (rawDate == null) ? null
                : rawDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        Platform platform = (Platform) platformCombo.getSelectedItem();
        Integer rating = starRatingInput.getRatingAsInt();

        String oneLiner = oneLinerField.getText().trim();
        String review = reviewArea.getText().trim();

        return new ViewingDraft(
                watchedOn,
                platform,
                rating,
                oneLiner.isEmpty() ? null : oneLiner,
                review.isEmpty() ? null : review
        );
    }

    public void setInitialValues(LocalDate watchedOn, Platform platform, Double rating, String oneLiner, String review) {
        if (watchedOn != null) {
            Date date = Date.from(watchedOn.atStartOfDay(ZoneId.systemDefault()).toInstant());
            dateSpinner.setValue(date);
        }
        platformCombo.setSelectedItem(platform);
        starRatingInput.setRating(rating);
        oneLinerField.setText(oneLiner == null ? "" : oneLiner);
        reviewArea.setText(review == null ? "" : review);
    }

    public void showErrors(Map<FormField, String> errors) {
        dateError.setText(errors.getOrDefault(FormField.WATCHED_ON, " "));
        platformError.setText(errors.getOrDefault(FormField.PLATFORM, " "));
        oneLinerError.setText(errors.getOrDefault(FormField.ONE_LINER, " "));
    }

    private static JLabel createErrorLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(DANGER_COLOR);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 11f));
        return label;
    }
}