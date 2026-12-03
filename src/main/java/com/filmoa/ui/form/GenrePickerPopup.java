package com.filmoa.ui.form;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

public class GenrePickerPopup extends JPopupMenu {
    // 기획서 규칙: TMDB 공식 영화 장르 19개
    public static final List<String> DEFAULT_GENRES = List.of(
            "액션", "모험", "애니메이션", "코미디", "범죄",
            "다큐멘터리", "드라마", "가족", "판타지", "역사",
            "공포", "음악", "미스터리", "로맨스", "SF",
            "TV 영화", "스릴러", "전쟁", "서부"
    );

    private final Map<String, JCheckBox> checkBoxes = new LinkedHashMap<>();

    public GenrePickerPopup(List<String> availableGenres, Runnable onSelectionChanged) {
        List<String> genres = (availableGenres == null || availableGenres.isEmpty())
                ? DEFAULT_GENRES : availableGenres;

        JPanel grid = new JPanel(new GridLayout(0, 3, 8, 4));
        grid.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        grid.setOpaque(false);

        for (String genre : genres) {
            JCheckBox cb = new JCheckBox(genre);
            cb.setOpaque(false);
            cb.addActionListener(e -> {
                if (onSelectionChanged != null) onSelectionChanged.run();
            });
            checkBoxes.put(genre, cb);
            grid.add(cb);
        }
        add(grid);
    }

    public List<String> getSelectedGenres() {
        List<String> selected = new ArrayList<>();
        for (Map.Entry<String, JCheckBox> entry : checkBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                selected.add(entry.getKey());
            }
        }
        return selected;
    }

    public void setSelectedGenres(List<String> selected) {
        for (JCheckBox cb : checkBoxes.values()) {
            cb.setSelected(false);
        }
        if (selected != null) {
            for (String g : selected) {
                JCheckBox cb = checkBoxes.get(g);
                if (cb != null) cb.setSelected(true);
            }
        }
    }
}