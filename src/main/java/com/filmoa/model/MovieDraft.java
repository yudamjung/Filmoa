package com.filmoa.model;

import java.util.List;

public record MovieDraft(
        String title,
        Integer releaseYear,
        List<String> genres,
        String posterPath,
        Long tmdbId
) {}