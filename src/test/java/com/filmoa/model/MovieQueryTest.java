package com.filmoa.model;

import com.filmoa.data.SampleMovieRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovieQueryTest {

    private final List<Movie> movies = new SampleMovieRepository().findAll();

    private static List<String> titles(List<Movie> movies) {
        return movies.stream().map(Movie::title).toList();
    }

    @Test
    void recentSortGroupsByYearNewestFirst() {
        List<Movie> sorted = MovieQuery.apply(movies, MovieFilter.NONE, SortOrder.RECENT);
        Map<Integer, List<Movie>> groups = MovieQuery.groupByYear(sorted);
        assertEquals(List.of(2026, 2025, 2023), List.copyOf(groups.keySet()));
        assertEquals("인셉션", groups.get(2026).getFirst().title());
        // 인셉션은 2026년(넷플릭스)·2025년(극장)에 봐서 두 구역 모두에 있다
        assertEquals(7, groups.get(2025).size());
        assertTrue(titles(groups.get(2025)).contains("인셉션"));
        assertEquals(List.of("서울의 봄", "헤어질 결심"), titles(groups.get(2023)));
    }

    /** 2024.03.01 4.5점 → 2026.12.04 5.0점으로 다시 본 영화. */
    private static Movie rewatched(String title, Double rating2024, Double rating2026) {
        List<Movie.Watch> watches = List.of(new Movie.Watch(LocalDate.of(2024, 3, 1), rating2024),
                new Movie.Watch(LocalDate.of(2026, 12, 4), rating2026));
        return new Movie(title.hashCode(), null, title, 2024, List.of("공포"), LocalDate.of(2026, 12, 4),
                Movie.representativeRating(watches), Set.of(Platform.NETFLIX), 2, null, watches);
    }

    @Test
    void movieWatchedInTwoYearsShowsUpInBothYears() {
        Movie movie = rewatched("파묘", 4.5, 5.0);

        Map<Integer, List<Movie>> groups = MovieQuery.groupByYear(List.of(movie));
        assertEquals(List.of(2026, 2024), List.copyOf(groups.keySet()));
        assertEquals(LocalDate.of(2024, 3, 1), movie.lastWatchedIn(2024));

        // 상세 필터 '관람 연도 2024'로도 찾히고, 그때는 2024년 구역만 만든다
        MovieFilter year2024 = MovieFilter.NONE.withYear(2024);
        assertEquals(List.of("파묘"), titles(MovieQuery.apply(List.of(movie), year2024, SortOrder.RECENT)));
        assertEquals(List.of(2024), List.copyOf(MovieQuery.groupByYear(List.of(movie), 2024).keySet()));
        assertEquals(List.of(2026, 2024), MovieQuery.watchedYears(List.of(movie)));
    }

    @Test
    void yearCardsShowThatYearsRating() {
        Movie movie = rewatched("파묘", 4.5, 5.0);
        assertEquals(5.0, movie.rating());       // 대표 별점(연도 없는 화면)
        assertEquals(4.5, movie.ratingIn(2024)); // 2024년 카드
        assertEquals(5.0, movie.ratingIn(2026)); // 2026년 카드
    }

    @Test
    void representativeRatingSkipsLatestViewingWithoutRating() {
        Movie movie = rewatched("파묘", 4.5, null);
        assertEquals(4.5, movie.rating()); // 마지막에 별점 없이 기록해도 이전 별점이 대표 별점
        assertNull(movie.ratingIn(2026));  // 2026년 카드는 그해 별점이 없으니 '별점 없음'
    }

    @Test
    void ratingSortAndMinRatingUseSelectedYear() {
        Movie a = rewatched("가", 3.0, 5.0); // 지금은 5.0, 2024년엔 3.0
        Movie b = rewatched("나", 4.5, 4.0); // 지금은 4.0, 2024년엔 4.5
        List<Movie> both = List.of(a, b);

        assertEquals(List.of("가", "나"), titles(MovieQuery.apply(both, MovieFilter.NONE, SortOrder.RATING)));
        MovieFilter year2024 = MovieFilter.NONE.withYear(2024);
        assertEquals(List.of("나", "가"), titles(MovieQuery.apply(both, year2024, SortOrder.RATING)));
        assertEquals(List.of("나"), titles(MovieQuery.apply(both, year2024.withMinRating(4.0), SortOrder.RATING)));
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
