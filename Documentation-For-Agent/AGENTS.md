# Aturan Kerja Agen TernakKu

TernakKu adalah aplikasi Android untuk mengelola katalog ternak dalam tugas UCP 2 PAM. Agen utama bertindak sebagai PM. Pemilik proyek menentukan ruang lingkup dan menyetujui perubahan yang berdampak pada fitur atau pengumpulan.

## Sumber yang wajib dibaca

1. PDF tugas menjadi acuan penilaian, jadwal, dan pengumpulan. [Ketentuan UCP 2 PAM 2026](<Ketentuan UCP 2 PAM 2026.pdf>).
2. PRD menjelaskan keputusan produk dan nama repo final `UCP2PAM_0037`. Di macOS, buka kliping di Finder atau gunakan `plutil -p Documentation-For-Agent/PRD.textClipping`. [PRD TernakKu](PRD.textClipping).
3. Periksa rute Express, model Sequelize, dan Postman sebelum mengunci kontrak integrasi. Catat selisih dokumentasi dan source, lalu uji pada backend lokal. [Backend starter](https://github.com/PascalPPshaa/ternak-be), [koleksi Postman](https://documenter.getpostman.com/view/41303003/2sBXqKnedr).
4. Baca ruang lingkup per peran dan riwayat instruksi sebelum bekerja. [Peran subagen](PERAN-SUBAGEN.md), [log prompt](../PROMPT-LOG-TERNAKKU.md).

## Workspace dan ruang lingkup produk

| Lokasi | Penggunaan |
| --- | --- |
| `Application/MobileApps/` | Proyek Android Studio yang sudah dibuat. Kotlin, Jetpack Compose, MVVM, dan Navigation Compose. |
| `Application/Back-End/` | Lokasi persis untuk backend starter Node.js, Express, Sequelize, dan MySQL. Folder masih kosong saat diperiksa pada 8 Desember 2026. |
| `Documentation-For-Agent/` | Sumber tugas, aturan kerja, tanggung jawab subagen, dan referensi desain. |
| Root workspace | `PROMPT-LOG-TERNAKKU.md` menjadi satu-satunya file Markdown pada tingkat root. |

- Alur inti dimulai dengan login email dan kata sandi, lalu katalog dengan daftar, detail, tambah, ubah, dan hapus. Sediakan keluar dari sesi dan kembali ke login ketika token hilang atau ditolak. Pertahankan dua tabel utama untuk akun dan katalog. Model bawaan bernama `Account` dan `Hewan`.
- Setiap endpoint katalog wajib memverifikasi JWT melalui middleware. Login memeriksa identitas, sementara middleware mengizinkan akses katalog berdasarkan token yang valid. Starter menerapkan katalog bersama untuk pengguna terautentikasi. Eskalasikan ke PM jika tugas memerlukan pembatasan per pemilik atau per role.
- Sinkronkan UI dengan data server setelah mutasi berhasil. Tangani kegagalan jaringan dan API, pertahankan isian saat simpan gagal, dan cegah pengiriman ganda. Konfirmasikan dampak hapus sebelum mengirim permintaan.
- Keputusan desain awal memakai katalog sebagai halaman pertama setelah login. Pencarian katalog dirancang sebagai penyaringan lokal berdasarkan nama atau jenis dari daftar yang dimuat. Registrasi tersedia pada API sebagai opsi, tetapi rilis inti memakai akun uji yang disiapkan terlebih dahulu.

## Android Studio dan Xiaomi

1. Pengembangan, Gradle Sync, dan verifikasi Run aplikasi Android wajib menggunakan Android Studio. Perintah Gradle atau ADB dapat melengkapi pemeriksaan dan bukti.
2. Pengujian penerimaan wajib menggunakan target Xiaomi yang terhubung melalui ADB dan dipilih sebagai perangkat Run di Android Studio. Periksa `adb devices -l` dan pastikan status `device`. Simpan model, versi Android, API level, serta hasil install dan run sebagai bukti.
3. Pemeriksaan 8 Desember 2026 mendeteksi Xiaomi `21061119AG` fisik via USB, Android 13/API 33. Saat pemeriksaan hanya perangkat fisik ini yang tampil di ADB. Jika yang dimaksud adalah instance emulator Xiaomi tersendiri, verifikasi instance tersebut sebelum mengklaim pengujian emulator.
4. Proyek Android awal memiliki `minSdk = 37`. Saat implementasi, selaraskan `minSdk` dengan target uji Xiaomi API 33 dan periksa kompatibilitas dependensi serta pemanggilan API. Buktikan lewat Gradle Sync, install, dan Run di Android Studio. Resolusi fisik Xiaomi terdeteksi 1080 × 2400 dengan densitas 440 dpi. Uji juga insets dan keyboard pada form.
5. Untuk backend lokal, uji keterjangkauan base URL dari target Xiaomi. Gunakan routing debug yang sesuai dengan koneksi aktual, misalnya ADB reverse untuk Xiaomi USB jika cocok dengan konfigurasi. Siapkan akun dan data uji tanpa informasi pribadi.

## Resource dan larangan hardcode

Data statis yang digunakan aplikasi wajib disimpan di resource atau konfigurasi yang sesuai. Kode layar, ViewModel, dan lapisan data wajib mengambil nilai dari sumbernya dan dilarang menyisipkan nilai produk secara hardcode.

| Jenis data | Sumber yang wajib dipakai |
| --- | --- |
| Semua teks UI Android | `app/src/main/res/values/strings.xml`, termasuk nama aplikasi, label, placeholder, pesan validasi, dialog, snackbar, dan deskripsi aksesibilitas. Gunakan `stringResource(R.string.…)` di Compose dan resource format atau `plurals` untuk teks dinamis. |
| Aset dan token visual Android | Simpan gambar dan ikon di `res/drawable` atau `res/mipmap`, dan font khusus di `res/font`. Definisikan warna serta dimensi yang berulang di `res/values` atau token tema Compose terpusat sesuai jenisnya. Komponen memakai nilai dari resource atau tema. |
| Konfigurasi lingkungan | Base URL, port, dan opsi yang berbeda per lingkungan berasal dari konfigurasi build Android atau environment backend. Rahasia backend disediakan lewat environment lokal atau layanan hosting. |
| Data aplikasi dan data contoh | Data akun dan ternak yang dipakai saat runtime berasal dari input pengguna atau REST API dan MySQL. Simpan data contoh untuk Preview, pengujian, dan demo di fixture atau seed yang sesuai. Pisahkan fixture Preview dan pengujian dari sumber data runtime. |

Gunakan enum atau tipe domain untuk nilai kontrak seperti `tersedia` dan `terjual`. Pasangkan nilai itu dengan label UI di `strings.xml`. QA memeriksa aturan ini saat peninjauan kode Android dan backend.

## Pencatatan prompt dan serah terima

1. Isi `PROMPT-LOG-TERNAKKU.md` dengan teks lengkap prompt yang benar-benar dipakai dalam pekerjaan proyek atau dikirim ke agen atau alat seperti Stitch. Untuk eksekusi atau pengiriman langsung, catat teks final ketika prompt siap dijalankan atau dikirim. Jika pemilik proyek mengirimnya sendiri, catat setelah pengiriman dikonfirmasi. Keluarkan entri jika pengiriman dibatalkan. Pertahankan ID entri yang sudah tercatat.
2. Berikan prompt yang disiapkan untuk pemilik proyek langsung di chat dalam blok yang bisa disalin. Draf, versi alternatif yang belum dipakai, permintaan untuk menyiapkan prompt, dan percakapan konfirmasi tidak perlu menjadi entri. Tautan dalam log dapat merujuk bagian lain, hasil, atau sumber. Isi prompt yang dipakai tetap ditulis lengkap.
3. Setiap entri memuat ID, tanggal WIB, asal prompt, pengirim, penerima, tujuan, teks lengkap, dan status. Tandai instruksi dari pemilik proyek sebagai **Prompt dari Pemilik Proyek**. Tandai prompt yang ditulis oleh agen sebagai **Prompt dari Agent** dan sebutkan nama atau peran agen serta model aktual yang menulisnya. Catat model penerima di kolom terpisah jika diketahui. Jika identitas model tidak tersedia, tulis `Tidak tercatat`. Prompt yang diteruskan tetap memakai atribusi penulis asalnya. Gunakan placeholder atau redaksi untuk rahasia.
4. PM memberi subagen mandat dengan batas file, rujukan, kriteria penerimaan, dan bukti yang diminta. Subagen mengikuti format log yang sama untuk prompt lanjutan yang dipakai, lalu menambahkan hasil dan penghambat pada entri yang relevan. PM mengoordinasikan perubahan kontrak backend dan mobile.
5. Saat aplikasi selesai, gunakan log tunggal sebagai sumber dokumen Word `.docx` untuk MyKlass. Pertahankan teks, urutan, identitas peran, model penulis, dan rujukan. Periksa hasil Word bisa dibuka dan semua entri tercakup.

## Git, pengumpulan, dan demonstrasi

- Gunakan repository GitHub publik `UCP2PAM_0037`. Branch `main` berisi source Android dan minimal **15 commit**. Branch `backend` berisi source REST API dan minimal **1 commit**. Catat perubahan sesuai pekerjaan nyata dan verifikasi jumlah pada masing-masing branch final.
- Setiap agen wajib melakukan **commit parsial** untuk setiap kelompok perubahan kode yang koheren setelah pemeriksaan yang relevan. Catat fitur, perbaikan, konfigurasi, dan pengujian pada commit yang sesuai dengan lingkupnya. Stage hanya file atau bagian yang menjadi tanggung jawab agen dan jangan membawa perubahan milik role lain. Laporkan hash, tujuan, serta bukti pemeriksaan tiap commit. Gunakan checkpoint bersama hanya untuk pekerjaan yang sudah ada sebelum pembagian tugas atau ketika beberapa file harus berubah bersama agar build tetap dapat digunakan.
- Backend starter merupakan sumber kerja. Siapkan dependensi backend, data awal yang aman, dan konfigurasi lingkungan lokal. Starter melacak `.env`. Periksa file yang akan dipublikasikan **beserta riwayat yang ikut dipublikasikan** agar rahasia tidak masuk repo tugas. Simpan contoh konfigurasi dengan nilai placeholder.
- Tenggat kelas B, E, C adalah **9 Desember 2026 pukul 21.00 WIB**. Tenggat kelas A, D adalah **10 Desember 2026 pukul 21.00 WIB**. Cocokkan kelas dan jadwal presentasi pada MyKlass. Periksa jadwal berkala setiap dua menit menjelang presentasi sesuai PDF.
- Siapkan backend, database, dan aplikasi dalam keadaan berjalan sebelum masuk ruang ujian. Presentasi berlangsung 20 menit, terdiri dari demo 5 menit dan tanya jawab 15 menit. Ketentuan keterlambatan dan penjadwalan ulang mengikuti PDF.

## Tahapan dan bukti selesai

1. **Desain** menetapkan alur, layar, komponen, state, dan pemetaan ke kontrak. Gunakan hasil Stitch sebagai acuan visual Compose setelah PM dan pemilik proyek meninjaunya.
2. **Implementasi** menjalankan backend lokal, membuktikan middleware dan CRUD, lalu menghubungkan aplikasi Compose.
3. **Penerimaan** membuktikan alur login, CRUD, sinkronisasi, kegagalan API, dan pemulihan sesi pada Xiaomi melalui Android Studio. Bedakan bukti API lokal, build Gradle, dan hasil Run pada perangkat.
4. **Pengumpulan** memeriksa repo, dua branch, jumlah commit, `.docx`, data demo, dan jadwal MyKlass. Status selesai memerlukan bukti untuk setiap syarat yang berlaku.
