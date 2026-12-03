package com.filmoa.ui.form;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.ViewingDraft;

public class AddRecordDialog extends JDialog {
    private static final Color ACCENT_COLOR = new Color(0xC4, 0x46, 0x1A); // 필름 앰버
    private static final Color DANGER_COLOR = new Color(0xC4, 0x1E, 0x1C);

    private final MovieRepository repo;
    private final MovieInfoPanel movieInfoPanel;
    private final ViewingFieldsPanel viewingFieldsPanel;
    private final JLabel summaryErrorLabel = new JLabel(" ");

    private boolean saved = false;
    private long savedMovieId = -1L;

    public AddRecordDialog(Frame owner, MovieRepository repo) {
        super(owner, "영화 기록 추가", true);
        this.repo = repo;

        List<String> genres = (repo != null) ? safeAllGenres() : GenrePickerPopup.DEFAULT_GENRES;
        this.movieInfoPanel = new MovieInfoPanel(genres);
        this.viewingFieldsPanel = new ViewingFieldsPanel("첫 관람 기록");

        initLayout();
        pack();
        setMinimumSize(new java.awt.Dimension(520, 620));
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

        // 상단: 추후 유담 팀원의 TmdbSearchPanel이 연결될 안내 영역
        JPanel tmdbPlaceholder = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tmdbPlaceholder.setBackground(new Color(0xF5, 0xF5, 0xF7));
        tmdbPlaceholder.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel tmdbHint = new JLabel("TMDB 검색 영역 (직접 입력으로 기록을 추가할 수 있습니다)");
        tmdbHint.setForeground(new Color(0x6E, 0x6E, 0x73));
        tmdbPlaceholder.add(tmdbHint);
        add(tmdbPlaceholder, BorderLayout.NORTH);

        // 중앙: 영화 정보 + 첫 관람 입력 패널
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        formContainer.add(movieInfoPanel);
        formContainer.add(Box.createVerticalStrut(10));
        formContainer.add(viewingFieldsPanel);

        JScrollPane scrollPane = new JScrollPane(formContainer);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        // 하단: 오류 요약 라벨 + 취소/저장 버튼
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
        ViewingDraft viewingDraft = viewingFieldsPanel.toDraft();
        RecordValidator.Result result = RecordValidator.checkNewRecord(
                movieInfoPanel.getTitleText(),
                movieInfoPanel.getYearText(),
                viewingDraft
        );

        movieInfoPanel.showErrors(result.errors());
        viewingFieldsPanel.showErrors(result.errors());

        if (!result.isValid()) {
            summaryErrorLabel.setText(result.errors().size() + "개 항목을 확인해 주세요");
            return;
        }
        summaryErrorLabel.setText(" ");

        MovieDraft movieDraft = movieInfoPanel.toDraft();

        // DB 연결 전 단독 UI 테스트용 처리
        if (repo == null) {
            JOptionPane.showMessageDialog(this,
                    "검증 통과! 저장될 데이터:\n" + movieDraft + "\n" + viewingDraft,
                    "UI 테스트 성공", JOptionPane.INFORMATION_MESSAGE);
            saved = true;
            dispose();
            return;
        }

        try {
            savedMovieId = repo.saveNew(movieDraft, viewingDraft);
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

    public long savedMovieId() {
        return savedMovieId;
    }
    
 // 추후 유담 팀원의 TmdbSearchPanel에서 영화를 선택했을 때 호출할 메서드
    public void applyTmdbResult(String title, Integer releaseYear, List<String> genres, String posterPath, Long tmdbId) {
        movieInfoPanel.setInitialValues(title, releaseYear, genres, posterPath, tmdbId);
    }

    // F02 화면 단독 실행 테스트용 main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AddRecordDialog dialog = new AddRecordDialog(null, null);
            dialog.setVisible(true);
        });
    }
}