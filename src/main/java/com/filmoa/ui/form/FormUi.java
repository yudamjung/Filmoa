package com.filmoa.ui.form;

import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.RoundedPanel;
import com.filmoa.ui.theme.FilmoaFonts;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

import static com.filmoa.ui.theme.FilmoaColors.*;

/** S02·S03-1 폼에서 함께 쓰는 모양(제목·라벨·입력 칸·안내 띠·아래 버튼 줄). */
final class FormUi {

    private FormUi() {
    }

    static JPanel column() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    /** 세로 열에 왼쪽 정렬로 넣는다. 높이는 늘어나지 않는다. */
    static void stack(JPanel column, JComponent child, int gapAfter) {
        JPanel holder = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        holder.setOpaque(false);
        holder.setAlignmentX(Component.LEFT_ALIGNMENT);
        holder.add(child);
        column.add(holder);
        if (gapAfter > 0) {
            column.add(Box.createVerticalStrut(gapAfter));
        }
    }

    static JLabel text(String value, java.awt.Font font, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static JLabel heading(String value) {
        return text(value, FilmoaFonts.h4(), TEXT_PRIMARY);
    }

    /** 칸 이름. 필수면 앰버 별표. */
    static JLabel fieldLabel(String name, boolean required) {
        String html = required ? "<html>" + name + " <font color='" + hex(TEXT_ACCENT) + "'>*</font></html>" : name;
        return text(html, FilmoaFonts.label(), TEXT_LABEL);
    }

    static JLabel errorLabel() {
        JLabel label = text(" ", FilmoaFonts.caption(), TEXT_DANGER);
        label.setVisible(false);
        return label;
    }

    static void input(JTextField field, String placeholder) {
        field.setFont(FilmoaFonts.body());
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE, "arc:8; placeholderForeground:" + hex(TEXT_PLACEHOLDER));
        field.setPreferredSize(new Dimension(80, 32));
    }

    /** 오류가 있으면 칸에 빨간 테두리·바탕을, 아래에 문구를 보인다. */
    static void showError(JComponent input, JLabel label, String message) {
        boolean error = message != null;
        input.putClientProperty(FlatClientProperties.OUTLINE, error ? BORDER_DANGER : null);
        input.setBackground(error ? BG_DANGER_SUBTLE : BG_WINDOW);
        label.setText(error ? message : " ");
        label.setVisible(error);
        input.repaint();
    }

    static RoundedPanel banner(Color background, Icon icon, String message, java.awt.Font font, Color color) {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(8, 0), 8, background);
        panel.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        panel.add(new JLabel(icon), BorderLayout.WEST);
        panel.add(text(message, font, color), BorderLayout.CENTER);
        return panel;
    }

    /** 아래 버튼 줄(높이 60): 필수 입력 안내 + 취소·저장. */
    static JPanel footer(String required, Runnable onCancel, Runnable onSave) {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setBackground(BG_FOOTER);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, 22, 0, 22)));
        footer.setPreferredSize(new Dimension(0, 60));
        footer.add(text("<html><font color='" + hex(TEXT_ACCENT) + "'>*</font> 필수 입력: " + required + "</html>",
                FilmoaFonts.caption(), TEXT_SECONDARY));
        footer.add(Box.createHorizontalGlue());
        FilmoaButton cancel = new FilmoaButton("취소", FilmoaButton.Kind.SECONDARY);
        cancel.addActionListener(e -> onCancel.run());
        FilmoaButton save = new FilmoaButton("저장", FilmoaButton.Kind.PRIMARY);
        save.addActionListener(e -> onSave.run());
        footer.add(cancel);
        footer.add(Box.createHorizontalStrut(8));
        footer.add(save);
        return footer;
    }
}
