#!/bin/sh
# 데모용 DB(filmoa_demo)를 만들고 sql/demo.sql을 넣는다. 직접 쓰는 filmoa DB는 건드리지 않는다.
# .env의 DB 계정이 없으면 만들고, 비밀번호가 비어 있으면 새로 정해 .env에 적는다.
set -eu
cd "$(dirname "$0")"
ENV_FILE=../.env
MYSQL=${MYSQL:-$(command -v mysql || echo /usr/local/mysql/bin/mysql)}

[ -f "$ENV_FILE" ] || { echo ".env가 없어요. 프로젝트 폴더에서 cp .env.example .env 를 먼저 실행하세요."; exit 1; }
[ -x "$MYSQL" ] || { echo "mysql 명령을 찾지 못했어요. MYSQL=/mysql/경로 sh sql/setup-demo.sh 처럼 알려 주세요."; exit 1; }

env_value() {
  sed -n "s/^$1=//p" "$ENV_FILE" | tail -n 1 | sed -e "s/^'\(.*\)'\$/\1/" -e 's/^"\(.*\)"$/\1/'
}

DB_USER=$(env_value FILMOA_DB_USER)
DB_USER=${DB_USER:-filmoa}
case "$DB_USER" in
  *[!A-Za-z0-9_]*) echo ".env의 FILMOA_DB_USER는 영문·숫자·밑줄만 쓸 수 있어요."; exit 1 ;;
esac

valid_password() {
  [ ${#1} -ge 8 ] || return 1
  case "$1" in *[\'\"\\[:space:]]*) return 1 ;; esac
}

PW=$(env_value FILMOA_DB_PASSWORD)
if [ -z "$PW" ]; then
  echo ".env에 DB 비밀번호가 없어서 새로 정합니다. ($DB_USER 계정용, 8자 이상, 공백·따옴표·역슬래시 제외)"
  while :; do
    printf "비밀번호(입력해도 화면에 안 보여요): "
    stty -echo 2>/dev/null || true
    IFS= read -r PW || PW=
    stty echo 2>/dev/null || true
    echo
    valid_password "$PW" && break
    echo "→ 8자 이상, 공백·따옴표·역슬래시 없이 다시 입력하세요."
  done
  TMP=$(mktemp "$ENV_FILE.XXXXXX")
  trap 'rm -f "$TMP"' EXIT
  PW="$PW" awk '/^FILMOA_DB_PASSWORD=/ { print "FILMOA_DB_PASSWORD=" ENVIRON["PW"]; done = 1; next }
                { print }
                END { if (!done) print "FILMOA_DB_PASSWORD=" ENVIRON["PW"] }' "$ENV_FILE" > "$TMP"
  cat "$TMP" > "$ENV_FILE"
  echo ".env에 비밀번호를 적었어요."
elif ! valid_password "$PW"; then
  echo ".env의 FILMOA_DB_PASSWORD는 8자 이상이고 공백·따옴표·역슬래시가 없어야 해요."
  exit 1
fi

SCHEMA=$(sed -e 's/^CREATE DATABASE filmoa /CREATE DATABASE filmoa_demo /' -e 's/^USE filmoa;/USE filmoa_demo;/' schema.sql)
case "$SCHEMA" in
  *"CREATE DATABASE filmoa_demo "*"USE filmoa_demo;"*) ;;
  *) echo "schema.sql의 DB 이름을 filmoa_demo로 바꾸지 못했어요. 스크립트의 sed 부분을 schema.sql에 맞게 고쳐 주세요."; exit 1 ;;
esac

echo "MySQL root 비밀번호를 묻습니다."
if ! {
  echo "CREATE USER IF NOT EXISTS '$DB_USER'@'localhost' IDENTIFIED BY '$PW';"
  echo "ALTER USER '$DB_USER'@'localhost' IDENTIFIED BY '$PW';"
  echo "GRANT ALL PRIVILEGES ON filmoa.* TO '$DB_USER'@'localhost';"
  echo "GRANT ALL PRIVILEGES ON filmoa_demo.* TO '$DB_USER'@'localhost';"
  printf '%s\n' "$SCHEMA"
  cat demo.sql
} | "$MYSQL" --default-character-set=utf8mb4 -u root -p; then
  echo
  echo "실패했어요. 확인할 것:"
  echo "- MySQL 서버가 실행 중인지, root 비밀번호가 맞는지"
  echo "- 'database exists' 오류라면 데모가 이미 있는 거예요. 처음 상태로 되돌리려면 MySQL에서 DROP DATABASE filmoa_demo; 후 다시 실행하세요."
  exit 1
fi
echo "filmoa_demo 준비 완료"
