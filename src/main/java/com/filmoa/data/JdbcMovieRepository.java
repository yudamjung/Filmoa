package com.filmoa.data;

import com.filmoa.model.Movie;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.Platform;
import com.filmoa.model.RecordValidator;
import com.filmoa.model.Viewing;
import com.filmoa.model.ViewingDraft;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class JdbcMovieRepository implements MovieRepository {

    private final String url;
    private final String user;
    private final String password;

    public JdbcMovieRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = (password == null) ? "" : password;

        try {
            connect().close();
        } catch (SQLException e) {
            throw new DataAccessException("MySQL 데이터베이스에 연결할 수 없습니다.", e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public List<Movie> findAll() {
        Map<Long, MovieRow> movieRows = new LinkedHashMap<>();
        String movieSql = "SELECT id, tmdb_id, title, release_year, poster_path FROM movie";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(movieSql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long id = rs.getLong("id");
                long tmdbRaw = rs.getLong("tmdb_id");
                Long tmdbId = rs.wasNull() ? null : tmdbRaw;
                int yearRaw = rs.getInt("release_year");
                Integer releaseYear = rs.wasNull() ? null : yearRaw;

                movieRows.put(id, new MovieRow(
                        id,
                        tmdbId,
                        rs.getString("title"),
                        releaseYear,
                        rs.getString("poster_path")
                ));
            }

            if (movieRows.isEmpty()) {
                return List.of();
            }

            Map<Long, List<String>> genresByMovie = loadGenresMap(conn);

            List<Viewing> allViewings = loadAllViewings(conn);
            Map<Long, List<Viewing>> viewingsByMovie = new LinkedHashMap<>();
            for (Viewing v : allViewings) {
                viewingsByMovie.computeIfAbsent(v.movieId(), k -> new ArrayList<>()).add(v);
            }

            List<Movie> result = new ArrayList<>();
            for (MovieRow row : movieRows.values()) {
                List<Viewing> list = viewingsByMovie.getOrDefault(row.id(), List.of());
                if (list.isEmpty()) {
                    continue;
                }
                result.add(buildSummary(row, genresByMovie.getOrDefault(row.id(), List.of()), list));
            }
            return result;

        } catch (SQLException e) {
            throw new DataAccessException("작품 목록을 불러오는 중 오류가 발생했습니다.", e);
        }
    }

    @Override
    public Optional<Movie> findById(long movieId) {
        String sql = "SELECT id, tmdb_id, title, release_year, poster_path FROM movie WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                long tmdbRaw = rs.getLong("tmdb_id");
                Long tmdbId = rs.wasNull() ? null : tmdbRaw;
                int yearRaw = rs.getInt("release_year");
                Integer releaseYear = rs.wasNull() ? null : yearRaw;

                MovieRow row = new MovieRow(
                        rs.getLong("id"),
                        tmdbId,
                        rs.getString("title"),
                        releaseYear,
                        rs.getString("poster_path")
                );

                List<String> genres = loadGenresForMovie(conn, movieId);
                List<Viewing> viewings = loadViewingsForMovie(conn, movieId);
                if (viewings.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(buildSummary(row, genres, viewings));
            }
        } catch (SQLException e) {
            throw new DataAccessException("작품 정보를 불러오는 중 오류가 발생했습니다.", e);
        }
    }

    @Override
    public List<Viewing> findViewings(long movieId) {
        try (Connection conn = connect()) {
            return loadViewingsForMovie(conn, movieId);
        } catch (SQLException e) {
            throw new DataAccessException("관람 기록을 불러오는 중 오류가 발생했습니다.", e);
        }
    }

    @Override
    public List<Viewing> findAllViewings() {
        try (Connection conn = connect()) {
            return loadAllViewings(conn);
        } catch (SQLException e) {
            throw new DataAccessException("전체 관람 기록을 불러오는 중 오류가 발생했습니다.", e);
        }
    }

    @Override
    public List<String> allGenres() {
        String sql = "SELECT name FROM genre ORDER BY sort_order ASC";
        List<String> list = new ArrayList<>();
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("name"));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("장르 목록을 불러오는 중 오류가 발생했습니다.", e);
        }
    }

    @Override
    public long saveNew(MovieDraft movie, ViewingDraft firstViewing) {
        String insertMovieSql = "INSERT INTO movie (title, release_year, poster_path, tmdb_id) VALUES (?, ?, ?, ?)";
        String insertViewingSql = "INSERT INTO viewing (movie_id, watched_on, platform, rating, one_liner, review) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try {
                long movieId;
                try (PreparedStatement ps = conn.prepareStatement(insertMovieSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, movie.title());
                    if (movie.releaseYear() == null) ps.setNull(2, Types.INTEGER);
                    else ps.setInt(2, movie.releaseYear());
                    ps.setString(3, movie.posterPath());
                    if (movie.tmdbId() == null) ps.setNull(4, Types.BIGINT);
                    else ps.setLong(4, movie.tmdbId());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("생성된 작품 ID를 가져오지 못했습니다.");
                        }
                        movieId = keys.getLong(1);
                    }
                }

                replaceMovieGenres(conn, movieId, movie.genres());

                try (PreparedStatement ps = conn.prepareStatement(insertViewingSql)) {
                    ps.setLong(1, movieId);
                    ps.setDate(2, Date.valueOf(firstViewing.watchedOn()));
                    ps.setString(3, firstViewing.platform().name());
                    if (firstViewing.rating() == null) ps.setNull(4, Types.INTEGER);
                    else ps.setInt(4, firstViewing.rating());
                    ps.setString(5, firstViewing.oneLiner());
                    ps.setString(6, firstViewing.review());
                    ps.executeUpdate();
                }

                conn.commit();
                return movieId;
            } catch (SQLException | RuntimeException e) {
                // 트랜잭션 중 어떤 예외든 먼저 되돌린다. 그냥 두면 finally의 setAutoCommit(true)가 반쯤 쓴 내용을 commit한다.
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("새 영화 기록 저장에 실패했습니다.", e);
        }
    }

    @Override
    public void updateMovie(long movieId, MovieDraft movie) {
        String updateSql = "UPDATE movie SET title = ?, release_year = ?, poster_path = ?, tmdb_id = ? WHERE id = ?";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, movie.title());
                    if (movie.releaseYear() == null) ps.setNull(2, Types.INTEGER);
                    else ps.setInt(2, movie.releaseYear());
                    ps.setString(3, movie.posterPath());
                    if (movie.tmdbId() == null) ps.setNull(4, Types.BIGINT);
                    else ps.setLong(4, movie.tmdbId());
                    ps.setLong(5, movieId);
                    ps.executeUpdate();
                }

                replaceMovieGenres(conn, movieId, movie.genres());
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                // 트랜잭션 중 어떤 예외든 먼저 되돌린다. 그냥 두면 finally의 setAutoCommit(true)가 반쯤 쓴 내용을 commit한다.
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("작품 정보 수정에 실패했습니다.", e);
        }
    }

    @Override
    public long addViewing(long movieId, ViewingDraft viewing) {
        String sql = "INSERT INTO viewing (movie_id, watched_on, platform, rating, one_liner, review) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, movieId);
            ps.setDate(2, Date.valueOf(viewing.watchedOn()));
            ps.setString(3, viewing.platform().name());
            if (viewing.rating() == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, viewing.rating());
            ps.setString(5, viewing.oneLiner());
            ps.setString(6, viewing.review());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DataAccessException("생성된 관람 ID를 가져오지 못했습니다.");
            }
        } catch (SQLException e) {
            throw new DataAccessException("관람 기록 추가에 실패했습니다.", e);
        }
    }

    @Override
    public void updateViewing(long viewingId, ViewingDraft viewing) {
        String sql = "UPDATE viewing SET watched_on = ?, platform = ?, rating = ?, one_liner = ?, review = ? WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(viewing.watchedOn()));
            ps.setString(2, viewing.platform().name());
            if (viewing.rating() == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, viewing.rating());
            ps.setString(4, viewing.oneLiner());
            ps.setString(5, viewing.review());
            ps.setLong(6, viewingId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("관람 기록 수정에 실패했습니다.", e);
        }
    }

    @Override
    public void delete(long movieId) {
        // ON DELETE CASCADE에 의해 viewing과 movie_genre도 함께 삭제됨
        String sql = "DELETE FROM movie WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, movieId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("작품 삭제에 실패했습니다.", e);
        }
    }

    @Override
    public void deleteViewing(long viewingId) {
        String findMovieSql = "SELECT movie_id FROM viewing WHERE id = ?";
        String countSql = "SELECT COUNT(*) FROM viewing WHERE movie_id = ?";
        String deleteSql = "DELETE FROM viewing WHERE id = ?";

        try (Connection conn = connect()) {
            long movieId;
            try (PreparedStatement ps = conn.prepareStatement(findMovieSql)) {
                ps.setLong(1, viewingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DataAccessException("삭제할 관람 기록이 존재하지 않습니다.");
                    }
                    movieId = rs.getLong("movie_id");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                ps.setLong(1, movieId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) <= 1) {
                        throw new IllegalStateException("마지막 관람 기록은 단독으로 삭제할 수 없어요.");
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                ps.setLong(1, viewingId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DataAccessException("관람 기록 삭제에 실패했습니다.", e);
        }
    }

    @Override
    public Optional<Movie> findByTmdbId(long tmdbId) {
        String sql = "SELECT id FROM movie WHERE tmdb_id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, tmdbId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return findById(rs.getLong("id"));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("TMDB 중복 확인 중 오류가 발생했습니다.", e);
        }
    }

    @Override
    public Optional<Movie> findSameTitle(String title, Integer year, long excludeId) {
        String key = RecordValidator.titleKey(title);
        return findAll().stream()
                .filter(m -> m.id() != excludeId)
                .filter(m -> RecordValidator.titleKey(m.title()).equals(key))
                .filter(m -> Objects.equals(m.releaseYear(), year))
                .findFirst();
    }

    private void replaceMovieGenres(Connection conn, long movieId, List<String> genreNames) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM movie_genre WHERE movie_id = ?")) {
            del.setLong(1, movieId);
            del.executeUpdate();
        }
        if (genreNames == null || genreNames.isEmpty()) {
            return;
        }
        String insertSql = "INSERT INTO movie_genre (movie_id, genre_id) " +
                "SELECT ?, id FROM genre WHERE name = ?";
        try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
            for (String name : genreNames) {
                ins.setLong(1, movieId);
                ins.setString(2, name);
                ins.addBatch();
            }
            ins.executeBatch();
        }
    }

    private Map<Long, List<String>> loadGenresMap(Connection conn) throws SQLException {
        String sql = "SELECT mg.movie_id, g.name FROM movie_genre mg " +
                "JOIN genre g ON mg.genre_id = g.id ORDER BY g.sort_order ASC";
        Map<Long, List<String>> map = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.computeIfAbsent(rs.getLong("movie_id"), k -> new ArrayList<>())
                        .add(rs.getString("name"));
            }
        }
        return map;
    }

    private List<String> loadGenresForMovie(Connection conn, long movieId) throws SQLException {
        String sql = "SELECT g.name FROM movie_genre mg " +
                "JOIN genre g ON mg.genre_id = g.id WHERE mg.movie_id = ? ORDER BY g.sort_order ASC";
        List<String> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("name"));
                }
            }
        }
        return list;
    }

    private List<Viewing> loadAllViewings(Connection conn) throws SQLException {
        String sql = "SELECT id, movie_id, watched_on, platform, rating, one_liner, review " +
                "FROM viewing ORDER BY watched_on DESC, id DESC";
        List<Viewing> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapViewing(rs));
            }
        }
        return list;
    }

    private List<Viewing> loadViewingsForMovie(Connection conn, long movieId) throws SQLException {
        String sql = "SELECT id, movie_id, watched_on, platform, rating, one_liner, review " +
                "FROM viewing WHERE movie_id = ? ORDER BY watched_on DESC, id DESC";
        List<Viewing> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapViewing(rs));
                }
            }
        }
        return list;
    }

    private Viewing mapViewing(ResultSet rs) throws SQLException {
        int ratingRaw = rs.getInt("rating");
        Double rating = rs.wasNull() ? null : ratingRaw / 2.0;
        LocalDate watchedOn = rs.getDate("watched_on").toLocalDate();
        Platform platform = Platform.valueOf(rs.getString("platform"));
        return new Viewing(
                rs.getLong("id"),
                rs.getLong("movie_id"),
                watchedOn,
                platform,
                rating,
                rs.getString("one_liner"),
                rs.getString("review")
        );
    }

    private Movie buildSummary(MovieRow row, List<String> genres, List<Viewing> viewings) {
        List<Viewing> sorted = viewings.stream()
                .sorted(Comparator.comparing(Viewing::watchedOn).reversed())
                .toList();
        Viewing latest = sorted.getFirst();
        List<Movie.Watch> watches = sorted.stream().map(v -> new Movie.Watch(v.watchedOn(), v.rating())).toList();
        Set<Platform> platforms = EnumSet.noneOf(Platform.class);
        for (Viewing v : sorted) {
            platforms.add(v.platform());
        }
        return new Movie(
                row.id(),
                row.tmdbId(),
                row.title(),
                row.releaseYear(),
                List.copyOf(genres),
                latest.watchedOn(),
                Movie.representativeRating(watches),
                platforms,
                sorted.size(),
                row.posterPath(),
                watches
        );
    }

    private record MovieRow(long id, Long tmdbId, String title, Integer releaseYear, String posterPath) {
    }
}