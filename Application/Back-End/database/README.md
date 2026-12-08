# MySQL lokal TernakKu

Jalankan dari `Application/Back-End` dengan MySQL Server 8 atau lebih baru, klien `mysql` dan `mysqladmin`, `openssl`, serta `nc` tersedia di PATH. Script sudah diuji dengan MySQL 9.6.0 dari Homebrew.

```bash
ternakku_runtime="$(mktemp -d /tmp/ternakku.XXXXXX)"
./database/start-local-mysql.sh "$ternakku_runtime"
```

Instance memakai datadir tersendiri dan hanya mendengarkan `127.0.0.1:3307`. Jika port itu dipakai, tentukan port lain sebagai argumen kedua saat provisioning pertama.

`$ternakku_runtime/database.env` berisi konfigurasi `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, dan `DB_PASSWORD`. Pakai pengaturan backend untuk memuat file ini. File tersebut, konfigurasi klien, dan data MySQL berada di luar source. Sequelize membuat tabel akun dan hewan dari model pada startup awal tanpa mengubah atau menghapus tabel yang sudah ada. Akun aplikasi dapat membuat tabel dan menjalankan CRUD di skema `ternakku_dev`.

Periksa koneksi dengan akun aplikasi dan lihat tabel setelah startup backend.

```bash
mysql --defaults-file="$ternakku_runtime/mysql/app.cnf" --no-login-paths \
  --batch --execute='SELECT DATABASE(), CURRENT_USER(); SHOW TABLES;'
```

Hentikan instance lokal melalui soket khususnya jika selesai.

```bash
mysqladmin --defaults-file="$ternakku_runtime/mysql/admin.cnf" --no-login-paths shutdown
```

Untuk mulai lagi, jalankan script dengan direktori yang sama. Script memakai port, datadir, dan kredensial yang sudah tersimpan. Simpan direktori runtime selama datanya masih diperlukan.

```bash
./database/start-local-mysql.sh "$ternakku_runtime"
```

## Migrasi kepemilikan hewan

`./database/migrate-hewan-ownership.sh` menambahkan `Hewans.account_id` bertipe `CHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin`, indeks `idx_Hewans_account_id`, dan foreign key `fk_Hewans_account_id` ke `Accounts.id` dengan `ON DELETE RESTRICT ON UPDATE CASCADE`. Migrasi idempotent: aman dijalankan berulang pada database baru maupun database lama.

```bash
./database/migrate-hewan-ownership.sh \
  --defaults-file="$ternakku_runtime/mysql/admin.cnf" \
  --database=ternakku_dev
```

Database baru langsung memakai `account_id NOT NULL`; `sequelize.sync()` dari Backend juga membuat kolom wajib karena model sudah `allowNull: false`. Untuk database lama, kolom ditambahkan sebagai `NULL` agar baris lama tetap terbaca. Hanya baris yang pemiliknya dapat dibuktikan boleh diisi:

```bash
./database/migrate-hewan-ownership.sh \
  --defaults-file="$ternakku_runtime/mysql/admin.cnf" \
  --database=ternakku_dev \
  --backfill=17=UUID-AKUN
```

`--backfill` menolak akun yang tidak ada, ID hewan yang tidak ada, dan pemilik yang berbeda; nilai yang sudah terisi tidak pernah ditimpa. Baris tanpa pemilik yang terbukti tetap `NULL`, tidak dihapus, tidak dibagikan, dan tidak pernah muncul di API karena semua query katalog memfilter `account_id`. Setelah tidak ada `NULL`, jalankan finalisasi:

```bash
./database/migrate-hewan-ownership.sh \
  --defaults-file="$ternakku_runtime/mysql/admin.cnf" \
  --database=ternakku_dev \
  --finalize
```

Finalisasi menolak berjalan selama masih ada baris tanpa pemilik, lalu mengubah kolom menjadi `NOT NULL`.

Uji migrasi pada skema terisolasi (membuat dan menghapus database sementara, tidak menyentuh `ternakku_dev`):

```bash
./database/test-hewan-ownership.sh "$ternakku_runtime/mysql/admin.cnf"
```

Uji tersebut membuktikan database baru langsung `NOT NULL`, foreign key menolak pemilik tak dikenal, `ON DELETE RESTRICT` menolak penghapusan akun yang memiliki hewan, `ON UPDATE CASCADE` memindahkan pemilik saat ID akun berubah, backfill hanya mengisi baris yang dipetakan, serta finalisasi menolak selama masih ada `NULL`.

### Kondisi `ternakku_dev` pada 8 Desember 2026

Migrasi diterapkan pada `ternakku_dev`: kolom `account_id` bertipe `char(36)`, nullable, dengan indeks `idx_Hewans_account_id` dan foreign key `RESTRICT/CASCADE`. Dari 2 baris lama, 0 memiliki pemilik terbukti dan 2 tetap `NULL`, sehingga finalisasi `NOT NULL` belum dijalankan.

- Hewan `17` (`sapi impott`, dibuat 08:28:03) tidak dapat dipetakan: pada saat itu `ternakku-android-9fb0627e` dan `suksesmob1796718174` sama-sama ada; akun `suksesmob1796718174` dihapus pukul 08:29:05 sehingga bukan pemilik yang sah saat ini.
- Hewan `19` (`Genjor`, dibuat 08:52:25) tidak dapat dipetakan: `ternakku-android-9fb0627e`, `pmreg1796718758`, `pmui1796718918`, dan `dhika` sama-sama sudah ada.

Keduanya dipertahankan sebagai arsip, tidak ditampilkan ke akun mana pun, dan tidak menghalangi akun lain karena katalog selalu difilter berdasarkan pemilik token.
