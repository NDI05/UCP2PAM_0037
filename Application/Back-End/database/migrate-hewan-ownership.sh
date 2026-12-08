#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat >&2 <<'USAGE'
Usage:
  migrate-hewan-ownership.sh --defaults-file=FILE --database=NAME [options]

Options:
  --backfill=ID=ACCOUNT_UUID   Assign an owner only when the mapping is proven.
                               Repeatable. Never overwrites an existing owner.
  --finalize                   Change account_id to NOT NULL, but only when no
                               Hewans row is left without an owner.
  --help                       Show this message.

The migration is idempotent. It creates Hewans with account_id NOT NULL on a
fresh schema, and adds a nullable account_id to an existing schema before any
provable rows are backfilled. Rows without a verified owner stay NULL and are
not exposed by the API, deleted, or shared.
USAGE
}

defaults_file="${MYSQL_DEFAULTS_FILE:-}"
database="${MYSQL_DATABASE:-}"
finalize=false
backfills=()

for argument in "$@"; do
  case "$argument" in
    --defaults-file=*) defaults_file="${argument#*=}" ;;
    --database=*) database="${argument#*=}" ;;
    --backfill=*) backfills+=("${argument#*=}") ;;
    --finalize) finalize=true ;;
    -h|--help) usage; exit 0 ;;
    *)
      printf 'Unknown argument: %s\n' "$argument" >&2
      usage
      exit 2
      ;;
  esac
done

if [[ -z "$defaults_file" || -z "$database" ]]; then
  usage
  exit 2
fi
if [[ ! -f "$defaults_file" ]]; then
  printf 'MySQL defaults file not found: %s\n' "$defaults_file" >&2
  exit 2
fi

mysql_cmd=(mysql --defaults-file="$defaults_file" --no-login-paths --batch --skip-column-names "$database")

sql() {
  "${mysql_cmd[@]}" --execute="$1"
}

scalar() {
  sql "$1" | tr -d '\r'
}

table_exists() {
  local count
  count="$(scalar "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='$1';")"
  [[ "$count" == "1" ]]
}

column_exists() {
  local count
  count="$(scalar "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND COLUMN_NAME='account_id';")"
  [[ "$count" == "1" ]]
}

index_exists() {
  local count
  count="$(scalar "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND INDEX_NAME='idx_Hewans_account_id';")"
  [[ "$count" == "1" ]]
}

printf 'Migrating schema %s\n' "$database"

if ! table_exists Accounts; then
  printf 'Accounts table is missing. Start the backend once so Sequelize creates it, then rerun this migration.\n' >&2
  exit 1
fi

if ! table_exists Hewans; then
  printf 'Creating Hewans with a mandatory owner.\n'
  sql "CREATE TABLE Hewans (
    id INT NOT NULL AUTO_INCREMENT,
    account_id CHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    nama VARCHAR(255) NOT NULL,
    jenis VARCHAR(255) NOT NULL,
    tanggal_lahir DATE DEFAULT NULL,
    harga INT NOT NULL,
    status ENUM('tersedia','terjual') DEFAULT 'tersedia',
    createdAt DATETIME NOT NULL,
    updatedAt DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_Hewans_account_id (account_id),
    CONSTRAINT fk_Hewans_account_id FOREIGN KEY (account_id)
      REFERENCES Accounts (id) ON DELETE RESTRICT ON UPDATE CASCADE
  ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"
else
  if ! column_exists; then
    printf 'Adding nullable account_id to existing Hewans.\n'
    sql "ALTER TABLE Hewans
      ADD COLUMN account_id CHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL AFTER id;"
  else
    printf 'account_id already exists.\n'
  fi

  if ! index_exists; then
    printf 'Adding idx_Hewans_account_id.\n'
    sql "ALTER TABLE Hewans ADD INDEX idx_Hewans_account_id (account_id);"
  else
    printf 'idx_Hewans_account_id already exists.\n'
  fi

  foreign_key="$(sql "SELECT k.CONSTRAINT_NAME, r.DELETE_RULE, r.UPDATE_RULE
    FROM information_schema.KEY_COLUMN_USAGE k
    JOIN information_schema.REFERENTIAL_CONSTRAINTS r
      ON r.CONSTRAINT_SCHEMA = k.CONSTRAINT_SCHEMA
     AND r.CONSTRAINT_NAME = k.CONSTRAINT_NAME
     AND r.TABLE_NAME = k.TABLE_NAME
    WHERE k.TABLE_SCHEMA = DATABASE()
      AND k.TABLE_NAME = 'Hewans'
      AND k.COLUMN_NAME = 'account_id'
      AND k.REFERENCED_TABLE_SCHEMA = DATABASE()
      AND k.REFERENCED_TABLE_NAME = 'Accounts'
      AND k.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1;")"

  if [[ -z "$foreign_key" ]]; then
    printf 'Adding foreign key to Accounts.\n'
    sql "ALTER TABLE Hewans
      ADD CONSTRAINT fk_Hewans_account_id FOREIGN KEY (account_id)
      REFERENCES Accounts (id) ON DELETE RESTRICT ON UPDATE CASCADE;"
  else
    IFS=$'\t' read -r fk_name delete_rule update_rule <<< "$foreign_key"
    if [[ "$delete_rule" != "RESTRICT" || "$update_rule" != "CASCADE" ]]; then
      printf 'Replacing foreign key %s (%s/%s) with RESTRICT/CASCADE.\n' "$fk_name" "$delete_rule" "$update_rule"
      sql "ALTER TABLE Hewans DROP FOREIGN KEY \`$fk_name\`;"
      sql "ALTER TABLE Hewans
        ADD CONSTRAINT fk_Hewans_account_id FOREIGN KEY (account_id)
        REFERENCES Accounts (id) ON DELETE RESTRICT ON UPDATE CASCADE;"
    else
      printf 'Foreign key already uses RESTRICT/CASCADE (%s).\n' "$fk_name"
    fi
  fi
