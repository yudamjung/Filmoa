package com.filmoa.tmdb;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.model.Movie;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 데모(샘플) 작품의 실제 포스터와 장르를 TMDB에서 찾아 붙인다.
 * 실제 기록은 추가할 때(S02) TMDB 검색 결과의 poster_path와 장르를 DB에 저장하므로 이 과정이 필요 없다.
 */
public final class SamplePosterResolver {

    private SamplePosterResolver() {
    }

    /**
     * 백그라운드 스레드에서 찾고, 다 끝나면 EDT에서 저장소에 반영한 뒤 onUpdated를 부른다.
     * 네트워크 오류나 검색 실패는 해당 작품만 자리 색으로 남기고, 장르도 샘플 값을 그대로 쓴다.
     */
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
