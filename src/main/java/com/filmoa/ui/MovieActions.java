package com.filmoa.ui;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.ui.component.Popups;

import java.awt.Component;

/** 여러 화면(S01 하단 바, S03 상세)에서 같이 쓰는 작품 동작. */
public final class MovieActions {

    private MovieActions() {
    }

    /**
     * P4 작품 삭제 확인 → 삭제. 실패하면 P8. 실제로 지웠으면 true.
     * TODO(MySQL): DELETE는 트랜잭션으로 작품·관람 기록을 함께 지운다(JdbcMovieRepository.delete).
     */
    public static boolean deleteMovie(Component parent, MovieRepository repository, Movie movie) {
        boolean confirmed = Popups.confirmDanger(parent,
                "‘" + movie.title() + "’" + objectParticle(movie.title()) + " 삭제할까요?",
                "관람 기록 " + movie.watchCount() + "개와 별점·감상이 모두 삭제되고, 되돌릴 수 없어요.",
                "삭제");
        if (!confirmed) {
            return false;
        }
        try {
            repository.delete(movie.id());
            return true;
        } catch (DataAccessException e) {
            Popups.deleteFailed(parent);
            return false;
        }
    }

    /** 받침 유무에 따라 '을/를'. 한글이 아니면 '을(를)'. */
    static String objectParticle(String word) {
        if (word.isEmpty()) {
            return "을(를)";
        }
        char last = word.charAt(word.length() - 1);
        if (last < 0xAC00 || last > 0xD7A3) {
            return Character.isDigit(last) ? digitParticle(last) : "을(를)";
        }
        return (last - 0xAC00) % 28 == 0 ? "를" : "을";
    }

    private static String digitParticle(char digit) {
        // 0 영, 1 일, 3 삼, 6 육, 7 칠, 8 팔 → 받침 있음
        return "013678".indexOf(digit) >= 0 ? "을" : "를";
    }
}
