package com.filmoa.tmdb;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record TmdbMovie(long tmdbId, String title, Integer releaseYear, String posterPath,
                        List<Integer> genreIds) {

    public TmdbMovie {
        genreIds = List.copyOf(genreIds);
    }

    public List<String> genreNames(Map<Integer, String> names) {
        return genreIds.stream().map(names::get).filter(Objects::nonNull).toList();
    }

    public boolean hasPoster() {
        return posterPath != null && !posterPath.isBlank();
    }
}
