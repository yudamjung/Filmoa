package com.filmoa.tmdb;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TmdbClientTest {

    @Test
    void parsesSearchResults() throws IOException {
        String body = """
                {"page":1,"results":[
                  {"id":27205,"title":"인셉션","release_date":"2010-07-15","poster_path":"/abc.jpg","genre_ids":[28,878]},
                  {"id":99,"title":"포스터 없음","release_date":"","poster_path":null}
                ]}""";

        List<TmdbMovie> movies = TmdbClient.parseSearch(body);

        assertEquals(2, movies.size());
        TmdbMovie inception = movies.getFirst();
        assertEquals(27205, inception.tmdbId());
        assertEquals("인셉션", inception.title());
        assertEquals(2010, inception.releaseYear());
        assertTrue(inception.hasPoster());
        assertEquals(List.of(28, 878), inception.genreIds());

        TmdbMovie noPoster = movies.get(1);
        assertNull(noPoster.releaseYear());
        assertFalse(noPoster.hasPoster());
        assertTrue(noPoster.genreIds().isEmpty());
    }

    @Test
    void parsesGenreNames() throws IOException {
        assertEquals(Map.of(28, "액션", 878, "SF"), TmdbClient.parseGenres(
                "{\"genres\":[{\"id\":28,\"name\":\"액션\"},{\"id\":878,\"name\":\"SF\"}]}"));
    }

    @Test
    void genreNamesFollowMovieOrderAndSkipUnknownIds() {
        TmdbMovie movie = new TmdbMovie(1, "제목", 2020, null, List.of(878, 12345, 28));
        assertEquals(List.of("SF", "액션"), movie.genreNames(Map.of(28, "액션", 878, "SF")));
        assertTrue(movie.genreNames(Map.of()).isEmpty());
    }

    @Test
    void emptyResultsGiveEmptyList() throws IOException {
        assertTrue(TmdbClient.parseSearch("{\"page\":1,\"results\":[]}").isEmpty());
    }
}
