# Analisis UI Stitch TernakKu

Pemeriksaan 8 Desember 2026 mencakup **15 frame** yang dirender di Chromium pada lebar 393 px, dua Markdown dalam ekspor, serta pengujian JavaScript lokal. Ekspor mewakili lima tujuan navigasi, dua dialog, dan delapan varian tampilan. Desain dasarnya cocok untuk Compose native dengan Material 3. [Sistem desain Stitch](stitch_ternakku_android_ui_design/ternakku_design_system.md).

## Cakupan setiap frame

| Frame Stitch | Tampilan dan interaksi untuk Compose |
| --- | --- |
| [Masuk](stitch_ternakku_android_ui_design/masuk/code.html) | Wordmark dan ikon daun, foto horizontal, judul dan deskripsi, kolom Email dan Kata sandi, toggle visibilitas, serta tombol Masuk. |
| [Masuk validasi gagal](stitch_ternakku_android_ui_design/masuk_validasi_gagal/code.html) | Banner kredensial ditolak, pesan kesalahan email di bawah field, dan contoh tombol Memproses. Tampilkan sesuai kondisi masing-masing agar pengguna dapat memperbaiki input dan mencoba lagi sesudah respons gagal. |
| [Sesi berakhir](stitch_ternakku_android_ui_design/sesi_berakhir/code.html) | Pakai layar Masuk dengan banner sesi berakhir sebelum judul. Katalog dan rute turunannya dikeluarkan dari back stack saat sesi berakhir. |
| [Katalog](stitch_ternakku_android_ui_design/katalog/code.html) | Top bar dan aksi Keluar, pencarian lokal, tombol Tambah ternak, serta kartu yang memuat ikon, nama, jenis, harga, dan status. Ketuk kartu untuk membuka detail berdasarkan ID. |
| [Katalog loading](stitch_ternakku_android_ui_design/katalog_loading/code.html) | Top bar tetap muncul. Pencarian dinonaktifkan. Tampilkan indikator, label memuat, dan skeleton kartu. |
| [Katalog kosong](stitch_ternakku_android_ui_design/katalog_kosong/code.html) | Ikon arsip, penjelasan kosong, dan CTA Tambah ternak untuk daftar yang berhasil dimuat dengan nol catatan. |
| [Katalog gagal memuat](stitch_ternakku_android_ui_design/katalog_gagal_memuat/code.html) | Ikon koneksi gagal, teks singkat, dan Coba lagi yang mengulangi pemuatan. |
| [Katalog tidak ada hasil](stitch_ternakku_android_ui_design/katalog_tidak_ada_hasil/code.html) | Pencarian tetap aktif, istilah pengguna ditampilkan lewat string berformat, dan Hapus pencarian mengembalikan daftar tanpa permintaan ulang. |
| [Detail](stitch_ternakku_android_ui_design/detail/code.html) | Kartu ringkas dengan nama, jenis, status, harga menonjol, jenis ternak, dan tanggal lahir. Edit sebagai aksi utama, Hapus sebagai aksi outline destruktif, dan snackbar sesudah edit sukses. |
| [Detail tidak ditemukan](stitch_ternakku_android_ui_design/detail_tidak_ditemukan/code.html) | State item hilang dengan CTA Kembali ke katalog. Bedakan dari kegagalan jaringan dan kegagalan sesi. |
| [Tambah](stitch_ternakku_android_ui_design/tambah/code.html) | Form satu kolom untuk nama, dropdown jenis, harga dengan awalan Rp, pemilih tanggal opsional, dan dropdown status bawaan Tersedia. Tombol Simpan di bawah. |
| [Tambah validasi gagal](stitch_ternakku_android_ui_design/tambah_validasi_gagal/code.html) | Pertahankan isian dan gunakan error per field, serta banner kegagalan penyimpanan saat request gagal. Gunakan komponen form Tambah yang sama agar pilihan status tetap konsisten. |
| [Edit](stitch_ternakku_android_ui_design/edit/code.html) | Form terisi dari detail berdasarkan ID, dropdown jenis, dan pilihan status dua segmen. Simpan perubahan secara eksplisit, lalu kembali ke detail. |
| [Konfirmasi hapus](stitch_ternakku_android_ui_design/konfirmasi_hapus/code.html) | Dialog di atas Detail dengan judul berdasarkan nama ternak, Batal, tombol merah Hapus, dan label Menghapus saat permintaan berlangsung. |
| [Konfirmasi keluar](stitch_ternakku_android_ui_design/konfirmasi_keluar/code.html) | Dialog di atas Katalog dengan Batal dan Keluar. Batal mempertahankan pencarian dan posisi daftar. Keluar membersihkan sesi dan kembali ke Masuk. |

