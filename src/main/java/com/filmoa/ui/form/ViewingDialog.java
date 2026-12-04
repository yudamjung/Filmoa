package com.filmoa.ui.form;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.Viewing;
import com.filmoa.model.ViewingDraft;
import com.filmoa.ui.component.Popups;
import com.filmoa.ui.theme.FilmoaColors;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;

/** S03-1 관람 추가·수정(모달 520×640, 크기 고정). */
public class ViewingDialog extends JDialog {
    private final MovieRepository repo;
    private final Movie movie;
    private final Viewing editing;
    private final ViewingFieldsPanel viewingFieldsPanel;
    private final JPanel errorBanner = new JPanel(new BorderLayout());

    private boolean saved = false;
    private Long savedViewingId;

    public ViewingDialog(Window owner, MovieRepository repo, Movie movie, Viewing editing) {
        super(owner, (editing == null) ? "관람 기록 추가" : "관람 기록 수정", ModalityType.APPLICATION_MODAL);
        this.repo = repo;
        this.movie = movie;
        this.editing = editing;

        this.viewingFieldsPanel = new ViewingFieldsPanel(
                movie.title() + (editing == null ? " · 새 관람" : " · 관람 수정"));

        if (editing != null) {
            viewingFieldsPanel.setInitialValues(
                    editing.watchedOn(),
                    editing.platform(),
                    editing.rating(),
                    editing.oneLiner(),
                    editing.review()
            );
        }

        errorBanner.setOpaque(false);
        errorBanner.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        errorBanner.setVisible(false);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        body.add(errorBanner, BorderLayout.NORTH);
        body.add(viewingFieldsPanel, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(FilmoaColors.BG_WINDOW);
        content.add(body, BorderLayout.CENTER);
        content.add(FormUi.footer("관람일 · 관람 플랫폼", this::dispose, this::onSave), BorderLayout.SOUTH);
        content.setPreferredSize(new Dimension(520, 608));
        setContentPane(content);
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onSave() {
        ViewingDraft draft = viewingFieldsPanel.toDraft();
        RecordValidator.Result result = RecordValidator.checkViewingOnly(draft);
        viewingFieldsPanel.showErrors(result.errors());
        FormSupport.showSummary(errorBanner, result.errors().size());
        if (!result.isValid()) {
            return;
        }

        try {
            if (editing == null) {
                savedViewingId = repo.addViewing(movie.id(), draft);
            } else {
                repo.updateViewing(editing.id(), draft);
                savedViewingId = editing.id();
            }
            saved = true;
            dispose();
        } catch (DataAccessException ex) {
            System.err.println("[Filmoa] 저장 실패: " + ex.getMessage() + " / " + ex.getCause());
            Popups.saveFailed(this); // P7
        }
    }

    public boolean isSaved() {
        return saved;
    }

    /** 추가하거나 고친 관람 ID. 저장하지 않았으면 null. */
    public Long savedViewingId() {
        return savedViewingId;
    }
}
