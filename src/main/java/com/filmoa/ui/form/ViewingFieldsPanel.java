package com.filmoa.ui.form;

import com.filmoa.model.FormField;
import com.filmoa.model.Platform;
import com.filmoa.model.ViewingDraft;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

import static com.filmoa.ui.theme.FilmoaColors.*;

/** 관람 입력 열(S02 '첫 관람', S03-1): 관람일 · 관람 플랫폼 · 별점 · 한줄평 · 리뷰. */
public class ViewingFieldsPanel extends JPanel {

    private final JSpinner dateSpinner;
    private final JLabel dateError = FormUi.errorLabel();
    private final JComboBox<Platform> platformCombo = new JComboBox<>();
    private final JLabel platformError = FormUi.errorLabel();
    private final StarRatingInput starRatingInput = new StarRatingInput();
    private final JTextField oneLinerField = new JTextField();
    private final JLabel oneLinerError = FormUi.errorLabel();
    private static final String REVIEW_HINT = "기억에 남는 대사와 생각을 자유롭게 적어 보세요";

    /** FlatLaf는 JTextArea의 안내 글을 그리지 않아 직접 그린다. */
    private final JTextArea reviewArea = new JTextArea() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getDocument().getLength() == 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(TEXT_PLACEHOLDER);
                g2.drawString(REVIEW_HINT, getInsets().left, getInsets().top + g2.getFontMetrics().getAscent());
                g2.dispose();
            }
        }
    };

    public ViewingFieldsPanel(String heading) {
        setLayout(new BorderLayout());
        setOpaque(false);

        dateSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy.MM.dd"));
        dateSpinner.setFont(FilmoaFonts.body());
        dateSpinner.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        JFormattedTextField dateText = dateText();
        dateText.setFont(FilmoaFonts.body());
        dateText.setHorizontalAlignment(JTextField.LEFT);
        dateText.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, FilmoaIcons.calendarField());
        dateSpinner.setPreferredSize(new Dimension(100, 32));

        // 플랫폼은 한국어 이름으로 보인다. 맨 앞의 null은 '플랫폼 선택'(미선택)
        platformCombo.addItem(null);
        for (Platform platform : Platform.values()) {
            platformCombo.addItem(platform);
        }
        platformCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
                                                          boolean focus) {
                String label = value instanceof Platform p ? p.label() : "플랫폼 선택";
                return super.getListCellRendererComponent(list, label, index, selected, focus);
            }
        });
        platformCombo.setMaximumRowCount(Platform.values().length + 1);
        platformCombo.setFont(FilmoaFonts.body());
        platformCombo.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        platformCombo.setPreferredSize(new Dimension(100, 32));

        FormUi.input(oneLinerField, "한 줄로 남기기 (100자 이내)");
        reviewArea.setFont(FilmoaFonts.body());
        reviewArea.setLineWrap(true);
        reviewArea.setWrapStyleWord(true);
        reviewArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane review = new JScrollPane(reviewArea);
        review.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        review.setPreferredSize(new Dimension(100, 150));

        JPanel dateColumn = FormUi.column();
        FormUi.stack(dateColumn, FormUi.fieldLabel("관람일", true), 6);
        FormUi.stack(dateColumn, dateSpinner, 5);
        FormUi.stack(dateColumn, dateError, 0);
        JPanel platformColumn = FormUi.column();
        FormUi.stack(platformColumn, FormUi.fieldLabel("관람 플랫폼", true), 6);
        FormUi.stack(platformColumn, platformCombo, 5);
        FormUi.stack(platformColumn, platformError, 0);
        JPanel top = new JPanel(new GridLayout(1, 2, 12, 0));
        top.setOpaque(false);
        top.add(north(dateColumn));
        top.add(north(platformColumn));

        JPanel column = FormUi.column();
        if (heading != null) {
            FormUi.stack(column, FormUi.heading(heading), 14);
        }
        FormUi.stack(column, top, 9);
        FormUi.stack(column, FormUi.fieldLabel("별점", false), 6);
        FormUi.stack(column, starRatingInput, 14);
        FormUi.stack(column, FormUi.fieldLabel("한줄평", false), 6);
        FormUi.stack(column, oneLinerField, 5);
        FormUi.stack(column, oneLinerError, 9);
        FormUi.stack(column, FormUi.fieldLabel("리뷰", false), 6);
        FormUi.stack(column, review, 0);
        add(column, BorderLayout.NORTH);
    }

    private static JPanel north(JPanel content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }

    private JFormattedTextField dateText() {
        return ((JSpinner.DefaultEditor) dateSpinner.getEditor()).getTextField();
    }

    public ViewingDraft toDraft() {
        Date rawDate = (Date) dateSpinner.getValue();
        LocalDate watchedOn = (rawDate == null) ? null
                : rawDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        Platform platform = (Platform) platformCombo.getSelectedItem();
        Integer rating = starRatingInput.getRatingAsInt();

        String oneLiner = oneLinerField.getText().strip();
        String review = reviewArea.getText().strip();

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
        reviewArea.setCaretPosition(0);
    }

    public void showErrors(Map<FormField, String> errors) {
        FormUi.showError(dateSpinner, dateError, errors.get(FormField.WATCHED_ON));
        dateText().setBackground(dateSpinner.getBackground());
        FormUi.showError(platformCombo, platformError, errors.get(FormField.PLATFORM));
        FormUi.showError(oneLinerField, oneLinerError, errors.get(FormField.ONE_LINER));
        revalidate();
    }
}
