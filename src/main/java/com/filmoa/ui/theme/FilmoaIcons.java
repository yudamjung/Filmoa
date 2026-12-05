package com.filmoa.ui.theme;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import java.awt.Color;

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

    public static FlatSVGIcon plusDark() {
        FlatSVGIcon icon = plus();
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> FilmoaColors.TEXT_PRIMARY));
        return icon;
    }

    public static FlatSVGIcon filter() {
        return svg("filter", 13);
    }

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

    public static FlatSVGIcon film() {
        return svg("film", 22);
    }

    public static FlatSVGIcon emptyFilm() {
        return svg("empty-film", 30);
    }

    public static FlatSVGIcon emptySearch() {
        return svg("empty-search", 30);
    }

    public static FlatSVGIcon starHalf(int size) {
        return svg("star-half", size);
    }

    public static FlatSVGIcon starEmpty(int size) {
        return svg("star-empty", size);
    }

    public static FlatSVGIcon warningDanger() {
        return svg("warning-danger", 22);
    }

    public static FlatSVGIcon warningYellow() {
        return svg("warning-yellow", 22);
    }

    public static FlatSVGIcon calendar() {
        return svg("calendar", 30);
    }

    public static FlatSVGIcon appIcon() {
        return svg("app-icon", 34);
    }

    public static FlatSVGIcon infoAccent() {
        return svg("info-accent", 14);
    }

    public static FlatSVGIcon infoGray() {
        return svg("info-gray", 14);
    }

    public static FlatSVGIcon errorSmall() {
        return svg("error-small", 15);
    }

    public static FlatSVGIcon wifiOff() {
        return svg("wifi-off", 16);
    }

    public static FlatSVGIcon refresh() {
        return svg("refresh", 13);
    }

    public static FlatSVGIcon imageWarning() {
        return svg("image-warning", 14);
    }

    public static FlatSVGIcon calendarField() {
        return svg("calendar-field", 15);
    }

    public static FlatSVGIcon tmdbLogo(int width) {
        return new FlatSVGIcon(DIR + "tmdb-logo.svg", width, Math.round(width * 81.52f / 190.24f));
    }
}
