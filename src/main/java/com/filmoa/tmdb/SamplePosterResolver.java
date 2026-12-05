package com.filmoa.tmdb;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.model.Movie;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class SamplePosterResolver {

    private SamplePosterResolver() {
    }

    public static void resolveInBackground(SampleMovieRepository repository, TmdbClient tmdb, Runnable onUpdated) {
        List<Movie> targets = repository.findAll().stream()
                .filter(m -> m.tmdbId() == null)
                .toList();
        if (targets.isEmpty()) {
            return;
        }
        Thread worker = new Thread(() -> {
            Map<Long, TmdbMovie> found = new ConcurrentHashMap<>();
            Map<Integer, String> genres = Map.of();
            try {
                genres = tmdb.fetchGenres();
            } catch (IOException e) {
                System.err.println("[Filmoa] TMDB 장르 목록을 받지 못했어요: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            Map<Integer, String> genreNames = genres;
            for (Movie movie : targets) {
                try {
                    Optional<TmdbMovie> match = tmdb.findBestMatch(movie.title(), movie.releaseYear());
                    match.ifPresent(m -> found.put(movie.id(), m));
                } catch (IOException e) {
                    System.err.println("[Filmoa] TMDB 검색 실패(" + movie.title() + "): " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            if (found.isEmpty()) {
                return;
            }
            SwingUtilities.invokeLater(() -> {
                found.forEach((id, m) -> repository.applyTmdb(id, m.tmdbId(), m.posterPath(),
                        m.genreNames(genreNames)));
                onUpdated.run();
            });
        }, "tmdb-sample-posters");
        worker.setDaemon(true);
        worker.start();
    }
}
