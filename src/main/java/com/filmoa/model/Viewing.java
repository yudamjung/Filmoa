package com.filmoa.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * 관람 기록 한 건(S03-1). 한 작품에 여러 번 볼 수 있고, 회차(1차·2차)는 날짜순으로 정한다.
 *
 * @param id        관람 ID (DB PK)
 * @param movieId   작품 ID
 * @param watchedOn 관람일
 * @param platform  어디서 봤는지
 * @param rating    별점(0.5 단위). 없으면 null
 * @param oneLiner  한줄평. 없으면 null
 * @param review    감상(여러 줄). 없으면 null
 */
public record Viewing(
        long id,
        long movieId,
        LocalDate watchedOn,
        Platform platform,
        Double rating,
        String oneLiner,
        String review) {

    public Viewing {
        Objects.requireNonNull(watchedOn, "watchedOn");
        Objects.requireNonNull(platform, "platform");
        oneLiner = blankToNull(oneLiner);
        review = blankToNull(review);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public boolean hasRating() {
        return rating != null;
    }

    /** 한줄평이나 감상 중 하나라도 있으면 true. */
    public boolean hasNote() {
        return oneLiner != null || review != null;
    }
}
