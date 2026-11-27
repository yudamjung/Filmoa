package com.filmoa.model;

/**
 * 메인 화면의 검색·필터 조건. null이면 해당 조건을 쓰지 않는다.
 *
 * @param query     제목 검색어
 * @param platform  플랫폼 칩('전체'면 null)
 * @param genre     상세 필터 · 장르
 * @param minRating 상세 필터 · 최소 별점
 * @param year      상세 필터 · 관람 연도
 */
public record MovieFilter(String query, Platform platform, String genre, Double minRating, Integer year) {

    public static final MovieFilter NONE = new MovieFilter(null, null, null, null, null);

    public MovieFilter {
        query = query == null || query.isBlank() ? null : query.strip();
    }

    /** '상세 필터 · N'에 표시할 개수(장르·최소 별점·관람 연도). */
    public int detailCount() {
        int count = 0;
        if (genre != null) count++;
        if (minRating != null) count++;
        if (year != null) count++;
        return count;
    }

    public boolean isEmpty() {
        return query == null && platform == null && detailCount() == 0;
    }

    public MovieFilter withQuery(String value) {
        return new MovieFilter(value, platform, genre, minRating, year);
    }

    public MovieFilter withPlatform(Platform value) {
        return new MovieFilter(query, value, genre, minRating, year);
    }

    public MovieFilter withGenre(String value) {
        return new MovieFilter(query, platform, value, minRating, year);
    }

    public MovieFilter withMinRating(Double value) {
        return new MovieFilter(query, platform, genre, value, year);
    }

    public MovieFilter withYear(Integer value) {
        return new MovieFilter(query, platform, genre, minRating, value);
    }

    public MovieFilter withoutDetail() {
        return new MovieFilter(query, platform, null, null, null);
    }
}
