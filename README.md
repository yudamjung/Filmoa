<h1 align="center">Filmoa</h1>

<p align="center">
  <img src="docs/images/filmoa-cover.png" alt="Filmoa — 플랫폼별 관람과 감상을 한곳에 모으고, 재관람까지 기록하는 Java 데스크톱 앱" width="100%">
</p>

<p align="center">
  <b>내가 본 영화, 나만의 필모그래피</b><br>
  플랫폼별 관람과 감상을 한곳에 모으고, 재관람까지 기록하는 Java Swing 데스크톱 앱입니다.
</p>

- **플랫폼 통합 기록**: 넷플릭스, 극장, 왓챠 등 어디서 봤는지 함께 남깁니다.
- **작품별 감상 저장**: 한 작품에 관람을 여러 번 기록하고, 회차마다 별점·한줄평·리뷰를 따로 둡니다.
- **연도별 통계**: 관람 달력(잔디), 베스트 3, 장르·플랫폼 분포를 보여 줍니다.

## 기술 스택

<p>
  <img src="https://img.shields.io/badge/Java_25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 25">
  <img src="https://img.shields.io/badge/Swing_+_FlatLaf-2C2C2E?style=for-the-badge&logoColor=white" alt="Swing + FlatLaf">
  <img src="https://img.shields.io/badge/MySQL_8-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8">
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle">
  <img src="https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white" alt="JUnit 5">
</p>
<p>
  <img src="https://img.shields.io/badge/TMDB_API-01B4E4?style=for-the-badge&logo=themoviedatabase&logoColor=white" alt="TMDB API">
  <img src="https://img.shields.io/badge/Figma-F24E1E?style=for-the-badge&logo=figma&logoColor=white" alt="Figma">
  <img src="https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub">
</p>

| 분야 | 사용한 것 |
| --- | --- |
| 언어·UI | Java 25, Swing, FlatLaf 3.8 (SVG 아이콘: flatlaf-extras) |
| 데이터 | MySQL 8, JDBC (mysql-connector-j 8.4.0) |
| 외부 API | TMDB 영화 검색·포스터, Jackson(JSON 파싱) |
| 빌드·테스트 | Gradle 래퍼, JUnit 5 |
| 디자인·협업 | Figma, GitHub |

## 시작하기

JDK 25가 필요합니다. Gradle은 래퍼(`./gradlew`)를 쓰므로 따로 설치하지 않아도 됩니다.

```bash
git clone https://github.com/yudamjung/JAVA_Final_Project.git
cd JAVA_Final_Project
cp .env.example .env   # TMDB 키·DB 접속 정보 채우기 (아래 "키·접속 정보 넣기")
./gradlew run
```

`.env`가 없어도 실행됩니다. DB 설정이 없으면 빈 메모리 저장소로 시작하고, 기록은 앱을 끄면 사라집니다. TMDB 키가 없으면 검색 없이 직접 입력합니다.

```bash
./gradlew run                               # 실행
./gradlew run --args="--simulate-db-error"  # DB 연결 실패 팝업(P9) 확인
./gradlew test                              # 단위 테스트
./gradlew build                             # 컴파일 + 테스트
```

### MySQL 연결

1. `sql/schema.sql`을 실행해 `filmoa` DB와 테이블을 만듭니다.
2. `.env`에 `FILMOA_DB_URL`, `FILMOA_DB_USER`, `FILMOA_DB_PASSWORD`를 적습니다.

### 데모 데이터

작품 12편(관람 기록 16건)이 `sql/demo.sql`에 있습니다. 직접 쓰는 `filmoa` DB와 섞이지 않도록 `filmoa_demo` DB에 넣습니다.

```bash
sh sql/setup-demo.sh    # 처음 한 번. MySQL root 비밀번호를 묻습니다
FILMOA_DB_URL='jdbc:mysql://localhost:3306/filmoa_demo?serverTimezone=Asia/Seoul' ./gradlew run
```

- 계정과 비밀번호는 `.env` 값을 씁니다. 계정이 없으면 만들고, `.env`에 비밀번호가 비어 있으면 새로 정해서 `.env`에 적습니다.
- 데모를 처음 상태로 되돌리려면 MySQL에서 `DROP DATABASE filmoa_demo;` 후 스크립트를 다시 실행합니다.

### 키·접속 정보 넣기

TMDB API 키와 MySQL 접속 정보는 프로젝트 루트의 `.env` 파일에 넣습니다. `.env`는 git에 올라가지 않습니다.

| 이름 | 내용 |
| --- | --- |
| `TMDB_API_KEY` | TMDB API 키(v3) 또는 읽기 토큰(v4). themoviedb.org/settings/api에서 발급 |
| `TMDB_LANGUAGE` | 검색 결과 언어(기본 `ko-KR`) |
| `FILMOA_DB_URL` | 예: `jdbc:mysql://localhost:3306/filmoa?serverTimezone=Asia/Seoul` |
| `FILMOA_DB_USER` / `FILMOA_DB_PASSWORD` | MySQL 계정 |

