package com.filmoa.ui.form;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.Viewing;
import com.filmoa.model.ViewingDraft;

public class ViewingDialog extends JDialog {
    private static final Color ACCENT_COLOR = new Color(0xC4, 0x46, 0x1A);
    private static final Color DANGER_COLOR = new Color(0xC4, 0x1E, 0x1C);

    private final MovieRepository repo;
    private final Movie movie;
    private final Viewing editing;
    private final ViewingFieldsPanel viewingFieldsPanel;
    private final JLabel summaryErrorLabel = new JLabel(" ");

    private boolean saved = false;

    public ViewingDialog(Frame owner, MovieRepository repo, Movie movie, Viewing editing) {
        super(owner, (editing == null) ? "관람 기록 추가" : "관람 기록 수정", true);
        this.repo = repo;
        this.movie = movie;
        this.editing = editing;

        String titleHeader = (movie != null) ? movie.title() : "관람 정보";
        this.viewingFieldsPanel = new ViewingFieldsPanel(titleHeader);

        if (editing != null) {
            viewingFieldsPanel.setInitialValues(
                    editing.watchedOn(),
                    editing.platform(),
                    editing.rating(),
                    editing.oneLiner(),
                    editing.review()
            );
        }

        initLayout();
        pack();
        setMinimumSize(new java.awt.Dimension(460, 420));
        setLocationRelativeTo(owner);
    }

    private void initLayout() {
        setLayout(new BorderLayout(0, 8));

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        content.add(viewingFieldsPanel, BorderLayout.CENTER);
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
        ViewingDraft draft = viewingFieldsPanel.toDraft();
        RecordValidator.Result result = RecordValidator.checkViewingOnly(draft);

        viewingFieldsPanel.showErrors(result.errors());

        if (!result.isValid()) {
            summaryErrorLabel.setText(result.errors().size() + "개 항목을 확인해 주세요");
            return;
        }
        summaryErrorLabel.setText(" ");

        try {
            if (editing == null) {
                repo.addViewing(movie.id(), draft);
            } else {
                repo.updateViewing(editing.id(), draft);
            }
            saved = true;
            dispose();
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this,
                    "저장에 실패했습니다: " + ex.getMessage(),
                    "저장 실패", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}