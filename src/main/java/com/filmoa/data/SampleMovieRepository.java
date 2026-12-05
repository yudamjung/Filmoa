package com.filmoa.data;

import com.filmoa.model.Movie;
import com.filmoa.model.Platform;
import com.filmoa.model.Viewing;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.filmoa.model.Platform.COUPANG_PLAY;
import static com.filmoa.model.Platform.DISNEY_PLUS;
import static com.filmoa.model.Platform.NETFLIX;
import static com.filmoa.model.Platform.THEATER;
import static com.filmoa.model.Platform.TVING;
import static com.filmoa.model.Platform.WATCHA;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.ViewingDraft;
/**
 * 프론트 화면 확인용 메모리 저장소. Figma 와이어프레임의 12편과 관람 기록을 담았다.
 * 관람 기록이 원본이고, 작품 요약(최근 관람일·대표 별점·플랫폼·관람 수)은 관람에서 계산한다.
 * TODO(MySQL): 백엔드가 준비되면 App에서 JdbcMovieRepository로 바꾸고 이 클래스는 테스트·데모용으로만 둔다.
 */
public class SampleMovieRepository implements MovieRepository {

    /**
     * 샘플에는 처음에 실제 TMDB poster_path가 없어서 포스터 자리 색으로 보이도록 표시만 해 둔다.
     * PosterLoader는 TMDB 형식("/xxxx.jpg")이 아닌 경로는 내려받지 않는다.
     * TMDB 키가 있으면 SamplePosterResolver가 제목·연도로 찾아 applyTmdb()로 실제 경로와 장르를 채운다.
     */
    public static final String SAMPLE_POSTER = "sample";

    /** 작품 자체 정보(관람과 무관한 부분). */
    private record MovieInfo(long id, Long tmdbId, String title, Integer releaseYear, List<String> genres,
                             String posterPath) {
    }

    private final Map<Long, MovieInfo> movies = new LinkedHashMap<>();
    private final List<Viewing> viewings = new ArrayList<>();
    private long nextViewingId = 1;

    public SampleMovieRepository() {
        this(true);
    }

    /** @param withData false면 첫 실행(기록 0편) 상태로 시작한다. */
    public SampleMovieRepository(boolean withData) {
        if (!withData) {
            return;
        }
        movie(1, "인셉션", 2010, List.of("액션", "SF"), SAMPLE_POSTER);
        view(1, "2026-11-20", NETFLIX, 3.5, "두 번째라 결말보다 과정이 보였다", """
                처음 봤을 때는 마지막 장면의 팽이만 기억에 남았다.
                다시 보니 코브가 결국 무엇을 내려놓았는지가 더 크게 다가왔다.

                긴장감은 처음보다 덜했지만, 그만큼 인물의 선택이 선명해졌다.""");
        view(1, "2025-08-14", THEATER, 4.5, "꿈속의 꿈, 극장에서 봐야 하는 영화", """
                IMAX 화면 가득 접히는 도시 장면에서 숨을 멈췄다.
                규칙을 이해하느라 정신없었지만, 끝나고 나서 한참을 자리에서 못 일어났다.""");

        movie(2, "퍼펙트 데이즈", 2023, List.of("드라마"), SAMPLE_POSTER);
        view(2, "2026-09-14", NETFLIX, null, null, null);

        movie(3, "듄: 파트 2", 2024, List.of("SF", "모험"), SAMPLE_POSTER);
        view(3, "2026-05-03", THEATER, 4.0, "사막의 소리가 몸으로 느껴졌다", null);

        movie(4, "패스트 라이브즈", 2023, List.of("로맨스", "드라마"), SAMPLE_POSTER);
        view(4, "2026-03-22", NETFLIX, 4.5, "인연이라는 말이 이렇게 조용할 수 있다니", null);

        movie(5, "헤어질 결심", 2022, List.of("미스터리", "로맨스"), SAMPLE_POSTER);
        view(5, "2026-02-10", NETFLIX, 5.0, "세 번째에야 대사가 하나씩 들렸다", null);
        view(5, "2026-01-03", NETFLIX, 4.5, null, null);
        view(5, "2023-03-01", NETFLIX, 4.5, null, null);

        movie(6, "파묘", 2024, List.of("공포", "미스터리"), SAMPLE_POSTER);
        view(6, "2026-01-15", THEATER, 3.5, null, null);

        movie(7, "애프터썬", 2022, List.of("드라마"), SAMPLE_POSTER);
        view(7, "2025-12-27", NETFLIX, 5.0, "기억은 캠코더 화질처럼 흐릿하고 따뜻하다", null);

        movie(8, "오펜하이머", 2023, List.of("드라마", "역사"), SAMPLE_POSTER);
        view(8, "2025-10-02", COUPANG_PLAY, 4.5, null, null);

        movie(9, "우리들", 2016, List.of("드라마", "가족"), null);
        view(9, "2025-06-18", WATCHA, null, null, null);

        movie(10, "서울의 봄", 2023, List.of("드라마", "역사"), SAMPLE_POSTER);
        view(10, "2025-04-05", TVING, 4.0, null, null);
        view(10, "2023-12-01", THEATER, 4.5, null, null);

        movie(11, "괴물", 2023, List.of("드라마", "미스터리"), SAMPLE_POSTER);
        view(11, "2025-02-21", TVING, 4.5, null, null);

        movie(12, "존 윅 4", 2023, List.of("액션", "스릴러"), SAMPLE_POSTER);
        view(12, "2025-01-09", DISNEY_PLUS, 3.0, null, null);
    }

    private void movie(long id, String title, Integer year, List<String> genres, String posterPath) {
        movies.put(id, new MovieInfo(id, null, title, year, genres, posterPath));
    }

    /**
     * TMDB에서 찾은 ID·poster_path·장르를 작품에 붙인다(데모 데이터용). 없는 작품이면 무시한다.
     * 장르가 비어 있으면 샘플 장르를 유지하고, 포스터 없음을 보여 주는 작품(null)은 그대로 둔다.
     */
    public void applyTmdb(long movieId, long tmdbId, String posterPath, List<String> genres) {
        movies.computeIfPresent(movieId, (id, info) ->
                new MovieInfo(id, tmdbId, info.title(), info.releaseYear(),
                        genres.isEmpty() ? info.genres() : List.copyOf(genres),
                        info.posterPath() == null ? null : posterPath));
    }

    private void view(long movieId, String date, Platform platform, Double rating, String oneLiner, String review) {
        viewings.add(new Viewing(nextViewingId++, movieId, LocalDate.parse(date), platform, rating, oneLiner, review));
    }

    private List<Viewing> viewingsOf(long movieId) {
        return viewings.stream()
                .filter(v -> v.movieId() == movieId)
                .sorted(Comparator.comparing(Viewing::watchedOn).reversed())
                .toList();
    }

    /** 관람에서 작품 요약을 만든다. 대표 별점은 별점을 남긴 관람 중 가장 최근 것. */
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
