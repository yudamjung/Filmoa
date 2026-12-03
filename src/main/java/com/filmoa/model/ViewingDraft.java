package com.filmoa.model;

import java.time.LocalDate;

public record ViewingDraft(
        LocalDate watchedOn,
        Platform platform,
        Integer rating, // 0.5~5.0을 ×2한 1~10 정수, 미입력 시 null
        String oneLiner,
        String review
) {}