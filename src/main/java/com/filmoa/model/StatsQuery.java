package com.filmoa.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * S04 연도별 통계 계산. 모두 관람일 기준이다.
 * TODO(MySQL): 기록이 많아지면 같은 집계를 SQL(GROUP BY watched_on / platform)로 옮긴다.
 */
public final class StatsQuery {

    /** 올해의 베스트 한 줄. rating은 그해 마지막 관람의 별점. */
    public record Best(Movie movie, double rating) {
    }

    /** 잔디 한 칸(하루). */
    public record Day(LocalDate date, List<Movie> movies) {
        public int count() {
            return movies.size();
        }
    }

    /**
     * 한 해의 통계.
     *
     * @param movieCount    그해 본 영화(작품) 수
     * @param viewingCount  그해 관람 횟수(재관람 포함)
     * @param averageRating 별점 있는 관람의 평균. 없으면 empty
     * @param days          날짜별 관람(관람 있는 날만)
     * @param best          베스트 3
     * @param genres        장르별 영화 수(많은 순, 최대 5개)
     * @param platforms     플랫폼별 관람 횟수(많은 순, 0은 뺌)
     */
    public record YearStats(int year, int movieCount, int viewingCount, OptionalDouble averageRating,
                            Map<LocalDate, Day> days, List<Best> best,
                            Map<String, Long> genres, Map<Platform, Long> platforms) {
    }

    private StatsQuery() {
    }

    /** 기록이 있는 연도(최신 먼저). */
    public static List<Integer> years(List<Viewing> viewings) {
        return viewings.stream().map(v -> v.watchedOn().getYear()).distinct()
                .sorted(Comparator.reverseOrder()).toList();
    }

    public static YearStats forYear(int year, List<Movie> movies, List<Viewing> viewings) {
        Map<Long, Movie> byId = movies.stream().collect(Collectors.toMap(Movie::id, Function.identity()));
        List<Viewing> inYear = viewings.stream()
                .filter(v -> v.watchedOn().getYear() == year && byId.containsKey(v.movieId()))
                .sorted(Comparator.comparing(Viewing::watchedOn))
                .toList();

        // 작품별 그해 마지막 관람
        Map<Long, Viewing> lastOfMovie = new LinkedHashMap<>();
        inYear.forEach(v -> lastOfMovie.put(v.movieId(), v));

        OptionalDouble average = inYear.stream().filter(Viewing::hasRating).mapToDouble(Viewing::rating).average();

        Map<LocalDate, Day> days = new TreeMap<>();
        for (Viewing v : inYear) {
            days.computeIfAbsent(v.watchedOn(), d -> new Day(d, new ArrayList<>())).movies().add(byId.get(v.movieId()));
        }

        // 작품별 그해 별점: 그해 관람 중 별점을 남긴 가장 최근 것(목록의 연도 카드와 같은 규칙)
        Map<Long, Viewing> lastRatedOfMovie = new LinkedHashMap<>();
        inYear.stream().filter(Viewing::hasRating).forEach(v -> lastRatedOfMovie.put(v.movieId(), v));

        List<Best> best = lastRatedOfMovie.values().stream()
                .sorted(Comparator.comparing(Viewing::rating).reversed()
                        .thenComparing(Comparator.comparing(Viewing::watchedOn).reversed()))
                .limit(3)
                .map(v -> new Best(byId.get(v.movieId()), v.rating()))
                .toList();

        Map<String, Long> genreCounts = MovieQuery.countByGenre(
                lastOfMovie.keySet().stream().map(byId::get).toList());
        Map<String, Long> topGenres = new LinkedHashMap<>();
        genreCounts.entrySet().stream().limit(5).forEach(e -> topGenres.put(e.getKey(), e.getValue()));

        Map<Platform, Long> platformCounts = new EnumMap<>(Platform.class);
        inYear.forEach(v -> platformCounts.merge(v.platform(), 1L, Long::sum));
        Map<Platform, Long> platforms = new LinkedHashMap<>();
        platformCounts.entrySet().stream()
                .sorted(Map.Entry.<Platform, Long>comparingByValue().reversed())
                .forEach(e -> platforms.put(e.getKey(), e.getValue()));

        return new YearStats(year, lastOfMovie.size(), inYear.size(), average, days, best, topGenres, platforms);
    }
}
