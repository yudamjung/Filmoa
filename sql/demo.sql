-- Filmoa 데모 데이터: 작품 12편, 관람 기록 16건
-- 직접 쓰는 filmoa DB가 아니라 데모용 DB에 넣습니다. sql/setup-demo.sh가 filmoa_demo를 만들고 실행합니다.
-- 비어 있는 DB에만 들어갑니다. 이미 기록이 있으면 ID가 겹쳐 오류가 나고 아무것도 저장되지 않습니다.
-- 포스터 경로와 TMDB ID는 TMDB 검색 결과입니다. '우리들'은 '포스터 없음' 화면 확인용으로 비워 둡니다.
SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO movie (id, title, release_year, poster_path, tmdb_id) VALUES
  (1, '인셉션', 2010, '/atSxEGstxXRoSKDQFBgqQ5lpGSt.jpg', 27205),
  (2, '퍼펙트 데이즈', 2023, '/tD5njVBxiDBEPmBiPOSnmP6AmNt.jpg', 976893),
  (3, '듄: 파트 2', 2024, '/8AsDR2o5AC3V8Jmj6JH6cpta7dz.jpg', 693134),
  (4, '패스트 라이브즈', 2023, '/5igEts2tRTgUd2gz0uuldAx0tcD.jpg', 666277),
  (5, '헤어질 결심', 2022, '/rXEJ28XDQsogIGqwVEgwM2oDdpl.jpg', 705996),
  (6, '파묘', 2024, '/tw0i3kkmOTjDjGFZTLHKhoeXVvA.jpg', 838209),
  (7, '애프터썬', 2022, '/8xDGgGqpemdgtKlCVM5E1KkLJb3.jpg', 965150),
  (8, '오펜하이머', 2023, '/jpD6z9fgNe7OqsHoDeAWQWoULde.jpg', 872585),
  (9, '우리들', 2016, NULL, 384748),
  (10, '서울의 봄', 2023, '/ukVVnY9ovwl78WE5KndcpA6SnAm.jpg', 919207),
  (11, '괴물', 2023, '/7KEoTrMxLQILdhdcoQ2JGh8dilX.jpg', 1050035),
  (12, '존 윅 4', 2023, '/h3LsdSBzhRnBebz4BTpAhh63PD3.jpg', 603692);

INSERT INTO movie_genre (movie_id, genre_id) VALUES
  (1, 28),
  (1, 878),
  (2, 18),
  (3, 878),
  (3, 12),
  (4, 10749),
  (4, 18),
  (5, 9648),
  (5, 10749),
  (6, 27),
  (6, 9648),
  (7, 18),
  (8, 18),
  (8, 36),
  (9, 18),
  (9, 10751),
  (10, 18),
  (10, 36),
  (11, 18),
  (11, 9648),
  (12, 28),
  (12, 53);

-- rating = 별점 x 2
INSERT INTO viewing (id, movie_id, watched_on, platform, rating, one_liner, review) VALUES
  (1, 1, '2026-11-20', 'NETFLIX', 7, '두 번째라 결말보다 과정이 보였다', '처음 봤을 때는 마지막 장면의 팽이만 기억에 남았다.\n다시 보니 코브가 결국 무엇을 내려놓았는지가 더 크게 다가왔다.\n\n긴장감은 처음보다 덜했지만, 그만큼 인물의 선택이 선명해졌다.'),
  (2, 1, '2025-08-14', 'THEATER', 9, '꿈속의 꿈, 극장에서 봐야 하는 영화', 'IMAX 화면 가득 접히는 도시 장면에서 숨을 멈췄다.\n규칙을 이해하느라 정신없었지만, 끝나고 나서 한참을 자리에서 못 일어났다.'),
  (3, 2, '2026-09-14', 'NETFLIX', NULL, NULL, NULL),
  (4, 3, '2026-05-03', 'THEATER', 8, '사막의 소리가 몸으로 느껴졌다', NULL),
  (5, 4, '2026-03-22', 'NETFLIX', 9, '인연이라는 말이 이렇게 조용할 수 있다니', NULL),
  (6, 5, '2026-02-10', 'NETFLIX', 10, '세 번째에야 대사가 하나씩 들렸다', NULL),
  (7, 5, '2026-01-03', 'NETFLIX', 9, NULL, NULL),
  (8, 5, '2023-03-01', 'NETFLIX', 9, NULL, NULL),
  (9, 6, '2026-01-15', 'THEATER', 7, NULL, NULL),
  (10, 7, '2025-12-27', 'NETFLIX', 10, '기억은 캠코더 화질처럼 흐릿하고 따뜻하다', NULL),
  (11, 8, '2025-10-02', 'COUPANG_PLAY', 9, NULL, NULL),
  (12, 9, '2025-06-18', 'WATCHA', NULL, NULL, NULL),
  (13, 10, '2025-04-05', 'TVING', 8, NULL, NULL),
  (14, 10, '2023-12-01', 'THEATER', 9, NULL, NULL),
  (15, 11, '2025-02-21', 'TVING', 9, NULL, NULL),
  (16, 12, '2025-01-09', 'DISNEY_PLUS', 6, NULL, NULL);

COMMIT;
