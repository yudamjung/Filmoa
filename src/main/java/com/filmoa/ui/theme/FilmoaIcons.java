package com.filmoa.ui.theme;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import java.awt.Color;

/** Figma에서 받은 SVG 아이콘(src/main/resources/com/filmoa/icons). 크기는 디자인 그대로. */
public final class FilmoaIcons {

    private static final String DIR = "com/filmoa/icons/";

    private FilmoaIcons() {
    }

    private static FlatSVGIcon svg(String name, int size) {
        return new FlatSVGIcon(DIR + name + ".svg", size, size);
    }

    public static FlatSVGIcon logo() {
        return svg("logo-film", 18);
    }

    public static FlatSVGIcon search() {
        return svg("search", 15);
    }

    public static FlatSVGIcon clear() {
        return svg("clear", 14);
    }

    public static FlatSVGIcon plus() {
        return svg("plus", 14);
    }

    /** 흰 바탕 버튼용 진한 plus('관람 추가'). */
    public static FlatSVGIcon plusDark() {
        FlatSVGIcon icon = plus();
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> FilmoaColors.TEXT_PRIMARY));
        return icon;
    }

    public static FlatSVGIcon filter() {
        return svg("filter", 13);
    }

    /** 칩이 검정(선택) 상태일 때 쓰는 흰 필터 아이콘. */
    public static FlatSVGIcon filterOnDark() {
        FlatSVGIcon icon = filter();
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> Color.WHITE));
        return icon;
    }

    public static FlatSVGIcon edit() {
        return svg("edit", 14);
    }

    public static FlatSVGIcon editDisabled() {
        return svg("edit-disabled", 14);
    }

    public static FlatSVGIcon trashDanger() {
        return svg("trash-danger", 14);
    }

    public static FlatSVGIcon trashDisabled() {
        return svg("trash-disabled", 14);
    }

    public static FlatSVGIcon star(int size) {
        return svg("star-full", size);
    }

    /** 포스터 없음 칸의 필름 아이콘(22). */
    public static FlatSVGIcon film() {
        return svg("film", 22);
    }

    /** 빈 상태(첫 실행) 아이콘(30). */
    public static FlatSVGIcon emptyFilm() {
        return svg("empty-film", 30);
    }

    /** 빈 상태(결과 없음) 아이콘(30). */
    public static FlatSVGIcon emptySearch() {
        return svg("empty-search", 30);
    }

    public static FlatSVGIcon starHalf(int size) {
        return svg("star-half", size);
    }

    public static FlatSVGIcon starEmpty(int size) {
        return svg("star-empty", size);
    }

    /** 팝업 아이콘(22): 빨강(위험·오류) */
    public static FlatSVGIcon warningDanger() {
        return svg("warning-danger", 22);
    }

    /** 팝업 아이콘(22): 노랑(경고) */
    public static FlatSVGIcon warningYellow() {
        return svg("warning-yellow", 22);
    }

    /** 통계 빈 상태 아이콘(30). */
    public static FlatSVGIcon calendar() {
        return svg("calendar", 30);
    }

    /** 앱 정보의 흰 필름 아이콘(34). 앰버 칸 위에 올린다. */
    public static FlatSVGIcon appIcon() {
        return svg("app-icon", 34);
    }

    /** S02: TMDB 자동 입력 안내(14). */
    public static FlatSVGIcon infoAccent() {
        return svg("info-accent", 14);
    }

    /** S02 수정 모드 안내(14). */
    public static FlatSVGIcon infoGray() {
        return svg("info-gray", 14);
    }

    /** 입력 오류 요약 띠(15). */
    public static FlatSVGIcon errorSmall() {
        return svg("error-small", 15);
    }

    /** TMDB 네트워크 오류(16). */
    public static FlatSVGIcon wifiOff() {
        return svg("wifi-off", 16);
    }

    public static FlatSVGIcon refresh() {
        return svg("refresh", 13);
    }

    /** 포스터 다운로드 실패(14). */
    public static FlatSVGIcon imageWarning() {
        return svg("image-warning", 14);
    }

    /** 관람일 칸의 달력(15). */
    public static FlatSVGIcon calendarField() {
        return svg("calendar-field", 15);
    }

    /** TMDB 공식 로고(Primary short). 원본 비율 190:82. */
    public static FlatSVGIcon tmdbLogo(int width) {
        return new FlatSVGIcon(DIR + "tmdb-logo.svg", width, Math.round(width * 81.52f / 190.24f));
    }
}
