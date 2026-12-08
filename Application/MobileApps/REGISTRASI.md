# Alur Registrasi TernakKu

Dokumen ini merangkum implementasi alur **Masuk → Daftar → Masuk** pada aplikasi Android. Kontrak mengikuti `POST /api/v1/auth/register` yang sudah diverifikasi bersama backend.

## Alur pengguna

1. Layar Masuk menampilkan tombol sekunder **Daftar**.
2. Pengguna membuka layar Daftar tanpa memulai sesi. Tombol kembali atau gestur back mengembalikan layar Masuk beserta isian sebelumnya karena `LoginViewModel` tetap terikat pada back stack entry Masuk.
3. Form Daftar meminta nama pengguna, email, kata sandi, dan konfirmasi kata sandi. Setiap kata sandi memiliki tombol tampil/sembunyikan sendiri.
4. Submit lokal memvalidasi seluruh field. Selama request berjalan tombol dinonaktifkan dan menampilkan indikator; submit ganda diabaikan.
5. Setelah 201, aplikasi kembali ke Masuk, mengisi email secara otomatis, mengosongkan kata sandi, dan menampilkan banner sukses. Sesi baru dimulai hanya setelah login berhasil.
6. Setelah kegagalan, nama pengguna, email, kata sandi, dan konfirmasi tetap tersedia untuk diperbaiki.

## Kontrak dan pemetaan respons

Request hanya mengirim tiga field:

```json
{"username":"contoh","email":"contoh@example.invalid","password":"rahasia123"}
```

Konfirmasi kata sandi hanya divalidasi lokal dan tidak pernah masuk payload. Aplikasi tidak menyimpan kata sandi; `SharedPreferencesSessionStore` hanya menyimpan token dan email.

| Respons | Perilaku aplikasi |
| --- | --- |
| `201` | Sukses, tanpa sesi. Data akun dipakai untuk prefill email. |
| `400` | `errors[].field` dipetakan ke field `username`, `email`, atau `password`; error ditampilkan di bawah field terkait. Field `body` atau error tanpa field dikenal ditampilkan sebagai banner validasi umum. |
| `409` | Banner khusus "Email atau nama pengguna sudah digunakan". Backend tidak menyebut field duplikat. |
| `IOException` | Banner kegagalan koneksi; isian dipertahankan. |
| `5xx` | Banner kegagalan server; isian dipertahankan. |
| Base URL tidak valid | Banner layanan belum tersedia. |

## Validasi domain

`domain/RegisterValidator.kt` menjadi satu sumber aturan lokal:

- **Nama pengguna**: setelah trim 3–255 karakter, tidak boleh mengandung whitespace, huruf besar/kecil dipertahankan.
- **Email**: setelah trim harus valid dan maksimal 255 karakter; nilai yang dikirim dan dipakai untuk prefill di-lowercase.
- **Kata sandi**: tidak di-trim, panjang 8–72 byte UTF-8.
- **Konfirmasi**: wajib diisi dan harus identik dengan kata sandi.

Semua label, placeholder, pesan error/sukses, dan `contentDescription` berada di `app/src/main/res/values/strings.xml`.

## Struktur implementasi

| Lapisan | Berkas |
| --- | --- |
| Validator | `app/src/main/java/.../domain/RegisterValidator.kt` |
| Kontrak data | `app/src/main/java/.../data/model/Registration.kt`, `DataResult.kt` |
| Repository | `HewanRepository.kt`, `ApiHewanRepository.kt`, `DemoHewanRepository.kt` |
| ViewModel | `app/src/main/java/.../ui/register/RegisterViewModel.kt` |
| Layar | `app/src/main/java/.../ui/register/RegisterScreen.kt`, `SuccessBanner.kt` |
| Navigasi dan prefill | `TernakKuNavHost.kt`, `LoginScreen.kt`, `LoginViewModel.kt` |

## Pemeriksaan

Jalankan dari `Application/MobileApps`:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
  ./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lint
```

Untuk verifikasi perangkat dengan backend lokal:

```bash
adb reverse tcp:3087 tcp:3087
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Gunakan akun sintetis unik. Hapus akun uji setelah selesai dan jangan menyentuh data perangkat atau akun lain. Build demo (`ternakku.demo=true`) menyediakan registrasi in-memory agar alur dapat dicoba tanpa server; build non-demo memakai REST.
