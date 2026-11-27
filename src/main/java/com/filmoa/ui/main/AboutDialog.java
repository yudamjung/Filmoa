package com.filmoa.ui.main;

import com.filmoa.App;
import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.component.RoundedPanel;
import com.filmoa.ui.component.TextBlock;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.text.StyleConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;

import static com.filmoa.ui.theme.FilmoaColors.BG_ACCENT;
import static com.filmoa.ui.theme.FilmoaColors.BG_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.BG_WINDOW;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_PRIMARY;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_SECONDARY;

/**
 * S05 앱 정보(JDialog, 도움말 › 앱 정보). 460×470, 크기 고정.
 * TMDB API 이용 조건에 따라 TMDB 로고와 출처 문구를 함께 보여 준다.
 */
class AboutDialog extends JDialog {

    AboutDialog(Window owner) {
        super(owner, "앱 정보", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_WINDOW);
        content.add(buildBody(), BorderLayout.CENTER);
        content.add(buildFooter(), BorderLayout.SOUTH);
        // 디자인 창 470은 제목줄 32 포함
        content.setPreferredSize(new Dimension(460, 438));
        setContentPane(content);

        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(owner);
    }

    private JComponent buildBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(26, 28, 0, 28));

        RoundedPanel appIcon = new RoundedPanel(new GridBagLayout(), 16, BG_ACCENT);
        appIcon.add(new JLabel(FilmoaIcons.appIcon()));
        fix(appIcon, 64, 64);

        TextBlock intro = new TextBlock("내가 본 영화를 한곳에 모으는\n나만의 필모그래피", FilmoaFonts.body(), TEXT_PRIMARY,
                1.6f, StyleConstants.ALIGN_CENTER);

        center(body, appIcon);
        body.add(Box.createVerticalStrut(14));
        center(body, label("Filmoa", FilmoaFonts.appName(), TEXT_PRIMARY));
        body.add(Box.createVerticalStrut(6));
        center(body, label("버전 " + App.VERSION + " · 2026", FilmoaFonts.caption(), TEXT_SECONDARY));
        body.add(Box.createVerticalStrut(14));
        center(body, intro);
        body.add(Box.createVerticalStrut(10));
        center(body, label("만든 사람 유담 · 서진", FilmoaFonts.caption(), TEXT_SECONDARY));
        body.add(Box.createVerticalStrut(20));
        center(body, buildAttribution());
        body.add(Box.createVerticalGlue());
        return body;
    }

    /** 회색 상자: TMDB 로고 + 출처 문구. */
    private JComponent buildAttribution() {
        RoundedPanel box = new RoundedPanel(new BorderLayout(12, 0), 10, BG_SUBTLE);
        box.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel logo = new JPanel(new GridBagLayout());
        logo.setOpaque(false);
        logo.add(new JLabel(FilmoaIcons.tmdbLogo(56)));
        fix(logo, 56, 40);

        TextBlock text = new TextBlock("영화 정보와 포스터: TMDB 제공\n"
                + "This product uses the TMDB API but is not endorsed or certified by TMDB.",
                FilmoaFonts.captionSmall(), TEXT_SECONDARY, 1.55f, StyleConstants.ALIGN_LEFT);
        text.preferredSizeForWidth(404 - 28 - 56 - 12);

        box.add(logo, BorderLayout.WEST);
        box.add(text, BorderLayout.CENTER);
        box.setMaximumSize(new Dimension(404, box.getPreferredSize().height));
        return box;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 14));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        footer.setPreferredSize(new Dimension(0, 60));
        FilmoaButton ok = new FilmoaButton("확인", FilmoaButton.Kind.PRIMARY);
        ok.addActionListener(e -> dispose());
        footer.add(ok);
        getRootPane().setDefaultButton(ok);
        return footer;
    }

    private static void center(JPanel parent, JComponent child) {
        child.setAlignmentX(CENTER_ALIGNMENT);
        parent.add(child);
    }

    private static void fix(JComponent component, int width, int height) {
        Dimension size = new Dimension(width, height);
        component.setPreferredSize(size);
        component.setMinimumSize(size);
        component.setMaximumSize(size);
    }

    private static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }
}
