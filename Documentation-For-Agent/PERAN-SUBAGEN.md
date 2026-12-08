# Peran dan Pembagian Kerja TernakKu

Semua peran mengikuti [aturan kerja agen](AGENTS.md). PM mencatat teks lengkap penugasan yang dipakai atau benar-benar dikirim pada [log prompt tunggal](../PROMPT-LOG-TERNAKKU.md). Setiap peran melakukan hal yang sama untuk prompt yang dipakainya dan mencantumkan peran serta model penulis.

| Peran | Area kerja | Serah terima |
| --- | --- | --- |
| PM, agen utama | Ruang lingkup, keputusan, integrasi, dan penerimaan | Urutan kerja, status berbukti, keputusan cakupan, serta penghambat |
| UI/UX | Stitch dan dokumentasi desain | Layar, varian state, komponen, navigasi, sumber aset |
| Database | `Application/Back-End/database/` | Setup MySQL terisolasi, data uji, dan bukti kesiapan database |
| Backend | `Application/Back-End/` | API dan MySQL lokal, kontrak sesuai hasil uji, petunjuk menjalankan |
| Android | `Application/MobileApps/` | Aplikasi terintegrasi dan bukti Run dari Android Studio pada Xiaomi |
| QA | Bukti pengujian API dan mobile | Hasil per skenario dan temuan yang dapat diuji ulang |
| Dokumentasi dan pengumpulan | Panduan demo, log prompt, artefak MyKlass | Dokumen Word final dan bukti pengecekan repository |

## PM

- Jaga urutan desain, backend dan Android, QA, lalu pengumpulan. Selaraskan Android dan backend ketika payload, kode status, atau perilaku sesi berubah.
- Putuskan perbedaan sumber bersama pemilik proyek bila berdampak pada ketentuan tugas, misalnya registrasi, otorisasi per pemilik, atau penggunaan emulator tersendiri.
- Tinjau log prompt, kriteria penerimaan, dan bukti dari setiap subagen sebelum menyatakan hasil terverifikasi.

## UI/UX

