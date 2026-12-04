package com.filmoa.ui.form;

import com.filmoa.ui.component.FilmoaButton;
import com.filmoa.ui.theme.FilmoaFonts;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.filmoa.ui.theme.FilmoaColors.*;

/** Figma 'S02 장르 편집 팝업'(JPopupMenu + JCheckBox 3열). [적용]을 눌러야 선택이 반영된다. */
public class GenrePickerPopup extends JPopupMenu {
    // 기획서 규칙: TMDB 공식 영화 장르 19개
    public static final List<String> DEFAULT_GENRES = List.of(
            "액션", "모험", "애니메이션", "코미디", "범죄",
            "다큐멘터리", "드라마", "가족", "판타지", "역사",
            "공포", "음악", "미스터리", "로맨스", "SF",
            "TV 영화", "스릴러", "전쟁", "서부"
    );

    private static final int POPUP_WIDTH = 400;

    private final Map<String, JCheckBox> checkBoxes = new LinkedHashMap<>();
    private final JLabel countLabel = FormUi.text("", FilmoaFonts.caption(), TEXT_SECONDARY);
    private List<String> applied = List.of();

    public GenrePickerPopup(List<String> availableGenres, Runnable onSelectionChanged) {
        List<String> genres = (availableGenres == null || availableGenres.isEmpty())
                ? DEFAULT_GENRES : availableGenres;

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.X_AXIS));
        head.setBorder(BorderFactory.createEmptyBorder(14, 16, 6, 16));
        head.add(FormUi.text("장르 선택", FilmoaFonts.popupTitle(), TEXT_PRIMARY));
        head.add(Box.createHorizontalStrut(8));
        head.add(FormUi.text("여러 개 고를 수 있어요", FilmoaFonts.caption(), TEXT_SECONDARY));
        head.add(Box.createHorizontalGlue());

        JPanel grid = new JPanel(new GridLayout(0, 3, 12, 2));
        grid.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));
        grid.setOpaque(false);
        for (String genre : genres) {
            JCheckBox box = new JCheckBox(genre);
            box.setOpaque(false);
            box.setFont(FilmoaFonts.body());
            box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            box.setPreferredSize(new Dimension(110, 28));
            box.addItemListener(e -> {
                box.setFont(box.isSelected() ? FilmoaFonts.bodyStrong() : FilmoaFonts.body());
                updateCount();
            });
            checkBoxes.put(genre, box);
            grid.add(box);
        }

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setBackground(BG_FOOTER);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        FilmoaButton clear = new FilmoaButton("모두 해제", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.SMALL);
        clear.addActionListener(e -> checkBoxes.values().forEach(box -> box.setSelected(false)));
        FilmoaButton cancel = new FilmoaButton("취소", FilmoaButton.Kind.SECONDARY, FilmoaButton.Size.SMALL);
        cancel.addActionListener(e -> setVisible(false));
        FilmoaButton apply = new FilmoaButton("적용", FilmoaButton.Kind.PRIMARY, FilmoaButton.Size.SMALL);
        apply.addActionListener(e -> {
            applied = checked();
            setVisible(false);
            if (onSelectionChanged != null) {
                onSelectionChanged.run();
            }
        });
        footer.add(countLabel);
        footer.add(Box.createHorizontalStrut(8));
        footer.add(clear);
        footer.add(Box.createHorizontalGlue());
        footer.add(cancel);
        footer.add(Box.createHorizontalStrut(8));
        footer.add(apply);

        JPanel body = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(POPUP_WIDTH, super.getPreferredSize().height);
            }
        };
        body.setBackground(BG_WINDOW);
        body.add(head, BorderLayout.NORTH);
        body.add(grid, BorderLayout.CENTER);
        body.add(footer, BorderLayout.SOUTH);
        setBackground(BG_WINDOW);
        add(body);
        updateCount();
    }

    /** 열 때마다 적용돼 있는 선택에서 다시 시작한다(취소한 변경은 버린다). */
    @Override
    public void show(java.awt.Component invoker, int x, int y) {
        check(applied);
        super.show(invoker, x, y);
    }

    public List<String> getSelectedGenres() {
        return applied;
    }

    public void setSelectedGenres(List<String> selected) {
        check(selected == null ? List.of() : selected);
        applied = checked();
    }

    private void check(List<String> selected) {
        checkBoxes.forEach((genre, box) -> box.setSelected(selected.contains(genre)));
    }

    private List<String> checked() {
        List<String> result = new ArrayList<>();
        checkBoxes.forEach((genre, box) -> {
            if (box.isSelected()) {
                result.add(genre);
            }
        });
        return List.copyOf(result);
    }

    private void updateCount() {
        countLabel.setText(checked().size() + "개 선택");
    }
}
