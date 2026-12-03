package com.filmoa.data;

import com.filmoa.model.Movie;
import com.filmoa.model.Platform;
import com.filmoa.model.Viewing;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleMovieRepositoryTest {

    private final SampleMovieRepository repository = new SampleMovieRepository();

    @Test
    void summaryComesFromLatestViewing() {
        Movie inception = repository.findById(1).orElseThrow();
        assertEquals(LocalDate.of(2026, 11, 20), inception.lastWatchedOn());
        assertEquals(3.5, inception.rating());
        assertEquals(2, inception.watchCount());
        assertEquals(Set.of(Platform.NETFLIX, Platform.THEATER), inception.platforms());
    }

    @Test
    void viewingsAreNewestFirst() {
        List<Viewing> list = repository.findViewings(1);
        assertEquals(LocalDate.of(2026, 11, 20), list.get(0).watchedOn());
        assertEquals(LocalDate.of(2025, 8, 14), list.get(1).watchedOn());
    }

    @Test
    void deletingViewingRecomputesRepresentativeRating() {
        long latest = repository.findViewings(1).getFirst().id();
        repository.deleteViewing(latest);
        Movie inception = repository.findById(1).orElseThrow();
        assertEquals(4.5, inception.rating());
        assertEquals(1, inception.watchCount());
    }

    @Test
    void lastViewingCannotBeDeletedAlone() {
        long only = repository.findViewings(9).getFirst().id();
        assertThrows(IllegalStateException.class, () -> repository.deleteViewing(only));
    }

    @Test
    void deletingMovieRemovesItsViewings() {
        repository.delete(1);
        assertTrue(repository.findById(1).isEmpty());
        assertTrue(repository.findAllViewings().stream().noneMatch(v -> v.movieId() == 1));
    }

    @Test
    void applyTmdbReplacesSamplePoster() {
        assertEquals(SampleMovieRepository.SAMPLE_POSTER, repository.findById(1).orElseThrow().posterPath());
        repository.applyTmdb(1, 27205, "/inception.jpg", List.of("액션", "SF", "모험"));
        Movie inception = repository.findById(1).orElseThrow();
        assertEquals(27205L, inception.tmdbId());
        assertEquals("/inception.jpg", inception.posterPath());
        assertEquals(List.of("액션", "SF", "모험"), inception.genres());
    }

    @Test
    void applyTmdbKeepsGenresWhenEmpty() {
        List<String> before = repository.findById(1).orElseThrow().genres();
        repository.applyTmdb(1, 27205, "/inception.jpg", List.of());
        assertEquals(before, repository.findById(1).orElseThrow().genres());
    }

    @Test
    void applyTmdbKeepsMovieWithoutPoster() {
        repository.applyTmdb(9, 1, "/poster.jpg", List.of("드라마"));
        Movie movie = repository.findById(9).orElseThrow();
        assertNull(movie.posterPath()); // 포스터 없는 작품의 데모는 그대로 둔다
        assertEquals(List.of("드라마"), movie.genres());
    }
}
