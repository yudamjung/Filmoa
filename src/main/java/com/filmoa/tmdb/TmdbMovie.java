package com.filmoa.tmdb;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * TMDB 영화 검색 결과 한 건.
 *
 * @param tmdbId      TMDB 영화 ID
 * @param title       표시 제목(요청 언어 기준)
 * @param releaseYear 개봉 연도. 모르면 null
 * @param posterPath  poster_path(예: "/abc.jpg"). 포스터가 없으면 null
 * @param genreIds    TMDB 장르 ID 목록
 */
public record TmdbMovie(long tmdbId, String title, Integer releaseYear, String posterPath,
                        List<Integer> genreIds) {

    public TmdbMovie {
        genreIds = List.copyOf(genreIds);
    }

    /** 장르 ID를 이름으로 바꾼다. 목록에 없는 ID는 뺀다. */
    public List<String> genreNames(Map<Integer, String> names) {
        return genreIds.stream().map(names::get).filter(Objects::nonNull).toList();
    }

    public boolean hasPoster() {
        return posterPath != null && !posterPath.isBlank();
    }
}
