package com.filmoa.model;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.data.TestMovies;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatsQueryTest {

    private final SampleMovieRepository repository = TestMovies.repository();
    private final List<Movie> movies = repository.findAll();
    private final List<Viewing> viewings = repository.findAllViewings();

    @Test
    void yearsAreNewestFirstAndOnlyWithRecords() {
        assertEquals(List.of(2026, 2025, 2023), StatsQuery.years(viewings));
    }

    @Test
    void kpisFor2026CountRewatches() {
        StatsQuery.YearStats stats = StatsQuery.forYear(2026, movies, viewings);
        assertEquals(6, stats.movieCount());
        assertEquals(7, stats.viewingCount()); // 헤어질 결심을 2026년에 두 번 봄
        // (3.5 + 4.0 + 4.5 + 5.0 + 4.5 + 3.5) / 6, 퍼펙트 데이즈는 별점 없음
        assertEquals(25.0 / 6, stats.averageRating().orElseThrow(), 1e-9);
    }

    @Test
    void heatmapCountsViewingsPerDay() {
        StatsQuery.YearStats stats = StatsQuery.forYear(2026, movies, viewings);
        StatsQuery.Day day = stats.days().get(LocalDate.of(2026, 11, 20));
        assertEquals(1, day.count());
        assertEquals("인셉션", day.movies().getFirst().title());
        assertEquals(7, stats.days().size());
    }

    @Test
    void bestThreeUsesLatestRatingInYear() {
        List<String> best = StatsQuery.forYear(2026, movies, viewings).best().stream()
                .map(b -> b.movie().title()).toList();
        assertEquals(List.of("헤어질 결심", "패스트 라이브즈", "듄: 파트 2"), best);
    }

    @Test
    void barsAreSortedAndLimited() {
        StatsQuery.YearStats stats = StatsQuery.forYear(2026, movies, viewings);
        assertTrue(stats.genres().size() <= 5);
        assertEquals(Platform.NETFLIX, stats.platforms().keySet().iterator().next());
        assertEquals(5L, stats.platforms().get(Platform.NETFLIX));
        assertEquals(2L, stats.platforms().get(Platform.THEATER));
    }

    @Test
    void bestUsesLatestRatedViewingOfTheYear() {
        Movie movie = new Movie(1, null, "파묘", 2024, List.of("공포"), LocalDate.of(2026, 12, 4), 4.5,
                java.util.Set.of(Platform.NETFLIX), 2, null);
        List<Viewing> twoIn2026 = List.of(
                new Viewing(1, 1, LocalDate.of(2026, 3, 1), Platform.THEATER, 4.5, null, null),
                new Viewing(2, 1, LocalDate.of(2026, 12, 4), Platform.NETFLIX, null, null, null)); // 별점 없이 다시 봄
        StatsQuery.YearStats stats = StatsQuery.forYear(2026, List.of(movie), twoIn2026);
        assertEquals(1, stats.best().size());
        assertEquals(4.5, stats.best().getFirst().rating());
    }
}
