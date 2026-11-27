package com.filmoa.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 메인 화면 카드 한 장에 해당하는 작품 요약.
 *
 * @param id            작품 ID (DB PK)
 * @param tmdbId        TMDB 영화 ID. 직접 입력한 작품이면 null
 * @param title         제목
 * @param releaseYear   개봉 연도. 모르면 null
 * @param genres        장르 이름(표시 순서대로)
 * @param lastWatchedOn 가장 최근 관람일
 * @param rating        대표 별점(0.5 단위). 별점이 없으면 null
 * @param platforms     이 작품을 본 플랫폼 전부(관람 기록 기준)
 * @param watchCount    관람 횟수
 * @param posterPath    TMDB poster_path(예: "/abc.jpg"). 포스터가 없으면 null
 */
public record Movie(
        long id,
        Long tmdbId,
        String title,
        Integer releaseYear,
        List<String> genres,
        LocalDate lastWatchedOn,
        Double rating,
        Set<Platform> platforms,
        int watchCount,
        String posterPath) {

    public Movie {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(lastWatchedOn, "lastWatchedOn");
        genres = List.copyOf(genres);
        platforms = Set.copyOf(platforms);
    }

    public boolean hasRating() {
        return rating != null;
    }

    public boolean hasPoster() {
        return posterPath != null && !posterPath.isBlank();
    }

    public String genreText() {
        return String.join(" · ", genres);
    }
}
