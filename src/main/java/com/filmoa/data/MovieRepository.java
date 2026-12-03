package com.filmoa.data;

import com.filmoa.model.Movie;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.Viewing;
import com.filmoa.model.ViewingDraft;

import java.util.List;
import java.util.Optional;
import com.filmoa.model.Viewing;

import java.util.List;
import java.util.Optional;

/**
 * 작품·관람 기록 저장소. 실패하면 DataAccessException을 던진다.
 * TODO(MySQL): JdbcMovieRepository로 구현한다. 접속 정보는 AppConfig(.env 또는 환경 변수)에서 받고,
 * 화면에서는 SwingWorker로 호출해 EDT를 막지 않는다.
 */
public interface MovieRepository {

    /** 메인 화면에 보일 모든 작품(작품별 최근 관람·대표 별점·관람 횟수 집계 포함). */
    List<Movie> findAll();

    Optional<Movie> findById(long movieId);

    /** 한 작품의 관람 기록, 최근 관람부터. */
    List<Viewing> findViewings(long movieId);

    /** 모든 관람 기록(통계용). */
    List<Viewing> findAllViewings();
    
    List<String> allGenres();
    
    long saveNew(MovieDraft movie, ViewingDraft firstViewing);

    void updateMovie(long movieId, MovieDraft movie);

    long addViewing(long movieId, ViewingDraft viewing);

    void updateViewing(long viewingId, ViewingDraft viewing);

    /** 작품과 그 작품의 관람 기록을 모두 지운다. */
    void delete(long movieId);

    /**
     * 관람 기록 하나를 지운다. 작품에는 관람이 하나 이상 있어야 하므로 마지막 관람은 지울 수 없다
     * (IllegalStateException). 그럴 때는 작품을 통째로 지운다(P6).
     */
    void deleteViewing(long viewingId);
    
    Optional<Movie> findByTmdbId(long tmdbId);

    Optional<Movie> findSameTitle(String title, Integer year, long excludeId);
}
