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

`.env`가 없어도 실행됩니다. DB 설정이 없으면 빈 상태로 시작하고 기록은 앱을 끄면 사라집니다. TMDB 키가 없으면 검색 없이 직접 입력합니다.

## 실행

JDK 25가 필요합니다. Gradle은 래퍼(`./gradlew`)를 쓰므로 따로 설치하지 않아도 됩니다.

```bash
./gradlew run                     # 실행
./gradlew run --args="--simulate-db-error"  # DB 연결 실패 팝업(P9) 확인
./gradlew test                    # 단위 테스트
./gradlew build                   # 컴파일 + 테스트
```

## 데모 데이터

작품 12편(관람 기록 16건)이 `sql/demo.sql`에 있습니다. 직접 쓰는 `filmoa` DB와 섞이지 않도록 `filmoa_demo` DB에 넣습니다.

```bash
sh sql/setup-demo.sh    # 처음 한 번. MySQL root 비밀번호를 묻습니다
FILMOA_DB_URL='jdbc:mysql://localhost:3306/filmoa_demo?serverTimezone=Asia/Seoul' ./gradlew run
```

- 계정과 비밀번호는 `.env` 값을 씁니다. 계정이 없으면 만들고, `.env`에 비밀번호가 비어 있으면 새로 정해서 `.env`에 적습니다.
- 데모를 처음 상태로 되돌리려면 MySQL에서 `DROP DATABASE filmoa_demo;` 후 스크립트를 다시 실행합니다.
- 첫 실행(기록 0편) 화면은 DB 설정 없이 실행하면 볼 수 있습니다.

## 구조

```
src/main/java/com/filmoa
├── App.java                 실행 진입점, FlatLaf 테마 설정
├── model/                   Movie, Viewing(관람 한 건), Platform, SortOrder, MovieFilter,
│                            MovieQuery(검색·필터·정렬), StatsQuery(연도별 통계)
├── data/                    MovieRepository(인터페이스), SampleMovieRepository(DB 설정이 없을 때 쓰는 메모리 저장소), DataAccessException
├── tmdb/                    TmdbClient(영화 검색), PosterLoader(포스터 이미지 비동기 로딩·캐시)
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

- `.env`에 DB 접속 정보가 있으면 MySQL(`JdbcMovieRepository`)을, 없으면 빈 메모리 저장소를 씁니다. 스키마는 `sql/schema.sql`에 있습니다.
- 앱을 시작할 때 DB에 연결하지 못하면 안내 팝업을 띄우고 종료합니다.
- 실행 중에 연결이 끊기면 "DB 연결이 끊겼어요" 팝업을 띄우고, 화면에는 마지막으로 불러온 기록을 그대로 둡니다. 저장·삭제에 실패하면 각각 저장 실패·삭제 실패 팝업을 띄웁니다.
- '파일 직접 고르기'로 넣은 포스터는 이 컴퓨터의 파일 경로로 저장합니다. 원본 파일을 옮기거나 지우면 포스터 자리 색으로 보입니다.

나중에 할 수 있는 개선:

- DB 조회를 `SwingWorker`로 옮겨 DB가 느릴 때도 화면이 멈추지 않게 하기
- 기록이 많아지면 검색·필터·통계 계산을 SQL 쿼리로 옮기기
- 받은 TMDB 포스터를 디스크에 캐시해 오프라인에서도 보이게 하기
- 티켓으로 저장(F13)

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