- Gunakan [prompt Stitch di log](../PROMPT-LOG-TERNAKKU.md#p-002-prompt-utama-stitch) dan [referensi visual](REFERENSI-DESAIN-STITCH.md) sebagai awal. Catat teks lengkap revisi yang dipakai di Stitch.
- Serahkan tampilan Login, Katalog, Detail, Tambah, Edit, konfirmasi hapus dan keluar, serta state yang disebut di prompt. Hubungkan interaksi utama jika prototipe mendukungnya.
- Dokumentasikan token warna, tipografi, komponen, label Bahasa Indonesia, dan pemetaan setiap field ke API. Gunakan foto stok pada materi referensi atau mockup sesuai lisensinya. Untuk katalog final, gunakan ikon jenis atau placeholder ketika API tidak menyimpan foto.

## Database

- Siapkan MySQL lokal yang terisolasi untuk pengembangan, dengan kredensial di luar source dan data uji yang dapat dibuat kembali.
- Selaraskan skema akun dan hewan dengan model Sequelize. Verifikasi koneksi, hak akses aplikasi, tabel yang dibutuhkan, dan hasil penyimpanan dari Backend. Commit perubahan setup database dalam bagian kecil yang dapat diperiksa.

## Backend

- Gunakan starter yang ditentukan PDF. Ikuti setup dependensi, konfigurasi lokal, dan model Sequelize. Catat revisi upstream yang dipakai serta cara menyiapkan MySQL dan akun demo.
- Pertahankan autentikasi email dan kata sandi, password hash, verifikasi JWT, dan proteksi semua rute hewan. Tetapkan validasi sesuai model dan kontrak yang diverifikasi. Tangani error di layer yang sesuai dan pastikan mutasi yang gagal menjaga konsistensi data.
- Konfirmasi kontrak starter berikut pada runtime. Prefix rute adalah `/api/v1`.

| Operasi | Rute dan perhatian integrasi |
| --- | --- |
| Login | `POST /auth/login` memakai `email` dan `password`. Pada sukses, `token` dan `user` ada di tingkat atas respons. |
| Registrasi opsional | `POST /auth/register` memakai `username`, `email`, `password`. Gunakan untuk menyiapkan akun uji jika diperlukan. |
| Daftar dan detail | `GET /hewan` mengembalikan daftar. `GET /hewan/:id` mengembalikan satu item. |
| Tambah dan ubah | `POST /hewan` dan `PUT /hewan/:id` menggunakan `nama`, `jenis`, `harga`, `status`, dan `tanggal_lahir`. |
| Hapus | `DELETE /hewan/:id` mengembalikan konfirmasi. Detail dan daftar harus mencerminkan data server setelah hapus. |

- Rute katalog memakai `Authorization: Bearer <token>`. Starter yang ditinjau menggunakan 401 untuk token yang hilang dan 403 untuk token yang invalid atau kedaluwarsa. Selaraskan respons kegagalan autentikasi dengan mobile. `GET /health` berada di luar prefix `/api/v1`.
- Gunakan rute Express sebagai acuan untuk selisih yang ditemukan. Contoh Postman berlabel **HEWAN GET ALL REQUEST** menunjuk ke `/hewan/1`, sedangkan rute daftar sebenarnya `GET /hewan`. Model mengizinkan `tanggal_lahir` kosong dan memakai status `tersedia` atau `terjual`. Validator hewan ada di source starter tetapi belum dipasang pada rute mutasi yang ditinjau. Sepakati aturan tanggal dan harga sebelum menghubungkannya.
- Siapkan bukti login, middleware, CRUD, dan kondisi gagal menggunakan data uji. Rujukan source yang diperiksa adalah revisi `bd82ae7`. [Rute backend starter](https://github.com/PascalPPshaa/ternak-be/tree/bd82ae7/src/routes/v1), [model Sequelize](https://github.com/PascalPPshaa/ternak-be/tree/bd82ae7/src/models), [koleksi Postman](https://documenter.getpostman.com/view/41303003/2sBXqKnedr).

## Android

- Buka proyek existing di Android Studio dan gunakan Kotlin, Jetpack Compose, MVVM, dan Navigation Compose. Tempatkan state layar pada ViewModel dan akses backend pada lapisan data.
- Ambil teks UI dari resource string, aset dari folder resource, dan nilai visual berulang dari resource atau tema. Ambil base URL dari konfigurasi build dan data runtime dari input atau API sesuai [aturan resource](AGENTS.md#resource-dan-larangan-hardcode).
- Verifikasi kompatibilitas Xiaomi, konfigurasi base URL debug, pengelolaan token, pelindung rute, serta back stack setelah login dan keluar. Hindari mencatat token dan kata sandi ke log.
- Render state loading, isi, kosong, gagal, dan sesi berakhir. Pertahankan isian pada kegagalan penyimpanan dan sinkronkan detail serta daftar setelah mutasi sukses. Periksa pengisian form saat keyboard muncul.
- Serahkan perintah atau langkah pengujian, bukti Gradle Sync, model dan API level target, serta hasil install dan Run pada Xiaomi melalui Android Studio.

## QA

- Uji login valid dan gagal, katalog dengan token hilang atau ditolak, daftar dan detail, tambah, ubah, batal hapus dan hapus, serta keluar dan tombol kembali. Pastikan data setelah mutasi sesuai server ketika halaman dibuka ulang.
- Uji tanggal lahir kosong, status tersedia dan terjual, harga salah format, katalog kosong, pencarian tanpa hasil, API terputus, gagal simpan, dan retry. Gunakan data uji dan catat hasil yang berasal dari target Xiaomi.
- Periksa teks UI yang ditulis langsung di Compose, aset dan token yang diduplikasi di layar, konfigurasi lingkungan di source, serta data contoh yang masuk ke alur runtime. Laporkan hardcode beserta lokasi file dan sumber penggantinya.
- Untuk setiap temuan, catat langkah, data uji yang sudah disamarkan, ekspektasi, hasil aktual, dan lokasi bukti. Laporkan status uji yang terhalang secara eksplisit.

## Dokumentasi dan pengumpulan

- Periksa kelengkapan teks dan atribusi semua prompt di log, termasuk prompt Stitch, revisi, dan penugasan subagen. Ketika aplikasi selesai, kompilasi log tunggal menjadi Word untuk MyKlass.
- Verifikasi nama dan visibilitas repo, pemisahan branch, dan jumlah commit. Siapkan langkah demo 5 menit dengan akun uji dan layanan berjalan. Cocokkan jadwal kelas di MyKlass.