fi

for mapping in ${backfills[@]+"${backfills[@]}"}; do
  if [[ ! "$mapping" =~ ^([1-9][0-9]*)=([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})$ ]]; then
    printf 'Invalid backfill mapping: %s\n' "$mapping" >&2
    exit 2
  fi
  hewan_id="${BASH_REMATCH[1]}"
  account_id="${BASH_REMATCH[2]}"

  account_count="$(scalar "SELECT COUNT(*) FROM Accounts WHERE id='$account_id';")"
  if [[ "$account_count" != "1" ]]; then
    printf 'Backfill rejected: account %s does not exist.\n' "$account_id" >&2
    exit 1
  fi

  hewan_count="$(scalar "SELECT COUNT(*) FROM Hewans WHERE id=$hewan_id;")"
  if [[ "$hewan_count" != "1" ]]; then
    printf 'Backfill rejected: Hewan %s does not exist.\n' "$hewan_id" >&2
    exit 1
  fi

  current_owner="$(scalar "SELECT COALESCE(account_id, '') FROM Hewans WHERE id=$hewan_id;")"
  if [[ -n "$current_owner" && "$current_owner" != "$account_id" ]]; then
    printf 'Backfill rejected: Hewan %s already belongs to another account.\n' "$hewan_id" >&2
    exit 1
  fi

  sql "UPDATE Hewans SET account_id='$account_id' WHERE id=$hewan_id AND account_id IS NULL;"
  printf 'Backfilled Hewan %s to %s.\n' "$hewan_id" "$account_id"
done

unowned="$(scalar "SELECT COUNT(*) FROM Hewans WHERE account_id IS NULL;")"
total="$(scalar "SELECT COUNT(*) FROM Hewans;")"

if [[ "$unowned" == "0" ]]; then
  nullable="$(scalar "SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND COLUMN_NAME='account_id';")"
  if [[ "$nullable" == "YES" ]]; then
    printf 'No unowned rows remain; enforcing account_id NOT NULL.\n'
    sql "ALTER TABLE Hewans MODIFY COLUMN account_id CHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL;"
  else
    printf 'account_id is already NOT NULL.\n'
  fi
elif [[ "$finalize" == true ]]; then
  printf 'Cannot enforce NOT NULL: %s of %s Hewans rows still have no verified owner.\n' "$unowned" "$total" >&2
  printf 'Backfill only provable rows, then rerun with --finalize.\n' >&2
  exit 1
else
  printf 'Leaving account_id nullable: %s of %s Hewans rows have no verified owner.\n' "$unowned" "$total"
  printf 'Those rows stay hidden from the API. Rerun with --finalize after they have a proven owner.\n'
fi

printf '\nFinal schema checks:\n'
sql "SELECT CONCAT('account_id=', COLUMN_TYPE, ' nullable=', IS_NULLABLE)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND COLUMN_NAME='account_id';"
sql "SELECT CONCAT('index=', INDEX_NAME, ' columns=', GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX))
  FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND INDEX_NAME='idx_Hewans_account_id'
  GROUP BY INDEX_NAME;"
sql "SELECT CONCAT('foreign_key=', CONSTRAINT_NAME, ' delete=', DELETE_RULE, ' update=', UPDATE_RULE)
  FROM information_schema.REFERENTIAL_CONSTRAINTS
  WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='Hewans' AND REFERENCED_TABLE_NAME='Accounts';"
sql "SELECT CONCAT('rows=', COUNT(*), ' owned=', COALESCE(SUM(account_id IS NOT NULL), 0), ' unowned=', COALESCE(SUM(account_id IS NULL), 0))
  FROM Hewans;"
