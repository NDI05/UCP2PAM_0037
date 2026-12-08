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
