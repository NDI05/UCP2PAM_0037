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
| POST | `/api/v1/auth/register` | 201 dengan data akun; lihat kontrak registrasi di bawah |
| POST | `/api/v1/auth/login` | 200 dengan `token` dan `user` di tingkat atas |
| GET | `/api/v1/hewan` | 200 dengan daftar di `data` |
| GET | `/api/v1/hewan/:id` | 200 dengan detail di `data` |
| POST | `/api/v1/hewan` | 201 dengan item baru di `data` |
| PUT | `/api/v1/hewan/:id` | 200 dengan item terkini di `data` |
| DELETE | `/api/v1/hewan/:id` | 200 dengan konfirmasi hapus |

### Kontrak registrasi

Kirim `Content-Type: application/json` dengan tiga field:

```json
{"username":"petugas","email":"petugas@ternakku.id","password":"kata-sandi-uji"}
```

Aturan validasi:

- `username` wajib string. Setelah trim harus 3–255 karakter dan tidak mengandung whitespace. Nilai yang disimpan adalah hasil trim.
- `email` wajib string. Setelah trim harus berformat email valid, maksimal 255 karakter, dan disimpan dalam huruf kecil.
- `password` wajib string, tidak di-trim, dan berukuran 8–72 byte UTF-8. Batas 72 byte adalah batas aman bcrypt.
- Field yang hilang, bertipe salah, atau gagal aturan di atas menghasilkan 400 per field. Body JSON yang rusak juga menghasilkan 400 dengan field `body`.

Registrasi berhasil menghasilkan 201:

```json
{"message":"Registrasi Berhasil","data":{"id":"<uuid>","username":"petugas","email":"petugas@ternakku.id"}}
```

Input tidak valid menghasilkan 400 berikut. Setiap item `errors` hanya memuat `field` dan `message`; nilai yang dikirim tidak dikembalikan.

```json
{"success":false,"message":"Data yang dikirim tidak valid","errors":[{"field":"email","message":"Format email salah"}]}
```

Body JSON rusak memakai amplop yang sama dengan `errors[].field` bernilai `body`:

```json
{"success":false,"message":"Body JSON tidak valid","errors":[{"field":"body","message":"Body JSON tidak valid"}]}
```

Email atau username yang sudah dipakai menghasilkan 409. Respons ini tidak memiliki array `errors`, sehingga dapat dibedakan dari input tidak valid:

```json
{"success":false,"message":"Email atau username sudah digunakan"}
```

Kolom `email` dan `username` memiliki indeks unik di MySQL. Dua registrasi serentak untuk identitas yang sama selalu menghasilkan tepat satu 201 dan satu 409, bukan dua akun. Perbandingan username mengikuti kolasi MySQL yang tidak membedakan huruf besar-kecil; email dinormalisasi ke huruf kecil sebelum disimpan.

Kata sandi disimpan sebagai hash bcrypt dan tidak pernah muncul pada respons 201, 400, maupun 409. Login tetap menghasilkan 200 dengan `token` dan `user` (`id`, `username`, `email`) di tingkat atas.

Semua rute hewan memakai header `Authorization: Bearer <token>`. API mengembalikan 401 untuk skema Bearer yang hilang atau tidak lengkap, 403 untuk token yang ditolak, 404 untuk item yang tidak ditemukan atau bukan milik akun pemegang token, dan 400 untuk input yang gagal validasi. Login dengan kredensial yang tidak cocok mendapat 401.

Katalog hewan bersifat per akun. Server mengambil pemilik dari `id` pada token, bukan dari body. Field `account_id`, `owner`, atau field pemilik lain di body diabaikan; POST selalu mencatat akun pemegang token dan PUT tidak dapat memindahkan kepemilikan. Daftar hanya memuat hewan milik akun aktif. Detail, ubah, dan hapus memakai `id` hewan sekaligus `account_id`, sehingga id milik akun lain menghasilkan 404 yang sama dengan id yang tidak ada. Respons hewan tidak menyertakan `account_id`. Pada database baru, `Hewans.account_id` wajib terisi dan foreign key ke `Accounts.id` memakai `ON DELETE RESTRICT ON UPDATE CASCADE`; baris lama tanpa pemilik yang terbukti tetap `NULL` dan tidak pernah muncul di API.

Data hewan wajib memuat `nama`, `jenis`, dan `harga` saat tambah. Harga berupa integer positif. `tanggal_lahir` memakai `YYYY-MM-DD` atau `null`. Nilainya harus tanggal kalender yang benar dan tidak boleh melewati hari ini menurut zona `Asia/Jakarta`; hari ini dan tanggal lampau diterima, sedangkan tanggal tidak valid atau tanggal mendatang menghasilkan 400 dengan `errors[].field` bernilai `tanggal_lahir`. PUT parsial yang tidak mengirim `tanggal_lahir` mempertahankan nilai lama, sedangkan `null` mengosongkan. Status menerima `tersedia` atau `terjual` dan default saat tambah adalah `tersedia`. PUT juga mendukung pembaruan sebagian field lainnya.

Contoh penolakan tanggal mendatang:

```json
{"success":false,"message":"Data yang dikirim tidak valid","errors":[{"field":"tanggal_lahir","message":"Tanggal lahir tidak boleh melewati hari ini"}]}
```

Untuk verifikasi Xiaomi melalui USB, jalankan `adb reverse tcp:3087 tcp:3087` dan gunakan base URL debug `http://127.0.0.1:3087/` dengan mode demo nonaktif. Siapkan akun sintetis melalui endpoint registrasi, simpan kredensialnya di konfigurasi lokal, dan gunakan kredensial tersebut pada layar Masuk.

## Pengujian

Jalankan `npm test` terhadap konfigurasi MySQL lokal dengan nama skema berakhiran `_dev` atau `_test`. Pengujian memakai port HTTP sementara, membuat dan membersihkan data sintetisnya sendiri, serta memeriksa health, autentikasi, validasi, CRUD, dan persistensi MySQL. Suite registrasi juga memeriksa normalisasi input, hash bcrypt, login akun baru, penolakan duplikat, validasi per field, body JSON rusak, dan dua registrasi serentak untuk identitas yang sama. Suite kepemilikan memakai dua akun untuk memastikan daftar, detail, ubah, dan hapus terpisah per pemilik, payload pemilik diabaikan, serta aturan tanggal `Asia/Jakarta` ditegakkan pada POST dan PUT.
