package com.filmoa.model;

/** 관람 플랫폼. 칩 순서는 이 선언 순서를 따른다. */
public enum Platform {
    NETFLIX("넷플릭스"),
    DISNEY_PLUS("디즈니+"),
    APPLE_TV_PLUS("애플TV+"),
    TVING("티빙"),
    COUPANG_PLAY("쿠팡플레이"),
    WAVVE("웨이브"),
    WATCHA("왓챠"),
    THEATER("극장"),
    TV("TV"),
    ETC("기타");

    private final String label;

    Platform(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
