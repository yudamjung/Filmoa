package com.filmoa.ui;

import com.filmoa.data.DataAccessException;
import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.ui.component.Popups;

import java.awt.Component;

public final class MovieActions {

    private MovieActions() {
    }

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
        return "013678".indexOf(digit) >= 0 ? "을" : "를";
    }
}
