package com.filmoa.data;

import com.filmoa.model.Movie;
import com.filmoa.model.Platform;
import com.filmoa.model.Viewing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.ViewingDraft;

/** DB 설정이 없을 때 쓰는 메모리 저장소. 비어 있는 상태로 시작하고, 앱을 끄면 사라진다. */
public class SampleMovieRepository implements MovieRepository {

    private record MovieInfo(long id, Long tmdbId, String title, Integer releaseYear, List<String> genres,
                             String posterPath) {
    }

    private final Map<Long, MovieInfo> movies = new LinkedHashMap<>();
    private final List<Viewing> viewings = new ArrayList<>();
    private long nextViewingId = 1;

    private List<Viewing> viewingsOf(long movieId) {
        return viewings.stream()
                .filter(v -> v.movieId() == movieId)
                .sorted(Comparator.comparing(Viewing::watchedOn).reversed())
                .toList();
    }

    private Movie summarize(MovieInfo info) {
        List<Viewing> list = viewingsOf(info.id());
        Viewing latest = list.getFirst();
        Set<Platform> platforms = EnumSet.noneOf(Platform.class);
        list.forEach(v -> platforms.add(v.platform()));
        List<Movie.Watch> watches = list.stream().map(v -> new Movie.Watch(v.watchedOn(), v.rating())).toList();
        return new Movie(info.id(), info.tmdbId(), info.title(), info.releaseYear(), info.genres(), latest.watchedOn(),
                Movie.representativeRating(watches), platforms, list.size(), info.posterPath(), watches);
    }

    @Override
    public List<Movie> findAll() {
        return movies.values().stream().map(this::summarize).toList();
    }

    @Override
    public Optional<Movie> findById(long movieId) {
        return Optional.ofNullable(movies.get(movieId)).map(this::summarize);
    }

    @Override
    public List<Viewing> findViewings(long movieId) {
        return viewingsOf(movieId);
    }

    @Override
    public List<Viewing> findAllViewings() {
        return List.copyOf(viewings);
    }

    @Override
    public void delete(long movieId) {
        movies.remove(movieId);
        viewings.removeIf(v -> v.movieId() == movieId);
    }

    @Override
    public void deleteViewing(long viewingId) {
        Viewing target = viewings.stream().filter(v -> v.id() == viewingId).findFirst()
                .orElseThrow(() -> new DataAccessException("관람 기록이 없어요: " + viewingId));
        if (viewingsOf(target.movieId()).size() <= 1) {
            throw new IllegalStateException("마지막 관람 기록은 단독으로 삭제할 수 없어요");
        }
        viewings.remove(target);
    }
    
    @Override
    public List<String> allGenres() {
        return List.of("액션", "모험", "애니메이션", "코미디", "범죄",
                "다큐멘터리", "드라마", "가족", "판타지", "역사",
                "공포", "음악", "미스터리", "로맨스", "SF",
                "TV 영화", "스릴러", "전쟁", "서부");
    }

    @Override
    public long saveNew(MovieDraft movie, ViewingDraft firstViewing) {
        long newId = movies.keySet().stream().mapToLong(Long::longValue).max().orElse(0L) + 1;
        movies.put(newId, new MovieInfo(newId, movie.tmdbId(), movie.title(),
                movie.releaseYear(), movie.genres(), movie.posterPath()));
        addViewing(newId, firstViewing);
        return newId;
    }

    @Override
    public void updateMovie(long movieId, MovieDraft movie) {
        movies.computeIfPresent(movieId, (id, old) ->
                new MovieInfo(id, movie.tmdbId(), movie.title(), movie.releaseYear(), movie.genres(), movie.posterPath()));
    }

    @Override
    public long addViewing(long movieId, ViewingDraft viewing) {
        long id = nextViewingId++;
        Double ratingDouble = (viewing.rating() == null) ? null : viewing.rating() / 2.0;
        viewings.add(new Viewing(id, movieId, viewing.watchedOn(), viewing.platform(),
                ratingDouble, viewing.oneLiner(), viewing.review()));
        return id;
    }

    @Override
    public void updateViewing(long viewingId, ViewingDraft viewing) {
        Double ratingDouble = (viewing.rating() == null) ? null : viewing.rating() / 2.0;
        for (int i = 0; i < viewings.size(); i++) {
            Viewing old = viewings.get(i);
            if (old.id() == viewingId) {
                viewings.set(i, new Viewing(viewingId, old.movieId(), viewing.watchedOn(),
                        viewing.platform(), ratingDouble, viewing.oneLiner(), viewing.review()));
                return;
            }
        }
    }

    @Override
    public Optional<Movie> findByTmdbId(long tmdbId) {
        return movies.values().stream()
                .filter(m -> m.tmdbId() != null && m.tmdbId() == tmdbId)
                .findFirst()
                .map(this::summarize);
    }

    @Override
    public Optional<Movie> findSameTitle(String title, Integer year, long excludeId) {
        String key = RecordValidator.titleKey(title);
        return movies.values().stream()
                .filter(m -> m.id() != excludeId)
                .filter(m -> RecordValidator.titleKey(m.title()).equals(key))
                .filter(m -> java.util.Objects.equals(m.releaseYear(), year))
                .findFirst()
                .map(this::summarize);
    }
    
}
