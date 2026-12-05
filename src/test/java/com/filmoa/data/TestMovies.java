package com.filmoa.data;

import com.filmoa.model.MovieDraft;
import com.filmoa.model.Platform;
import com.filmoa.model.ViewingDraft;

import java.time.LocalDate;
import java.util.List;

/** 테스트가 기대하는 작품 12편. 작품·관람 ID가 넣은 순서대로 1부터 붙는다. */
public final class TestMovies {

    private TestMovies() {
    }

    public static SampleMovieRepository repository() {
        SampleMovieRepository repository = new SampleMovieRepository();
        fill(repository);
        return repository;
    }

    public static void fill(MovieRepository repository) {
        add(repository, new MovieDraft("인셉션", 2010, List.of("액션", "SF"), "sample", null),
                new ViewingDraft(LocalDate.parse("2026-11-20"), Platform.NETFLIX, 7, "두 번째라 결말보다 과정이 보였다", "처음 봤을 때는 마지막 장면의 팽이만 기억에 남았다.\n다시 보니 코브가 결국 무엇을 내려놓았는지가 더 크게 다가왔다.\n\n긴장감은 처음보다 덜했지만, 그만큼 인물의 선택이 선명해졌다."),
                new ViewingDraft(LocalDate.parse("2025-08-14"), Platform.THEATER, 9, "꿈속의 꿈, 극장에서 봐야 하는 영화", "IMAX 화면 가득 접히는 도시 장면에서 숨을 멈췄다.\n규칙을 이해하느라 정신없었지만, 끝나고 나서 한참을 자리에서 못 일어났다."));
        add(repository, new MovieDraft("퍼펙트 데이즈", 2023, List.of("드라마"), "sample", null),
                new ViewingDraft(LocalDate.parse("2026-09-14"), Platform.NETFLIX, null, null, null));
        add(repository, new MovieDraft("듄: 파트 2", 2024, List.of("SF", "모험"), "sample", null),
                new ViewingDraft(LocalDate.parse("2026-05-03"), Platform.THEATER, 8, "사막의 소리가 몸으로 느껴졌다", null));
        add(repository, new MovieDraft("패스트 라이브즈", 2023, List.of("로맨스", "드라마"), "sample", null),
                new ViewingDraft(LocalDate.parse("2026-03-22"), Platform.NETFLIX, 9, "인연이라는 말이 이렇게 조용할 수 있다니", null));
        add(repository, new MovieDraft("헤어질 결심", 2022, List.of("미스터리", "로맨스"), "sample", null),
                new ViewingDraft(LocalDate.parse("2026-02-10"), Platform.NETFLIX, 10, "세 번째에야 대사가 하나씩 들렸다", null),
                new ViewingDraft(LocalDate.parse("2026-01-03"), Platform.NETFLIX, 9, null, null),
                new ViewingDraft(LocalDate.parse("2023-03-01"), Platform.NETFLIX, 9, null, null));
        add(repository, new MovieDraft("파묘", 2024, List.of("공포", "미스터리"), "sample", null),
                new ViewingDraft(LocalDate.parse("2026-01-15"), Platform.THEATER, 7, null, null));
        add(repository, new MovieDraft("애프터썬", 2022, List.of("드라마"), "sample", null),
                new ViewingDraft(LocalDate.parse("2025-12-27"), Platform.NETFLIX, 10, "기억은 캠코더 화질처럼 흐릿하고 따뜻하다", null));
        add(repository, new MovieDraft("오펜하이머", 2023, List.of("드라마", "역사"), "sample", null),
                new ViewingDraft(LocalDate.parse("2025-10-02"), Platform.COUPANG_PLAY, 9, null, null));
        add(repository, new MovieDraft("우리들", 2016, List.of("드라마", "가족"), null, null),
                new ViewingDraft(LocalDate.parse("2025-06-18"), Platform.WATCHA, null, null, null));
        add(repository, new MovieDraft("서울의 봄", 2023, List.of("드라마", "역사"), "sample", null),
                new ViewingDraft(LocalDate.parse("2025-04-05"), Platform.TVING, 8, null, null),
                new ViewingDraft(LocalDate.parse("2023-12-01"), Platform.THEATER, 9, null, null));
        add(repository, new MovieDraft("괴물", 2023, List.of("드라마", "미스터리"), "sample", null),
                new ViewingDraft(LocalDate.parse("2025-02-21"), Platform.TVING, 9, null, null));
        add(repository, new MovieDraft("존 윅 4", 2023, List.of("액션", "스릴러"), "sample", null),
                new ViewingDraft(LocalDate.parse("2025-01-09"), Platform.DISNEY_PLUS, 6, null, null));
    }

    private static void add(MovieRepository repository, MovieDraft movie, ViewingDraft first, ViewingDraft... rest) {
        long id = repository.saveNew(movie, first);
        for (ViewingDraft viewing : rest) {
            repository.addViewing(id, viewing);
        }
    }
}
