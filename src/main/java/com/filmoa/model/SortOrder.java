package com.filmoa.model;

/** 메인 화면 정렬 칩. 연도 구역은 '최근 본 순'에서만 나눈다. */
public enum SortOrder {
    RECENT("최근 본 순", true),
    RATING("별점 높은 순", false),
    MOST_WATCHED("많이 본 순", false),
    TITLE("제목순", false);

    private final String label;
    private final boolean groupedByYear;

    SortOrder(String label, boolean groupedByYear) {
        this.label = label;
        this.groupedByYear = groupedByYear;
    }

    public String label() {
        return label;
    }

    public boolean groupedByYear() {
        return groupedByYear;
    }
}