## Interaksi yang benar-benar dapat diuji pada HTML

- Login biasa dapat menampilkan dan menyembunyikan kata sandi, menolak email yang jelas tidak valid, dan mengubah tombol ke status Memproses. Pengujian menunjukkan kata sandi kosong masih lolos handler prototipe saat email valid.
- Katalog menyaring empat baris contoh. Kueri `SAPI` menghasilkan dua baris, kueri tanpa kecocokan menghasilkan nol, dan Hapus pencarian memulihkan empat baris. Snackbar hapus muncul lewat parameter URL dan tombol tutup menyembunyikannya.
- Tambah menahan submit ketika tiga field wajib kosong. Handler HTML menghapus semua karakter nonangka dari harga sehingga masukan seperti `abc12` diterima. Validasi native perlu menguji nilai Rupiah sebagai integer positif dan menolak karakter yang tidak sah.
- Edit mengubah pilihan visual Tersedia/Terjual. Pemeriksaan formulir menunjukkan pilihan tersebut belum ikut terkirim sebagai field status. Detail menampilkan snackbar ubah berdasarkan parameter URL dan tombol tutup berfungsi.
- Klik Hapus memperbarui label menjadi Menghapus dan memberi tampilan nonaktif. Konfirmasi keluar dan sebagian frame kegagalan hanya memuat markup statis, tanpa validasi sesi atau perubahan data.
- Seluruh **31 kemunculan** tujuan lokal dari tautan dan action form mengarah ke tujuh target yang tidak ada dalam ekspor. Contohnya, tujuan `../katalog/Katalog.html` dan `../konfirmasi-hapus/KonfirmasiHapus.html` berbeda dari folder aktual yang berisi `code.html`. Kartu katalog juga menunjuk ke detail contoh yang sama.
- Foto eksternal gagal tampil di tiga frame Masuk. Folder `components/` yang dirujuk sistem desain tidak ada. Komponen yang tersedia dapat ditelusuri dari markup masing-masing frame.

## Keputusan untuk implementasi Android

1. Jadikan HTML acuan visual dan bangun rute dengan Navigation Compose. Gunakan lima layar utama, varian berbasis state, dan dialog di atas layar induk. Pesan sukses berasal dari hasil mutasi repository dan hanya ditampilkan sekali.
2. Buat resource sebelum layar. Gunakan Roboto, palet tetap dari sistem desain Stitch, margin 20 dp, radius utama 12 dp, dan target sentuh minimal 48 dp. Gunakan sistem bar dan insets Android yang sebenarnya, termasuk pada papan ketik. Pada lebar 360 dp dan font besar, izinkan baris katalog serta form menyesuaikan tinggi.
3. Bundel foto Login dari aset berlisensi yang tersedia lokal dan catat sumbernya. Jika foto belum tersedia, gunakan placeholder lokal dengan ukuran panel yang sama. Gunakan ikon jenis atau ikon ternak generik pada katalog. [Referensi foto dan ikon](REFERENSI-DESAIN-STITCH.md).
4. Pakai formulir hewan bersama. Pertahankan dropdown jenis dari Stitch dengan pilihan umum dan opsi Lainnya yang dapat diisi. Rute backend menerima `jenis` sebagai teks, sehingga nilai dari data lama yang berada di luar daftar pilihan harus tetap terbaca dan dapat disimpan. Gunakan dropdown status pada Tambah dan pilihan dua segmen pada Edit.
5. Tampilkan validasi field, proses menyimpan, dan kegagalan penyimpanan sesuai lifecycle aksi. Terapkan juga loading dan gagal pada Detail, gagal menyimpan pada Edit, serta gagal hapus dengan kesempatan mencoba lagi. Ini melengkapi transisi yang belum mempunyai frame khusus.
6. Mulai dari UI yang dapat diuji tanpa menunggu backend. Folder backend lokal kosong ketika diperiksa. Gunakan Preview dan fixture debug atau test yang terisolasi untuk memeriksa alur tanpa API. Penilaian integrasi REST dilakukan terpisah saat backend lokal siap.

Proyek Android yang tersedia masih berupa scaffold Compose. ADB mendeteksi Xiaomi fisik via USB dengan API 33, sementara konfigurasi awal Android memakai `minSdk = 37`. Role Android perlu menyelaraskan kompatibilitas dan membuktikannya dengan Gradle Sync, install, serta Run dari Android Studio. [Aturan Android Studio dan Xiaomi](AGENTS.md#android-studio-dan-xiaomi).
