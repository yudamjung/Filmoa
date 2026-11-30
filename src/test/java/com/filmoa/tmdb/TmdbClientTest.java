package com.filmoa.tmdb;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TmdbClientTest {

    @Test
    void parsesSearchResults() throws IOException {
        String body = """
                {"page":1,"results":[
                  {"id":27205,"title":"인셉션","release_date":"2010-07-15","poster_path":"/abc.jpg"},
                  {"id":99,"title":"포스터 없음","release_date":"","poster_path":null}
                ]}""";

        List<TmdbMovie> movies = TmdbClient.parseSearch(body);

        assertEquals(2, movies.size());
        TmdbMovie inception = movies.getFirst();
        assertEquals(27205, inception.tmdbId());
        assertEquals("인셉션", inception.title());
        assertEquals(2010, inception.releaseYear());
        assertTrue(inception.hasPoster());

        TmdbMovie noPoster = movies.get(1);
        assertNull(noPoster.releaseYear());
        assertFalse(noPoster.hasPoster());
    }

    @Test
    void emptyResultsGiveEmptyList() throws IOException {
        assertTrue(TmdbClient.parseSearch("{\"page\":1,\"results\":[]}").isEmpty());
    }
}
