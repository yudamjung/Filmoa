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

    public List<TmdbMovie> searchMovies(String query, Integer year) throws IOException, InterruptedException {
        StringBuilder path = new StringBuilder("/search/movie?include_adult=false")
                .append("&query=").append(encode(query))
                .append("&language=").append(encode(language));
        if (year != null) {
            path.append("&primary_release_year=").append(year);
        }
        return parseSearch(get(path.toString()));
    }

    public Optional<TmdbMovie> findBestMatch(String title, Integer year) throws IOException, InterruptedException {
        Optional<TmdbMovie> match = firstWithPoster(searchMovies(title, year));
        if (match.isEmpty() && year != null) {
            match = firstWithPoster(searchMovies(title, null));
        }
        return match;
    }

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
