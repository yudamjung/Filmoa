-- Filmoa DB
-- filmoa DB가 이미 있으면 첫 줄에서 오류가 나고 멈춘다. 기존 데이터는 지우지 않는다.
CREATE DATABASE filmoa DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE filmoa;

-- 작품(영화) 1편 = 1줄
CREATE TABLE movie (
  id           INT          NOT NULL AUTO_INCREMENT,
  title        VARCHAR(100) NOT NULL,                 -- 앞뒤 공백 제거된 제목
  release_year SMALLINT     NULL,                     -- 1900~올해, 모르면 NULL
  poster_path  VARCHAR(255) NULL,                     -- TMDB 경로(/abc.jpg) 또는 직접 고른 파일 이름
  tmdb_id      INT          NULL,                     -- 직접 입력한 작품은 NULL
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_movie_tmdb (tmdb_id)
);

-- 관람 1번 = 1줄
CREATE TABLE viewing (
  id         INT          NOT NULL AUTO_INCREMENT,
  movie_id   INT          NOT NULL,
  watched_on DATE         NOT NULL,
  platform   VARCHAR(20)  NOT NULL,                   -- Platform enum 이름
  rating     TINYINT      NULL,                       -- 별점 x 2 (0.5점 -> 1, 5.0점 -> 10), 없으면 NULL
  one_liner  VARCHAR(100) NULL,
  review     TEXT         NULL,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_viewing_movie_date (movie_id, watched_on),
  CONSTRAINT fk_viewing_movie FOREIGN KEY (movie_id) REFERENCES movie (id) ON DELETE CASCADE,
  CONSTRAINT ck_viewing_rating CHECK (rating BETWEEN 1 AND 10),
  CONSTRAINT ck_viewing_platform CHECK (platform IN
    ('NETFLIX','DISNEY_PLUS','APPLE_TV_PLUS','TVING','COUPANG_PLAY','WAVVE','WATCHA','THEATER','TV','ETC'))
);

-- 장르 19개. id = TMDB 장르 ID
CREATE TABLE genre (
  id         INT         NOT NULL,
  name       VARCHAR(20) NOT NULL,
  sort_order TINYINT     NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_genre_name (name)
);

-- 작품 <-> 장르 연결
CREATE TABLE movie_genre (
  movie_id INT NOT NULL,
  genre_id INT NOT NULL,
  PRIMARY KEY (movie_id, genre_id),
  CONSTRAINT fk_mg_movie FOREIGN KEY (movie_id) REFERENCES movie (id) ON DELETE CASCADE,
  CONSTRAINT fk_mg_genre FOREIGN KEY (genre_id) REFERENCES genre (id)
);

INSERT INTO genre (id, name, sort_order) VALUES
  (28,    '액션',       1),
  (12,    '모험',       2),
  (16,    '애니메이션', 3),
  (35,    '코미디',     4),
  (80,    '범죄',       5),
  (99,    '다큐멘터리', 6),
  (18,    '드라마',     7),
  (10751, '가족',       8),
  (14,    '판타지',     9),
  (36,    '역사',       10),
  (27,    '공포',       11),
  (10402, '음악',       12),
  (9648,  '미스터리',   13),
  (10749, '로맨스',     14),
  (878,   'SF',         15),
  (10770, 'TV 영화',    16),
  (53,    '스릴러',     17),
  (10752, '전쟁',       18),
  (37,    '서부',       19);
