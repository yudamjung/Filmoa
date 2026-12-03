package com.filmoa.ui.component;

import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Cursor;
import java.awt.Dimension;
import java.util.function.Consumer;

import static com.filmoa.ui.theme.FilmoaColors.BG_CONTROL;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PLACEHOLDER;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.hex;

/** 상단 제목 검색창(높이 34, 모서리 9, 최대 폭 420). JTextField, Enter로 검색한다. */
public class SearchField extends RoundedPanel {

    private final JTextField field = new JTextField();
    private final JButton clearButton = new JButton(FilmoaIcons.clear());
    private Consumer<String> onSearch = query -> { };

    public SearchField(String placeholder) {
        super(null, 9, BG_CONTROL);
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        setAlignmentY(CENTER_ALIGNMENT); // 지우기 버튼이 나타나도 정렬이 바뀌지 않게 고정

        field.setFont(FilmoaFonts.body());
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_CONTROL);
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setOpaque(false);
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE,
                "placeholderForeground:" + hex(TEXT_PLACEHOLDER) + "; focusedBackground:" + hex(BG_CONTROL));
        field.addActionListener(e -> onSearch.accept(field.getText()));
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateClearButton();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateClearButton();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateClearButton();
            }
        });

        clearButton.setToolTipText("검색어 지우기");
        clearButton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        clearButton.setFocusable(false);
        clearButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearButton.setVisible(false);
        clearButton.addActionListener(e -> {
            field.setText("");
            onSearch.accept("");
            field.requestFocusInWindow();
        });

        add(new JLabel(FilmoaIcons.search()));
        add(Box.createHorizontalStrut(8));
        add(field);
        add(Box.createHorizontalStrut(8));
        add(clearButton);
    }

    private void updateClearButton() {
        boolean visible = !field.getText().isEmpty();
        if (clearButton.isVisible() != visible) {
            clearButton.setVisible(visible);
            revalidate();
        }
    }

    public void setOnSearch(Consumer<String> onSearch) {
        this.onSearch = onSearch;
    }

    public void setText(String text) {
        field.setText(text);
    }

    public String getText() {
        return field.getText();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(310, 34);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(180, 34);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(420, 34);
    }
}
