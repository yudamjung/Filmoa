package com.filmoa.model;

import java.time.LocalDate;
import java.util.Comparator;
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
 * @param rating        대표 별점(0.5 단위): 별점을 남긴 관람 중 가장 최근 것. 한 번도 안 남겼으면 null
 * @param platforms     이 작품을 본 플랫폼 전부(관람 기록 기준)
 * @param watchCount    관람 횟수
 * @param posterPath    TMDB poster_path(예: "/abc.jpg"). 포스터가 없으면 null
 * @param watches       관람마다의 날짜·별점(최근 순). 연도 구역·연도 필터는 이 기록으로 그해 날짜·별점을 낸다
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
        String posterPath,
        List<Watch> watches) {

    public Movie {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(lastWatchedOn, "lastWatchedOn");
        genres = List.copyOf(genres);
        platforms = Set.copyOf(platforms);
        watches = watches == null || watches.isEmpty()
                ? List.of(new Watch(lastWatchedOn, rating))
                : watches.stream().sorted(Comparator.comparing(Watch::date).reversed()).toList();
    }

    /** 관람 한 번의 날짜와 별점(별점이 없으면 null). */
    public record Watch(LocalDate date, Double rating) {
        public Watch {
            Objects.requireNonNull(date, "date");
        }
    }

    /** 대표 별점 규칙: 별점을 남긴 관람 중 가장 최근 것. 마지막에 별점 없이 기록해도 이전 별점이 남는다. */
    public static Double representativeRating(List<Watch> watches) {
        return watches.stream()
                .filter(w -> w.rating() != null)
                .max(Comparator.comparing(Watch::date))
                .map(Watch::rating)
                .orElse(null);
    }

    /** 관람일을 따로 모르면 최근 관람일 하나만 가진다(미리보기 등). */
    public Movie(long id, Long tmdbId, String title, Integer releaseYear, List<String> genres, LocalDate lastWatchedOn,
                 Double rating, Set<Platform> platforms, int watchCount, String posterPath) {
        this(id, tmdbId, title, releaseYear, genres, lastWatchedOn, rating, platforms, watchCount, posterPath, null);
    }

    /** 관람 기록이 있는 연도(최근 연도 먼저). 2026년과 2024년에 봤으면 [2026, 2024]. */
    public List<Integer> watchedYears() {
        return watches.stream().map(w -> w.date().getYear()).distinct().toList();
    }

    public boolean watchedIn(int year) {
        return watches.stream().anyMatch(w -> w.date().getYear() == year);
    }

    /** 그 연도의 가장 최근 관람일. 그해에 본 적이 없으면 null. */
    public LocalDate lastWatchedIn(int year) {
        return watches.stream().map(Watch::date).filter(date -> date.getYear() == year).findFirst().orElse(null);
    }

    /** 그 연도의 별점: 그해 관람 중 별점을 남긴 가장 최근 것(대표 별점 규칙을 그해로 좁힌 것). 없으면 null. */
    public Double ratingIn(int year) {
        return representativeRating(watches.stream().filter(w -> w.date().getYear() == year).toList());
    }

    /** 연도를 골랐으면 그해 별점, 아니면 대표 별점. */
    public Double ratingFor(Integer year) {
        return year == null ? rating : ratingIn(year);
    }

    /** 연도를 골랐으면 그해 마지막 관람일, 아니면 최근 관람일. */
    public LocalDate lastWatchedFor(Integer year) {
        return year == null ? lastWatchedOn : lastWatchedIn(year);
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
