package com.filmoa.model;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * 검색·필터·정렬 규칙. 지금은 메모리에서 처리하지만, 같은 규칙을 SQL WHERE/ORDER BY로 옮길 수 있게 한곳에 모았다.
 * TODO(MySQL): 기록이 많아지면 이 조건을 MovieRepository 쿼리(WHERE title LIKE ? ... ORDER BY ...)로 내려 보낸다.
 */
public final class MovieQuery {

    private static final Collator KOREAN = Collator.getInstance(Locale.KOREAN);

    private MovieQuery() {
    }

    public static List<Movie> apply(List<Movie> movies, MovieFilter filter, SortOrder sort) {
        return movies.stream().filter(matches(filter)).sorted(comparator(sort)).toList();
    }

    public static Predicate<Movie> matches(MovieFilter filter) {
        return movie -> (filter.query() == null
                        || movie.title().toLowerCase(Locale.ROOT).contains(filter.query().toLowerCase(Locale.ROOT)))
                && (filter.platform() == null || movie.platforms().contains(filter.platform()))
                && (filter.genre() == null || movie.genres().contains(filter.genre()))
                && (filter.minRating() == null || (movie.hasRating() && movie.rating() >= filter.minRating()))
                && (filter.year() == null || movie.lastWatchedOn().getYear() == filter.year());
    }

    public static Comparator<Movie> comparator(SortOrder sort) {
        Comparator<Movie> recent = Comparator.comparing(Movie::lastWatchedOn).reversed();
        return switch (sort) {
            case RECENT -> recent;
            // 별점 없는 영화는 맨 뒤, 같은 별점이면 최근 본 순
            case RATING -> Comparator.comparing(Movie::rating, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(recent);
            case MOST_WATCHED -> Comparator.comparingInt(Movie::watchCount).reversed().thenComparing(recent);
            case TITLE -> Comparator.comparing(Movie::title, KOREAN);
        };
    }

    /** 연도별 묶음(최신 연도 먼저). 입력 순서를 그대로 유지한다. */
    public static Map<Integer, List<Movie>> groupByYear(List<Movie> sorted) {
        Map<Integer, List<Movie>> groups = new TreeMap<>(Comparator.reverseOrder());
        for (Movie movie : sorted) {
            groups.computeIfAbsent(movie.lastWatchedOn().getYear(), y -> new java.util.ArrayList<>()).add(movie);
        }
        return groups;
    }

    /** 플랫폼별 작품 수(칩 옆 숫자). 한 작품을 여러 플랫폼에서 봤으면 각각 센다. */
    public static Map<Platform, Long> countByPlatform(List<Movie> movies) {
        Map<Platform, Long> counts = new java.util.EnumMap<>(Platform.class);
        for (Platform platform : Platform.values()) {
            counts.put(platform, movies.stream().filter(m -> m.platforms().contains(platform)).count());
        }
        return counts;
    }

    /** 내 기록에 있는 장르와 작품 수. 많은 순, 같으면 처음 나온 순. */
    public static Map<String, Long> countByGenre(List<Movie> movies) {
        Map<String, Long> counts = new java.util.LinkedHashMap<>();
        movies.forEach(m -> m.genres().forEach(g -> counts.merge(g, 1L, Long::sum)));
        Map<String, Long> sorted = new java.util.LinkedHashMap<>();
        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }
}
