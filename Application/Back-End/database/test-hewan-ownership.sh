#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  printf 'Usage: %s ADMIN_DEFAULTS_FILE\n' "$0" >&2
  exit 2
fi

admin_cnf="$1"
script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)"
migration="$script_dir/migrate-hewan-ownership.sh"
schema="ternakku_ownership_test_$$"

mysql_admin=(mysql --defaults-file="$admin_cnf" --no-login-paths --batch --skip-column-names)

cleanup() {
  "${mysql_admin[@]}" --execute="DROP DATABASE IF EXISTS \`$schema\`;" >/dev/null 2>&1 || true
}
trap cleanup EXIT

scalar() {
  "${mysql_admin[@]}" "$schema" --execute="$1" | tr -d '\r'
}

assert_eq() {
  local expected="$1"
  local actual="$2"
  local label="$3"
  if [[ "$expected" != "$actual" ]]; then
    printf 'FAIL %s: expected [%s], got [%s]\n' "$label" "$expected" "$actual" >&2
    exit 1
  fi
  printf 'PASS %s\n' "$label"
}

assert_fails() {
  local label="$1"
  shift
  if "$@" >/dev/null 2>&1; then
    printf 'FAIL %s: command unexpectedly succeeded\n' "$label" >&2
    exit 1
  fi
  printf 'PASS %s\n' "$label"
}

run_migration() {
  "$migration" --defaults-file="$admin_cnf" --database="$schema" "$@"
}

create_accounts_table() {
  "${mysql_admin[@]}" "$schema" --execute="CREATE TABLE Accounts (
    id CHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    createdAt DATETIME NOT NULL,
    updatedAt DATETIME NOT NULL,
    PRIMARY KEY (id)
  ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"
}

account_a="11111111-1111-4111-8111-111111111111"
account_a2="aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa"
account_b="22222222-2222-4222-8222-222222222222"

printf '\n== Fresh schema ==\n'
"${mysql_admin[@]}" --execute="CREATE DATABASE \`$schema\` CHARACTER SET utf8mb4;"
create_accounts_table
"${mysql_admin[@]}" "$schema" --execute="INSERT INTO Accounts VALUES
  ('$account_a', 'owner-a', 'hash', 'a@example.test', NOW(), NOW()),
  ('$account_b', 'owner-b', 'hash', 'b@example.test', NOW(), NOW());"

run_migration
assert_eq "NO" "$(scalar "SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND COLUMN_NAME='account_id';")" "fresh account_id is NOT NULL"
assert_eq 'RESTRICT\tCASCADE' "$(scalar "SELECT CONCAT(DELETE_RULE, '\t', UPDATE_RULE) FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND REFERENCED_TABLE_NAME='Accounts';")" "fresh foreign key is RESTRICT/CASCADE"
assert_eq "1" "$(scalar "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND INDEX_NAME='idx_Hewans_account_id';")" "fresh owner index exists"

"${mysql_admin[@]}" "$schema" --execute="INSERT INTO Hewans (account_id, nama, jenis, harga, createdAt, updatedAt)
  VALUES ('$account_a', 'Sapi A', 'Sapi', 1000, NOW(), NOW());"
assert_eq "1" "$(scalar "SELECT COUNT(*) FROM Hewans WHERE account_id='$account_a';")" "fresh owner insert accepted"

assert_fails "unknown owner rejected" "${mysql_admin[@]}" "$schema" --execute="INSERT INTO Hewans (account_id, nama, jenis, harga, createdAt, updatedAt)
  VALUES ('33333333-3333-4333-8333-333333333333', 'Sapi X', 'Sapi', 1000, NOW(), NOW());"
assert_fails "account delete restricted" "${mysql_admin[@]}" "$schema" --execute="DELETE FROM Accounts WHERE id='$account_a';"

"${mysql_admin[@]}" "$schema" --execute="UPDATE Accounts SET id='$account_a2' WHERE id='$account_a';"
assert_eq "1" "$(scalar "SELECT COUNT(*) FROM Hewans WHERE account_id='$account_a2';")" "account id update cascades"

printf '\n== Existing schema with legacy rows ==\n'
"${mysql_admin[@]}" --execute="DROP DATABASE \`$schema\`; CREATE DATABASE \`$schema\` CHARACTER SET utf8mb4;"
create_accounts_table
"${mysql_admin[@]}" "$schema" --execute="INSERT INTO Accounts VALUES
  ('$account_a', 'owner-a', 'hash', 'a@example.test', NOW(), NOW()),
  ('$account_b', 'owner-b', 'hash', 'b@example.test', NOW(), NOW());
CREATE TABLE Hewans (
  id INT NOT NULL AUTO_INCREMENT,
  nama VARCHAR(255) NOT NULL,
  jenis VARCHAR(255) NOT NULL,
  tanggal_lahir DATE DEFAULT NULL,
  harga INT NOT NULL,
  status ENUM('tersedia','terjual') DEFAULT 'tersedia',
  createdAt DATETIME NOT NULL,
  updatedAt DATETIME NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO Hewans (id, nama, jenis, harga, createdAt, updatedAt) VALUES
  (1, 'Sapi lama A', 'Sapi', 1000, NOW(), NOW()),
  (2, 'Sapi tanpa bukti', 'Sapi', 2000, NOW(), NOW());"

run_migration --backfill="1=$account_a"
assert_eq "$account_a" "$(scalar "SELECT account_id FROM Hewans WHERE id=1;")" "provable legacy row backfilled"
assert_eq "" "$(scalar "SELECT COALESCE(account_id, '') FROM Hewans WHERE id=2;")" "unproven legacy row stays NULL"
assert_eq "YES" "$(scalar "SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND COLUMN_NAME='account_id';")" "existing schema stays nullable while NULL remains"
assert_eq "1" "$(scalar "SELECT COUNT(*) FROM Hewans WHERE account_id IS NULL;")" "NULL count reported"

assert_fails "finalize refuses while NULL remains" "$migration" --defaults-file="$admin_cnf" --database="$schema" --finalize

run_migration --backfill="2=$account_b" --finalize
assert_eq "NO" "$(scalar "SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND COLUMN_NAME='account_id';")" "finalize enforces NOT NULL"
assert_eq "2" "$(scalar "SELECT COUNT(*) FROM Hewans WHERE account_id IS NOT NULL;")" "both legacy rows owned"

run_migration --backfill="1=$account_a"
assert_eq "NO" "$(scalar "SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND COLUMN_NAME='account_id';")" "rerun is idempotent"
assert_fails "account B delete restricted" "${mysql_admin[@]}" "$schema" --execute="DELETE FROM Accounts WHERE id='$account_b';"

printf '\nAll ownership migration checks passed.\n'
