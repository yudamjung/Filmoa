package com.filmoa.ui.form;

import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.ui.theme.FilmoaFonts;
import com.filmoa.ui.theme.FilmoaIcons;

import javax.swing.JPanel;
import java.util.List;

import static com.filmoa.ui.theme.FilmoaColors.BG_DANGER_SUBTLE;
import static com.filmoa.ui.theme.FilmoaColors.TEXT_DANGER;

/** S02·S03-1 대화상자가 함께 쓰는 동작. */
final class FormSupport {

    private FormSupport() {
    }

    static List<String> genres(MovieRepository repo) {
        try {
            return repo.allGenres();
        } catch (com.filmoa.data.DataAccessException e) {
            System.err.println("[Filmoa] 장르 목록을 불러오지 못했어요: " + e.getMessage());
            return GenrePickerPopup.DEFAULT_GENRES;
        }
    }

    /** 맨 위 오류 요약 띠. 오류가 없으면 숨긴다. */
    static void showSummary(JPanel slot, int errors) {
        slot.removeAll();
        if (errors > 0) {
            slot.add(FormUi.banner(BG_DANGER_SUBTLE, FilmoaIcons.errorSmall(),
                    errors + "개 항목을 확인해 주세요. 입력한 내용은 그대로 남아 있어요.", FilmoaFonts.label(), TEXT_DANGER));
        }
        slot.setVisible(errors > 0);
        slot.revalidate();
        slot.repaint();
    }

    /** 팝업에 쓰는 '제목'(연도). */
    static String displayName(Movie movie) {
        return "‘" + movie.title() + "’" + (movie.releaseYear() == null ? "" : "(" + movie.releaseYear() + ")");
    }
}
