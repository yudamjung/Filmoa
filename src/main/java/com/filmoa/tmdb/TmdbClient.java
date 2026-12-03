package com.filmoa.tmdb;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * TMDB API(v3) 클라이언트. 키는 AppConfig(.env 또는 환경 변수)에서 받는다.
 * v3 API 키는 api_key 쿼리로, v4 읽기 토큰("eyJ..."로 시작)은 Authorization 헤더로 보낸다.
 * 네트워크 호출이라 EDT가 아닌 스레드에서 불러야 한다.
 */
public final class TmdbClient {

    private static final String API_BASE = "https://api.themoviedb.org/3";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String apiKey;
    private final String language;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public TmdbClient(String apiKey, String language) {
        this.apiKey = Objects.requireNonNull(apiKey, "apiKey");
        this.language = Objects.requireNonNull(language, "language");
    }

    /** 제목으로 영화를 찾는다. year가 있으면 그 해 개봉작으로 좁힌다. */
    public List<TmdbMovie> searchMovies(String query, Integer year) throws IOException, InterruptedException {
        StringBuilder path = new StringBuilder("/search/movie?include_adult=false")
                .append("&query=").append(encode(query))
                .append("&language=").append(encode(language));
        if (year != null) {
            path.append("&primary_release_year=").append(year);
        }
        return parseSearch(get(path.toString()));
    }

    /** 제목·연도에 가장 잘 맞는, 포스터가 있는 첫 결과. 연도로 못 찾으면 연도 없이 한 번 더 찾는다. */
    public Optional<TmdbMovie> findBestMatch(String title, Integer year) throws IOException, InterruptedException {
        Optional<TmdbMovie> match = firstWithPoster(searchMovies(title, year));
        if (match.isEmpty() && year != null) {
            match = firstWithPoster(searchMovies(title, null));
        }
        return match;
    }

    /** 영화 장르 목록(장르 ID → 요청 언어의 이름). */
    public Map<Integer, String> fetchGenres() throws IOException, InterruptedException {
        return parseGenres(get("/genre/movie/list?language=" + encode(language)));
    }

    private static Optional<TmdbMovie> firstWithPoster(List<TmdbMovie> results) {
        return results.stream().filter(TmdbMovie::hasPoster).findFirst();
    }

    private String get(String pathAndQuery) throws IOException, InterruptedException {
        boolean bearer = apiKey.startsWith("eyJ");
        String url = API_BASE + pathAndQuery + (bearer ? "" : "&api_key=" + encode(apiKey));
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET();
        if (bearer) {
            request.header("Authorization", "Bearer " + apiKey);
        }
        HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            // URL에는 키가 들어 있으므로 오류 메시지에 넣지 않는다.
            throw new IOException("TMDB API HTTP " + response.statusCode());
        }
        return response.body();
    }

    static List<TmdbMovie> parseSearch(String body) throws IOException {
        JsonNode results = JSON.readTree(body).path("results");
        List<TmdbMovie> movies = new ArrayList<>();
        for (JsonNode node : results) {
            String releaseDate = node.path("release_date").asText("");
            Integer year = releaseDate.length() >= 4 ? Integer.valueOf(releaseDate.substring(0, 4)) : null;
            String poster = node.path("poster_path").isTextual() ? node.path("poster_path").asText() : null;
            List<Integer> genreIds = new ArrayList<>();
            node.path("genre_ids").forEach(id -> genreIds.add(id.asInt()));
            movies.add(new TmdbMovie(node.path("id").asLong(), node.path("title").asText(""), year, poster,
                    genreIds));
        }
        return movies;
    }

    static Map<Integer, String> parseGenres(String body) throws IOException {
        Map<Integer, String> genres = new HashMap<>();
        for (JsonNode node : JSON.readTree(body).path("genres")) {
            genres.put(node.path("id").asInt(), node.path("name").asText(""));
        }
        return genres;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
