package com.filmoa.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AppConfigTest {

    @Test
    void parsesEnvLinesSkippingCommentsAndQuotes() {
        Map<String, String> values = AppConfig.parse(List.of(
                "# comment",
                "",
                "TMDB_API_KEY=abc123",
                "export FILMOA_DB_USER = filmoa",
                "FILMOA_DB_PASSWORD=\"p@ss=word\"",
                "not a pair"));
        assertEquals("abc123", values.get("TMDB_API_KEY"));
        assertEquals("filmoa", values.get("FILMOA_DB_USER"));
        assertEquals("p@ss=word", values.get("FILMOA_DB_PASSWORD"));
        assertEquals(3, values.size());
    }

    @Test
    void environmentWinsOverFileAndBlankMeansMissing() {
        AppConfig config = new AppConfig(
                Map.of("TMDB_API_KEY", "from-file", "FILMOA_DB_URL", ""),
                Map.of("TMDB_API_KEY", "from-env"));
        assertEquals(Optional.of("from-env"), config.tmdbApiKey());
        assertEquals(Optional.empty(), config.dbUrl());
        assertFalse(config.hasDatabase());
        assertEquals("ko-KR", config.tmdbLanguage());
        assertFalse(config.toString().contains("from-env"));
    }
}
