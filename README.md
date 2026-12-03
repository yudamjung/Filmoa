# Filmoa

내가 본 영화, 나만의 필모그래피. Java Swing(FlatLaf) 데스크톱 앱입니다.
포스터는 TMDB에서 받아오고, 기록은 MySQL에 저장합니다(백엔드 연동 예정).

## 시작하기

```bash
git clone https://github.com/yudamjung/JAVA_Final_Project.git
cd JAVA_Final_Project
cp .env.example .env   # TMDB 키 등 값 채우기 (아래 "키·접속 정보 넣기" 참고)
./gradlew run
```

`.env`가 없거나 TMDB 키가 비어 있어도 실행됩니다. 이때 샘플 영화 포스터는 색 칸으로 보입니다.

## 실행

JDK 25가 필요합니다. Gradle은 래퍼(`./gradlew`)를 쓰므로 따로 설치하지 않아도 됩니다.

```bash
./gradlew run                     # 샘플 데이터 12편으로 실행
./gradlew run --args="--empty"    # 첫 실행(기록 0편) 화면으로 실행
./gradlew run --args="--simulate-db-error"  # DB 연결 실패 팝업(P9) 확인
./gradlew test                    # 단위 테스트
./gradlew build                   # 컴파일 + 테스트
```

## 구조

```
src/main/java/com/filmoa
├── App.java                 실행 진입점, FlatLaf 테마 설정
├── model/                   Movie, Viewing(관람 한 건), Platform, SortOrder, MovieFilter,
│                            MovieQuery(검색·필터·정렬), StatsQuery(연도별 통계)
├── data/                    MovieRepository(인터페이스), SampleMovieRepository(화면 확인용), DataAccessException
├── tmdb/                    TmdbClient(영화 검색), PosterLoader(포스터 이미지 비동기 로딩·캐시),
│                            SamplePosterResolver(샘플 영화의 실제 포스터와 장르를 TMDB에서 찾아 붙임)
└── ui
    ├── theme/               Figma 디자인 시스템 토큰(색·글꼴·아이콘)
    ├── component/           Button, Chip, SegmentedControl, SearchField, MovieCard, PosterView, StarRating,
    │                        Tag, TextBlock, EmptyStatePanel, Popups(P1~P9 확인·안내 팝업) …
    ├── main/                MainFrame(메뉴 바·상단 바), MyMoviesPanel(S01), StatsPanel(S04), AboutDialog(S05)
    ├── detail/              MovieDetailDialog(S03 작품 상세)
    ├── stats/               HeatmapPanel(관람 달력), BarChartPanel
    └── MovieActions.java    여러 화면이 함께 쓰는 작품 삭제 흐름(P4 → P8)
src/main/resources/com/filmoa
├── icons/                   Figma에서 내보낸 SVG 아이콘
│                            tmdb-logo.svg는 TMDB 공식 로고(출처 표기용, themoviedb.org/about/logos-attribution)
└── fonts/                   Pretendard (SIL OFL 1.1, OFL.txt 참고)
```

## 백엔드 연동

연동이 필요한 곳에는 `TODO(MySQL)`, `TODO(TMDB)`, `TODO(S02 …)`처럼 주석을 달아 두었습니다.

```bash
grep -rn "TODO(" src/main/java
```

## 키·접속 정보 넣기

TMDB API 키와 MySQL 접속 정보는 프로젝트 루트의 `.env` 파일에 넣습니다. `.env`는 git에 올라가지 않습니다.

```bash
cp .env.example .env   # 그다음 .env를 열어 값을 채웁니다
```

| 이름                                      | 내용                                                                |
| --------------------------------------- | ----------------------------------------------------------------- |
| `TMDB_API_KEY`                          | TMDB API 키(v3) 또는 읽기 토큰(v4). themoviedb.org/settings/api에서 발급     |
| `TMDB_LANGUAGE`                         | 검색 결과 언어(기본 `ko-KR`)                                              |
| `FILMOA_DB_URL`                         | 예: `jdbc:mysql://localhost:3306/filmoa?serverTimezone=Asia/Seoul` |
| `FILMOA_DB_USER` / `FILMOA_DB_PASSWORD` | MySQL 계정                                                          |

같은 이름의 환경 변수가 있으면 그 값이 우선합니다. 코드에서는 `AppConfig`로 읽습니다.
키 값을 `.env.example`이나 코드에 적지 마세요.