같은 이름의 환경 변수가 있으면 그 값이 우선합니다. 코드에서는 `AppConfig`로 읽습니다. 키 값을 `.env.example`이나 코드에 적지 마세요.

## 파일 구조

`src/main`은 앱 코드, `src/test`는 같은 패키지 구조로 짝지은 테스트입니다.

```
JAVA_Final_Project
├── sql/
│   ├── schema.sql          DB·테이블 만들기 (movie, viewing, genre, movie_genre)
│   ├── demo.sql            데모 데이터
│   └── setup-demo.sh       데모 DB(filmoa_demo) 준비 스크립트
├── src/main/java/com/filmoa
│   ├── App.java            실행 진입점: 설정 읽기, 테마, 저장소 선택
│   ├── config/             AppConfig (.env·환경 변수 읽기)
│   ├── model/              Movie, Viewing, Platform, MovieQuery(검색·필터·정렬),
│   │                       StatsQuery(연도별 통계), RecordValidator(입력 검증)
│   ├── data/               MovieRepository(인터페이스), JdbcMovieRepository(MySQL),
│   │                       SampleMovieRepository(DB 설정이 없을 때 메모리 저장소)
│   ├── tmdb/               TmdbClient(영화 검색), PosterLoader(포스터 비동기 로딩·캐시)
│   └── ui/
│       ├── main/           MainFrame(메뉴·상단 바), 내 영화(S01), 통계(S04), 앱 정보(S05)
│       ├── form/           기록 추가·관람 추가/수정·작품 정보 수정(S02)
│       ├── detail/         작품 상세(S03)
│       ├── stats/          관람 달력(잔디), 막대그래프
│       ├── component/      버튼·칩·별점·포스터 등 공용 컴포넌트, 팝업(P1~P9)
│       └── theme/          Figma 디자인 토큰(색·글꼴·아이콘), 라이트/다크 테마
├── src/main/resources/com/filmoa
│   ├── icons/              Figma에서 내보낸 SVG 아이콘, TMDB 공식 로고(출처 표기용)
│   └── fonts/              Pretendard (SIL OFL 1.1)
└── src/test/java/com/filmoa  JUnit 5 테스트 (src/main과 같은 패키지 구조)
```

## 동작 방식

- `.env`에 DB 접속 정보가 있으면 MySQL(`JdbcMovieRepository`)을, 없으면 메모리 저장소를 씁니다. 화면은 `MovieRepository` 인터페이스만 사용합니다.
- 여러 테이블에 쓰는 저장(새 작품 저장, 작품 정보 수정)은 한 트랜잭션으로 묶고, 실패하면 rollback합니다. 모든 SQL은 `PreparedStatement`로 값을 넣습니다.
- 앱을 시작할 때 DB에 연결하지 못하면 안내 팝업을 띄우고 종료합니다. 실행 중 저장·삭제에 실패하면 실패 팝업을 띄우고 입력값을 그대로 둡니다.
- '파일 직접 고르기'로 넣은 포스터는 이 컴퓨터의 파일 경로로 저장합니다. 원본 파일을 옮기거나 지우면 포스터 자리 색으로 보입니다.

나중에 할 수 있는 개선:

- DB 조회를 `SwingWorker`로 옮겨 DB가 느릴 때도 화면이 멈추지 않게 하기
- 기록이 많아지면 검색·필터·통계 계산을 SQL 쿼리로 옮기기
- 받은 TMDB 포스터를 디스크에 캐시해 오프라인에서도 보이게 하기
- 티켓으로 저장(F13)

## 팀원

<table>
  <tr>
    <td align="center" width="180">
      <a href="https://github.com/yudamjung"><img src="https://github.com/yudamjung.png" width="100" alt="정유담"><br><b>정유담</b></a><br>
      <sub>@yudamjung</sub>
    </td>
    <td align="center" width="180">
      <a href="https://github.com/nijoesmai"><img src="https://github.com/nijoesmai.png" width="100" alt="전서진"><br><b>전서진</b></a><br>
      <sub>@nijoesmai</sub>
    </td>
  </tr>
  <tr>
    <td align="center"><sub>Figma 디자인 · 내 영화 · 작품 상세<br>통계 · 앱 정보 · 팝업 · 다크 모드</sub></td>
    <td align="center"><sub>기록 추가·수정 화면 · MySQL 연동</sub></td>
  </tr>
</table>

## 출처

영화 정보와 포스터는 [TMDB](https://www.themoviedb.org)에서 제공받습니다. This product uses the TMDB API but is not endorsed or certified by TMDB.
