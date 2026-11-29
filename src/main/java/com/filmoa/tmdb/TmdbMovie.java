package com.filmoa.tmdb;

/**
 * TMDB 영화 검색 결과 한 건.
 *
 * @param tmdbId      TMDB 영화 ID
 * @param title       표시 제목(요청 언어 기준)
 * @param releaseYear 개봉 연도. 모르면 null
 * @param posterPath  poster_path(예: "/abc.jpg"). 포스터가 없으면 null
 */
public record TmdbMovie(long tmdbId, String title, Integer releaseYear, String posterPath) {

    public boolean hasPoster() {
        return posterPath != null && !posterPath.isBlank();
    }
}
