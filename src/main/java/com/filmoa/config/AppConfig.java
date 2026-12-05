package com.filmoa.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class AppConfig {

    public static final String TMDB_API_KEY = "TMDB_API_KEY";
    public static final String TMDB_LANGUAGE = "TMDB_LANGUAGE";
    public static final String DB_URL = "FILMOA_DB_URL";
    public static final String DB_USER = "FILMOA_DB_USER";
    public static final String DB_PASSWORD = "FILMOA_DB_PASSWORD";

    private final Map<String, String> fileValues;
    private final Map<String, String> environment;

    AppConfig(Map<String, String> fileValues, Map<String, String> environment) {
        this.fileValues = Map.copyOf(fileValues);
        this.environment = environment;
    }

    public static AppConfig load() {
        return load(Path.of(".env"));
    }

    public static AppConfig load(Path envFile) {
        Map<String, String> values = Map.of();
        if (Files.isRegularFile(envFile)) {
            try {
                values = parse(Files.readAllLines(envFile, StandardCharsets.UTF_8));
            } catch (IOException e) {
                System.err.println("[Filmoa] .env 파일을 읽지 못했습니다: " + e.getMessage());
            }
        }
        return new AppConfig(values, System.getenv());
    }

    static Map<String, String> parse(List<String> lines) {
        Map<String, String> values = new HashMap<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).strip();
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).strip();
            String value = line.substring(eq + 1).strip();
            if (value.length() >= 2
                    && (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'"))) {
                value = value.substring(1, value.length() - 1);
            }
            values.put(key, value);
        }
        return values;
    }

    public Optional<String> get(String key) {
        String value = environment.get(key);
        if (value == null || value.isBlank()) {
            value = fileValues.get(key);
        }
        return value == null || value.isBlank() ? Optional.empty() : Optional.of(value);
    }

    public Optional<String> tmdbApiKey() {
        return get(TMDB_API_KEY);
    }

    public String tmdbLanguage() {
        return get(TMDB_LANGUAGE).orElse("ko-KR");
    }

    public Optional<String> dbUrl() {
        return get(DB_URL);
    }

    public Optional<String> dbUser() {
        return get(DB_USER);
    }

    public Optional<String> dbPassword() {
        return get(DB_PASSWORD);
    }

    public boolean hasDatabase() {
        return dbUrl().isPresent() && dbUser().isPresent();
    }

    @Override
    public String toString() {
        return "AppConfig[tmdbApiKey=" + (tmdbApiKey().isPresent() ? "set" : "missing")
                + ", db=" + (hasDatabase() ? "set" : "missing") + "]";
    }
}
