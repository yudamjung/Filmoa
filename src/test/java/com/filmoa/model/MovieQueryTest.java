package com.filmoa.model;

import com.filmoa.data.SampleMovieRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MovieQueryTest {

    private final List<Movie> movies = new SampleMovieRepository().findAll();

    private static List<String> titles(List<Movie> movies) {
        return movies.stream().map(Movie::title).toList();
    }

    @Test
    void recentSortGroupsByYearNewestFirst() {
        List<Movie> sorted = MovieQuery.apply(movies, MovieFilter.NONE, SortOrder.RECENT);
        Map<Integer, List<Movie>> groups = MovieQuery.groupByYear(sorted);
        assertEquals(List.of(2026, 2025), List.copyOf(groups.keySet()));
        assertEquals("인셉션", groups.get(2026).getFirst().title());
        assertEquals(6, groups.get(2025).size());
    }

    @Test
    void netflixByRatingPutsUnratedLast() {
        MovieFilter netflix = MovieFilter.NONE.withPlatform(Platform.NETFLIX);
        List<Movie> result = MovieQuery.apply(movies, netflix, SortOrder.RATING);
        assertEquals(List.of("헤어질 결심", "애프터썬", "패스트 라이브즈", "인셉션", "퍼펙트 데이즈"), titles(result));
    }

    @Test
    void searchWithDetailFilters() {
        MovieFilter filter = MovieFilter.NONE.withQuery("결심").withGenre("로맨스").withMinRating(3.5);
        assertEquals(List.of("헤어질 결심"), titles(MovieQuery.apply(movies, filter, SortOrder.RECENT)));
        assertEquals(2, filter.detailCount());
    }

    @Test
    void noResultForUnknownTitleOnWatcha() {
        MovieFilter filter = MovieFilter.NONE.withQuery("아바타").withPlatform(Platform.WATCHA);
        assertEquals(List.of(), MovieQuery.apply(movies, filter, SortOrder.RECENT));
    }

    @Test
    void platformCountsMatchDesign() {
        Map<Platform, Long> counts = MovieQuery.countByPlatform(movies);
        assertEquals(5L, counts.get(Platform.NETFLIX));
        assertEquals(4L, counts.get(Platform.THEATER));
        assertEquals(2L, counts.get(Platform.TVING));
        assertEquals(0L, counts.get(Platform.WAVVE));
    }

    @Test
    void genreCountsOrderedByCount() {
        Map<String, Long> genres = MovieQuery.countByGenre(movies);
        assertEquals(List.of("드라마", "미스터리", "액션", "SF", "로맨스", "역사", "모험", "공포", "가족", "스릴러"),
                List.copyOf(genres.keySet()));
        assertEquals(7L, genres.get("드라마"));
    }
}
