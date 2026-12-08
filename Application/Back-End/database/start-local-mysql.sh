#!/usr/bin/env bash
set -euo pipefail
umask 077

if [[ $# -lt 1 || $# -gt 2 ]]; then
  printf 'Usage: %s RUNTIME_DIRECTORY [PORT]\n' "$0" >&2
  exit 2
fi

mkdir -p -- "$1"
runtime_dir="$(cd -- "$1" && pwd -P)"
state_dir="$runtime_dir/mysql"
env_file="$runtime_dir/database.env"
socket="$state_dir/mysql.sock"
admin_cnf="$state_dir/admin.cnf"
app_cnf="$state_dir/app.cnf"
provisioned=false
port="${2:-3307}"

if [[ -e "$state_dir" || -e "$env_file" ]]; then
  if [[ ! -d "$state_dir/data/mysql" || ! -f "$admin_cnf" || ! -f "$app_cnf" || ! -f "$env_file" ]]; then
    printf 'Provisioning is incomplete. Existing data were preserved.\n' >&2
    exit 1
  fi
  provisioned=true
  port="$(sed -n 's/^port=//p' "$app_cnf")"
  if [[ $# -eq 2 && "$2" != "$port" ]]; then
    printf 'This instance was provisioned on port %s. Use the same port to resume it.\n' "$port" >&2
    exit 2
  fi
fi

if [[ ! "$port" =~ ^[1-9][0-9]{3,4}$ ]] || (( port < 1024 || port > 65535 )); then
  printf 'PORT must be between 1024 and 65535.\n' >&2
  exit 2
fi

verify_app_connection() {
  mysql --defaults-file="$app_cnf" --no-login-paths --batch \
    --execute='SELECT DATABASE() AS schema_name, CURRENT_USER() AS app_account;'
}

if [[ "$provisioned" == true && -S "$socket" ]] && \
  mysql --defaults-file="$admin_cnf" --no-login-paths --socket="$socket" --execute='SELECT 1;' >/dev/null 2>&1; then
  verify_app_connection
  printf 'MySQL already running. Private backend environment: %s\n' "$env_file"
  exit 0
fi

if nc -z 127.0.0.1 "$port" 2>/dev/null; then
  printf 'Port %s is already in use.\n' "$port" >&2
  exit 1
fi

server_flags=(
  "--datadir=$state_dir/data"
  "--socket=$socket"
  "--pid-file=$state_dir/mysql.pid"
  "--log-error=$state_dir/mysql.log"
  --mysqlx=OFF
  --skip-name-resolve
)

if [[ "$provisioned" == true ]]; then
  mysqld --no-defaults "${server_flags[@]}" --daemonize --bind-address=127.0.0.1 --port="$port"
  verify_app_connection
  printf 'MySQL resumed. Private backend environment: %s\n' "$env_file"
  exit 0
fi

mkdir -m 700 "$state_dir" "$state_dir/data"
root_password="$(openssl rand -hex 24)"
app_password="$(openssl rand -hex 24)"

cat > "$admin_cnf" <<EOF
[client]
user=root
password=$root_password
protocol=SOCKET
socket=$socket
EOF

cat > "$app_cnf" <<EOF
[client]
user=ternakku_app
password=$app_password
protocol=TCP
host=127.0.0.1
port=$port
database=ternakku_dev
EOF

mysqld --no-defaults "${server_flags[@]}" --initialize-insecure
mysqld --no-defaults "${server_flags[@]}" --daemonize --skip-networking
mysql --no-defaults --no-login-paths --socket="$socket" --user=root <<SQL
CREATE DATABASE ternakku_dev CHARACTER SET utf8mb4;
CREATE USER 'ternakku_app'@'127.0.0.1' IDENTIFIED BY '$app_password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE ON ternakku_dev.* TO 'ternakku_app'@'127.0.0.1';
ALTER USER 'root'@'localhost' IDENTIFIED BY '$root_password';
SQL
mysqladmin --defaults-file="$admin_cnf" --no-login-paths shutdown

mysqld --no-defaults "${server_flags[@]}" --daemonize --bind-address=127.0.0.1 --port="$port"
verify_app_connection

cat > "$state_dir/database.env" <<EOF
DB_HOST=127.0.0.1
DB_PORT=$port
DB_NAME=ternakku_dev
DB_USER=ternakku_app
DB_PASSWORD=$app_password
EOF
mv -- "$state_dir/database.env" "$env_file"
printf 'Private backend environment: %s\n' "$env_file"
