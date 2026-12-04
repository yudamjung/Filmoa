package com.filmoa.tmdb;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** TMDB 영화 장르 19개(ID → 이름). sql/schema.sql의 genre 표와 같은 이름이라 그대로 저장할 수 있다. */
public final class TmdbGenres {

    private static final Map<Integer, String> NAMES = Map.ofEntries(
            Map.entry(28, "액션"), Map.entry(12, "모험"), Map.entry(16, "애니메이션"), Map.entry(35, "코미디"),
            Map.entry(80, "범죄"), Map.entry(99, "다큐멘터리"), Map.entry(18, "드라마"), Map.entry(10751, "가족"),
            Map.entry(14, "판타지"), Map.entry(36, "역사"), Map.entry(27, "공포"), Map.entry(10402, "음악"),
            Map.entry(9648, "미스터리"), Map.entry(10749, "로맨스"), Map.entry(878, "SF"), Map.entry(10770, "TV 영화"),
            Map.entry(53, "스릴러"), Map.entry(10752, "전쟁"), Map.entry(37, "서부"));

    private TmdbGenres() {
    }

    /** 모르는 ID는 뺀다. */
    public static List<String> names(List<Integer> ids) {
        return ids.stream().map(NAMES::get).filter(Objects::nonNull).toList();
    }
}
