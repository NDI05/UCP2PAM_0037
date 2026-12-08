# TernakKu REST API

Backend memakai Express, Sequelize, dan MySQL. Source starter berasal dari revisi `bd82ae7`. [Backend starter](https://github.com/PascalPPshaa/ternak-be/tree/bd82ae7).

## Menjalankan secara lokal

1. Siapkan MySQL terisolasi dengan skema `ternakku_dev` dan akun yang hanya memiliki akses ke skema itu. [Setup database](database/README.md).
2. Dari `Application/Back-End/`, jalankan `npm ci`, salin `.env.example` menjadi `.env`, lalu isi nilai database dan secret JWT yang dihasilkan secara acak. Simpan file konfigurasi berisi rahasia di luar Git.
3. Jalankan `npm start`. Sequelize memeriksa koneksi dan membuat tabel `Accounts` dan `Hewans` bila belum tersedia. Server HTTP mulai menerima permintaan setelah database siap.
4. Cek endpoint kesehatan dengan `curl --fail http://127.0.0.1:3087/health`. Jika port dikonfigurasi berbeda, sesuaikan URL. Server development terikat ke loopback secara bawaan.

Gunakan `TERNAKKU_ENV_FILE=/path/privat/backend.env npm start` jika konfigurasi berada di direktori privat di luar checkout.

## Kontrak untuk Android

| Metode | Rute | Hasil sukses |
| --- | --- | --- |
| POST | `/api/v1/auth/register` | 201 dengan akun uji yang dibuat dari `username`, `email`, dan `password` |
| POST | `/api/v1/auth/login` | 200 dengan `token` dan `user` di tingkat atas |
| GET | `/api/v1/hewan` | 200 dengan daftar di `data` |
| GET | `/api/v1/hewan/:id` | 200 dengan detail di `data` |
| POST | `/api/v1/hewan` | 201 dengan item baru di `data` |
| PUT | `/api/v1/hewan/:id` | 200 dengan item terkini di `data` |
| DELETE | `/api/v1/hewan/:id` | 200 dengan konfirmasi hapus |

Semua rute hewan memakai header `Authorization: Bearer <token>`. API mengembalikan 401 untuk skema Bearer yang hilang atau tidak lengkap, 403 untuk token yang ditolak, 404 untuk item yang tidak ditemukan, dan 400 untuk input yang gagal validasi. Login dengan kredensial yang tidak cocok mendapat 401.

Data hewan wajib memuat `nama`, `jenis`, dan `harga` saat tambah. Harga berupa integer positif. `tanggal_lahir` memakai `YYYY-MM-DD` atau `null`. Status menerima `tersedia` atau `terjual` dan default saat tambah adalah `tersedia`. PUT juga mendukung pembaruan sebagian field. Katalog dipakai bersama oleh pengguna yang berhasil login.

Untuk verifikasi Xiaomi melalui USB, jalankan `adb reverse tcp:3087 tcp:3087` dan gunakan base URL debug `http://127.0.0.1:3087/` dengan mode demo nonaktif. Siapkan akun sintetis melalui endpoint registrasi, simpan kredensialnya di konfigurasi lokal, dan gunakan kredensial tersebut pada layar Masuk.

## Pengujian

Jalankan `npm test` terhadap konfigurasi MySQL lokal dengan nama skema berakhiran `_dev` atau `_test`. Pengujian memakai port HTTP sementara, membuat dan membersihkan data sintetisnya sendiri, serta memeriksa health, autentikasi, validasi, CRUD, dan persistensi MySQL.
