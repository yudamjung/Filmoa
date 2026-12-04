package com.filmoa.ui.form;

import com.filmoa.data.MovieRepository;
import com.filmoa.model.Movie;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.ViewingDraft;

import java.util.Comparator;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Function;

/**
 * S02 [저장] 흐름. 이미 기록한 작품이면 새 카드를 만들지 않고 그 작품에 관람을 더할지 묻는다(F15, P1·P2).
 * 판정: TMDB로 고른 영화는 tmdb_id, 직접 입력은 제목(공백·대소문자 무시) + 개봉 연도.
 * 개봉 연도를 비웠으면 제목만 본다. 여러 편이 겹치면 가장 먼저 저장한 작품.
 */
final class RecordSaver {

    enum Choice { CANCEL, ADD_TO_EXISTING, SAVE_AS_NEW }

    /** @param sameTmdb TMDB 영화가 같으면 true. 이때는 새 작품으로 저장할 수 없다. */
    record Duplicate(Movie movie, boolean sameTmdb) {
    }

    private RecordSaver() {
    }

    /** 저장한(또는 관람을 더한) 작품 ID. 취소해서 아무것도 저장하지 않았으면 비어 있다. */
    static OptionalLong save(MovieRepository repo, MovieDraft movie, ViewingDraft viewing,
                             Function<Duplicate, Choice> ask) {
        Optional<Duplicate> duplicate = findDuplicate(repo, movie);
        if (duplicate.isPresent()) {
            Duplicate found = duplicate.get();
            Choice choice = ask.apply(found);
            if (choice == Choice.ADD_TO_EXISTING) {
                repo.addViewing(found.movie().id(), viewing);
                return OptionalLong.of(found.movie().id());
            }
            if (choice != Choice.SAVE_AS_NEW || found.sameTmdb()) {
                return OptionalLong.empty();
            }
        }
        return OptionalLong.of(repo.saveNew(movie, viewing));
    }

    private static Optional<Duplicate> findDuplicate(MovieRepository repo, MovieDraft movie) {
        if (movie.tmdbId() != null) {
            return repo.findByTmdbId(movie.tmdbId()).map(m -> new Duplicate(m, true));
        }
        String key = RecordValidator.titleKey(movie.title());
        return repo.findAll().stream()
                .filter(m -> RecordValidator.titleKey(m.title()).equals(key))
                .filter(m -> movie.releaseYear() == null || movie.releaseYear().equals(m.releaseYear()))
                .min(Comparator.comparingLong(Movie::id))
                .map(m -> new Duplicate(m, false));
    }
}
