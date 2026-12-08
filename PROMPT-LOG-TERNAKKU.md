# Log Prompt TernakKu

Log ini memuat teks lengkap prompt yang dipakai untuk mengerjakan proyek atau sudah dikirim ke agen atau alat. Draf yang belum dipakai dan percakapan konfirmasi tinggal di chat. Setiap entri membedakan prompt dari pemilik proyek dan prompt dari Agent. Model yang dicatat pada entri adalah model penulis. Model tujuan dicatat pada metadata penerima jika tersedia. Ketika aplikasi selesai, gunakan log ini sebagai sumber dokumen Word untuk MyKlass.

| ID | Tanggal WIB | Asal | Pengirim | Model penulis | Penerima |
| --- | --- | --- | --- | --- | --- |
| [P-001](#p-001-permintaan-proyek) | 8 Desember 2026 | Prompt dari Pemilik Proyek | Pemilik proyek | — | PM TernakKu |
| [P-002](#p-002-prompt-utama-stitch) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Google Stitch |
| [P-004](#p-004-aturan-resource) | 8 Desember 2026 | Prompt dari Pemilik Proyek | Pemilik proyek | — | PM TernakKu |
| [P-006](#p-006-prompt-android-versi-awal) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Role Android di OpenCode, model tujuan DeepSeek V4.1 Max |
| [P-007](#p-007-aturan-log-tunggal-dan-pengiriman-di-chat) | 8 Desember 2026 | Prompt dari Pemilik Proyek | Pemilik proyek | — | PM TernakKu |
| [P-011](#p-011-evaluasi-android-dan-pekerjaan-paralel) | 8 Desember 2026 | Prompt dari Pemilik Proyek | Pemilik proyek | — | PM TernakKu |
| [P-012](#p-012-provisioning-database-mysql) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Role Database |
| [P-013](#p-013-implementasi-backend-rest) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Role Backend |
| [P-014](#p-014-integrasi-android-dengan-backend) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Role Android |
| [P-015](#p-015-verifikasi-restart-mysql) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Role Database |
| [P-016](#p-016-verifikasi-run-android-studio) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Role Android |
| [P-017](#p-017-koreksi-jalur-verifikasi-ide) | 8 Desember 2026 | Prompt dari Agent | PM TernakKu | GPT-6 (Codex) | Role Android |

## P-001 Permintaan proyek

**Prompt dari Pemilik Proyek** · Pemilik proyek → PM TernakKu

**Tanggal** 8 Desember 2026

**Tujuan** Membaca PRD dan aturan UCP, menyusun pedoman agen dan prompt Stitch.

**Status** Dikerjakan melalui paket dokumentasi awal.

```text
Jadi begini saya ingin kamu mempersonalisasikan diri kamu adalah sebagai seorang PM dalam project PAM dengan nama application "TernakKu" dengan seluruh dokumentasi dan aturan nya sudah saya masukkan di dalam workspace ini pada folde "Dokumentation for Agent" di situ ada sebuah PRD singkat yang telah saya tuangkan serta aturan dalam bentuk PDF juga yang berisikan aturan keseluruhan yang sebelumnya saya ringkas dan saya masukkan ke dalam PRD. Selain itu untuk workingspace nya akan ada di dalam folder Application yang sudah saya bagi juga untuk back-end di folder back-end nanti nya dan juga untuk Application ada MobileApps (untuk MobileApps sudah saya generate via android studio).&#x20;



Setelah kamu memahami semua dokumentasi saya, dalam folder dokumentation for agent saya ingin kamu menambahkan .md secara keseluruhan untuk aturan untuk agent nya nanti nya di dalam folder tersebut karena saya ingin nanti nya di bikin sub agent di setiap role nya dan kamu yang bikin aturan" tersebut selain itu saya ingin masukkan beberapa aturan berikut ini&#x20;

1. Wajib menggunakan android studio
2. Wajib menggunakan Hp Xiaomi pada emulator yang sudah terhubung dengan adb
3. Setiap Prompting yang diberikan kepada agent dan subagent wajib terdokumentasi di dalam root woorkspace dalam bentuk .md terlebih dahulu yang nanti nya akan di convert ke dalam bentuk docx ketika sudah selesai apliakasi nya



Setalh itu semua pada saat ini saya ingin membuat terlebih dahulu design UI nya secera keseluruhan ke sticth maka dari itu berikan kepada saya prompting dan juga referensi aseet nya dengan kamu carikan referensi gambar minimalist dan simple UI di internet dan berikan bersamaan dengan prompting nya untuk ke stitch nanti nya
```

## P-002 Prompt utama Stitch

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Google Stitch

**Tanggal** 8 Desember 2026

**Tujuan** Membuat prototipe mobile lengkap.

**Status** Pemilik proyek memberikan ekspor desain Stitch. Teks persis yang dikirim ke Stitch belum diverifikasi. [Referensi visual](Documentation-For-Agent/REFERENSI-DESAIN-STITCH.md).

```text
Buat desain high-fidelity Android portrait bernama TernakKu untuk petugas peternakan yang mencatat dan memperbarui katalog ternak. Buat satu set layar material ringan yang terasa seperti buku pencatatan ternak. Gunakan Jetpack Compose Material 3 sebagai acuan komponen. Semua copy yang terlihat pengguna wajib dalam Bahasa Indonesia.

Landasan visual
- Gunakan viewport dasar sekitar 393 × 873 dp, dengan layout yang tetap muat pada lebar 360 dp. Sisakan status bar Android, navigation insets, serta ruang keyboard. Form dapat digulir.
- Gunakan tema terang dengan kanvas hijau nyaris putih #F4F7F3, permukaan #FFFFFF, hijau utama #214B39 dengan teks putih, teks utama #182720, teks sekunder #486156, dan pemisah #D6E1D8. Gunakan merah gelap #A32620 untuk aksi hapus dan pesan gagal. Gunakan latar hijau muda #DDEFE2 untuk “Tersedia”, serta latar abu kehijauan #E9EEEA untuk “Terjual”, keduanya dengan teks gelap.
- Pakai Roboto dengan hierarki 28 sp untuk judul utama, 22 sp untuk judul layar, 16 sp untuk isi, dan 14 sp untuk label atau metadata. Jarak tepi 20 dp, grid 4 dp, radius 12 dp, target sentuh minimum 48 dp, dan label eksplisit untuk ikon.
- Tampilkan perhatian visual pada baris ternak seperti kartu pencatatan. Thumbnail ikon jenis kecil, nama dan jenis di kiri, harga dan status di kanan jika cukup lebar. Pada lebar kecil, susun harga dan status di baris berikutnya. Pakai pemisah tipis, elemen datar, satu aksi utama yang jelas per layar, dan banyak ruang kosong.
- Ambil inspirasi ritme daftar dari Android Reply dan pola formulir lapangan dari contoh Esoko pada GSMA AgriTech UX Design Guidebook. Desain komponen dan identitas TernakKu secara orisinal.
- Foto sapi di padang hanya untuk panel sempit Login, dengan crop horizontal dan teks berada di luar foto. Tampilan katalog final memakai ikon jenis atau placeholder generik karena API tidak menyimpan foto per ternak. Utamakan keterbacaan dengan label status dan tekstual.

Layar dan interaksi

1. Masuk
   Wordmark TernakKu, judul “Masuk”, satu baris “Kelola katalog ternak Anda.” Field “Email” dan “Kata sandi”, kontrol tampilkan/sembunyikan kata sandi, dan tombol “Masuk”. Tampilkan validasi email, loading pada tombol, dan pesan “Email atau kata sandi salah.” pada varian login gagal. Saat sukses, buka Katalog.

2. Katalog ternak
   Top app bar “Katalog ternak”, menu tindakan dengan “Keluar”, field “Cari nama atau jenis”, serta tombol “Tambah ternak”. Pencarian hanya menyaring daftar yang sudah dimuat. Tampilkan beberapa contoh, termasuk “Sapi Lembu”, jenis “Sapi”, harga “Rp18.500.000”, status “Tersedia”, dan “Kambing Bima”, jenis “Kambing”, harga “Rp3.200.000”, status “Terjual”. Ketuk baris untuk membuka detail. Buat varian loading, kosong dengan CTA “Tambah ternak”, tidak ada hasil dengan “Hapus pencarian”, dan gagal memuat dengan “Coba lagi”.

3. Detail ternak
   Top app bar dengan kembali dan judul “Detail ternak”. Tampilkan nama, jenis, harga, tanggal lahir, dan status. Tanggal contoh “12 Agustus 2024” dan teks “Belum dicatat” jika kosong. Utamakan tombol “Edit ternak”. Tempatkan “Hapus ternak” sebagai aksi sekunder destruktif. Jika item sudah tidak tersedia di server, tampilkan “Data ternak tidak ditemukan” dengan tombol “Kembali ke katalog”.

4. Tambah ternak
   Form satu kolom dengan “Nama ternak”, “Jenis ternak” sebagai teks bebas, “Harga” dengan awalan Rp dan keyboard angka, “Tanggal lahir (opsional)” dengan pemilih tanggal, serta “Status” berisi “Tersedia” dan “Terjual”. Status awal “Tersedia”. Tombol “Simpan” tetap terjangkau saat keyboard terbuka. Buat state validasi per field, saat menyimpan, serta gagal simpan dengan isian tetap ada. Pada sukses, buka Katalog yang sudah dimuat ulang dan tampilkan snackbar “Ternak ditambahkan”.

5. Edit ternak
   Pakai pola form yang sama dengan nilai awal dari Detail. Gunakan tombol “Simpan perubahan”. Pada sukses, kembali ke Detail yang telah dimuat ulang dan tampilkan snackbar “Perubahan disimpan”. Kembali tanpa berhasil simpan tidak mengubah detail.

6. Konfirmasi hapus
   Dialog di atas Detail dengan judul “Hapus Sapi Lembu?” dan teks “Data ternak ini akan dihapus dari katalog.” Tombol “Batal” dan “Hapus”. Selama proses, cegah pengiriman ganda. Pada sukses, kembali ke Katalog dan tampilkan snackbar “Ternak dihapus”. Jika gagal, pertahankan konteks Detail dan tampilkan tindakan untuk mencoba lagi. Batal menutup dialog dan tetap di Detail.

7. Keluar dan sesi berakhir
   Saat “Keluar” dipilih, tampilkan dialog “Keluar dari TernakKu?” dengan “Batal” dan “Keluar”. Setelah keluar, kembali ke Masuk. Buat varian layar Masuk dengan pesan “Sesi berakhir. Masuk kembali untuk melanjutkan.” saat sesi ditolak API. Layar katalog tidak bisa dibuka dari tombol kembali setelah keluar atau sesi berakhir.

Pemetaan data dan batas fitur
- Login memakai email dan password. Katalog memakai nama, jenis, tanggal_lahir (opsional, format API YYYY-MM-DD), harga (integer Rupiah), serta status tersedia atau terjual. ID hanya dipakai untuk membuka, mengedit, dan menghapus item.
- Fokus pada prototipe Login dan CRUD katalog. Gunakan satu tujuan utama setelah Login. Hindari tab kosong, dashboard analitik, pendaftaran mandiri, lupa kata sandi, upload foto, pelacakan kandang, dan fitur penjualan tambahan.

Hasil yang diminta
- Buat frame bernama Masuk, Katalog, Detail, Tambah, Edit, Konfirmasi hapus, Konfirmasi keluar, dan Sesi berakhir. Tempatkan varian loading, kosong, validasi, dan error dekat frame induknya.
- Gunakan komponen berulang yang konsisten untuk app bar, baris ternak, chip status, input, tombol, dialog, dan snackbar. Tambahkan halaman kecil untuk token dan komponen jika tersedia.
- Hubungkan prototipe utama Masuk → Katalog → Detail → Edit → Detail, Katalog → Tambah → Katalog, Detail → Hapus → Katalog, serta Katalog → Keluar → Masuk. Perlihatkan juga bahwa Batal Hapus kembali ke Detail dan kegagalan simpan mempertahankan isian.
```

## P-004 Aturan resource

**Prompt dari Pemilik Proyek** · Pemilik proyek → PM TernakKu

**Tanggal** 8 Desember 2026

**Tujuan** Mewajibkan resource dan melarang hardcode.

**Status** Dimasukkan ke [aturan workspace](Documentation-For-Agent/AGENTS.md#resource-dan-larangan-hardcode).

```text
Sama tambahkan aturan untuk wajib memasukkan data" ke dlaam resource tidak boleh ada namnya hardcode
```

## P-006 Prompt Android versi awal

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Role Android di OpenCode, model tujuan DeepSeek V4.1 Max

**Tanggal** 8 Desember 2026

**Tujuan** Menugaskan pembuatan resource, komponen, serta UI sesuai Stitch.

**Status** Sudah dikirim ke Role Android menurut pemilik proyek. Isi lampiran cocok persis dengan teks P-006 di bawah. Gunakan [aturan pencatatan terbaru](Documentation-For-Agent/AGENTS.md#pencatatan-prompt-dan-serah-terima) sambil melanjutkan mandat ini. [Analisis 15 frame](Documentation-For-Agent/ANALISIS-UI-STITCH-TERNAKKU.md).

```text
Kamu adalah Role Android untuk TernakKu, tugas UCP 2 PAM. Implementasikan UI Android secara lengkap dari ekspor Stitch. Kerjakan resource terlebih dahulu, lanjutkan ke komponen bersama, lalu layar dan interaksi. Selesaikan perubahan kode dan verifikasinya pada sesi ini.

WORKSPACE DAN ACUAN

- Root workspace: /Users/user/Documents/Kuliah/SEMESTER-V/PAM/ucp2_pertemuan_ketigabelas
- Proyek Android yang sudah tersedia: Application/MobileApps/
- Paket aplikasi saat ini: com.nusadataindonesia.ucp2_pam. Gunakan proyek dan identitas paket existing.
- Baca Documentation-For-Agent/AGENTS.md, Documentation-For-Agent/PERAN-SUBAGEN.md bagian Android, dan Documentation-For-Agent/ANALISIS-UI-STITCH-TERNAKKU.md.
- Baca Documentation-For-Agent/stitch_ternakku_android_ui_design/ternakku_design_system.md dan inspeksi semua 15 folder */code.html di direktori itu. Sistem desain menyebut folder components yang tidak ikut diekspor. Ambil acuan komponen dari markup layar. Gunakan HTML sebagai acuan visual, dengan Kotlin dan Jetpack Compose Material 3 sebagai implementasi native.
- Baca ketentuan tugas dan PRD di Documentation-For-Agent bila diperlukan untuk memastikan keputusan yang menyentuh scope. Area perubahan implementasi adalah Application/MobileApps/. Pertahankan ekspor Stitch sebagai acuan dan serahkan perubahan REST API kepada Role Backend.
- Penugasan sudah dicatat sebagai P-006, dengan teks lengkap pada Markdown di root. Sebelum mengirim prompt turunan, follow-up, atau delegasi, simpan teksnya di Markdown root dan daftarkan pada PROMPT-LOG-TERNAKKU.md sesuai aturan proyek. Catat hasil penugasan P-006 setelah selesai tanpa menimpa teks prompt.

TAHAP 1 — RESOURCE DAN TEMA

1. Buka proyek existing melalui Android Studio. Periksa manifest, MainActivity, theme Compose, version catalog, SDK/JDK, AndroidX, dan perangkat dari adb devices -l. Xiaomi yang terakhir terlihat adalah model 21061119AG dengan Android 13/API 33 via USB. Verifikasi target aktual. Turunkan minSdk ke tingkat yang sesuai dengan API 33 dan dependensi, dengan perubahan build sekecil mungkin. Pertahankan compileSdk, targetSdk, AGP, namespace, dan applicationId existing selama kompatibel. Catat alasan jika penyesuaian lain diperlukan.
2. Siapkan res/values/strings.xml sebelum menulis layar. Isinya meliputi nama TernakKu, judul, field, label opsi, placeholder, CTA, error, status, snackbar, dan content description. Gunakan stringResource dan format resource untuk nilai dinamis, misalnya judul hapus memakai nama ternak, pesan pencarian tanpa hasil memakai kueri pengguna, dan format harga memakai hasil formatter. Gunakan plurals jika ada jumlah yang tampil. Nama, jenis, harga, tanggal lahir, dan status per ternak berasal dari state yang diberikan repository atau pengguna. Simpan opsi tampilan statis di resource dan petakan status kontrak ke bahasa UI.
3. Definisikan warna di res/values/colors.xml atau token tema terpusat dengan satu sumber nilai. Gunakan warna tetap dari ternakku_design_system.md, termasuk primary #214B39, onPrimary #FFFFFF, background #F4F7F3, surface #FFFFFF, onSurface #182720, onSurfaceVariant #486156, outlineVariant #D6E1D8, chip Tersedia #DDEFE2, chip Terjual #E9EEEA, error #A32620, serta pasangan warna error container dan snackbar. Pakai tema terang Stitch secara konsisten, termasuk saat dynamic color Android tersedia.
4. Definisikan spacing berulang, shape, dan tipografi di resource atau token tema. Gunakan Roboto bawaan Android, skala 28/22/16/14/12 sp menurut peran teks, grid 4 dp, margin 20 dp, radius utama 12 dp, dan target sentuh minimal 48 dp. Material 3 menjadi sumber styling komponen. Sesuaikan Android window dan system bar dengan tema terang.
5. Gunakan ikon lokal di drawable dan launcher asset di mipmap. Pertahankan visual wordmark dengan ikon daun, ikon ternak generik atau jenis, dan ikon aksi yang konsisten. Jika foto berlisensi dari referensi sudah tersedia, bundel sebagai aset drawable lokal dan catat asal serta lisensi. Foto Googleusercontent pada ketiga frame Masuk gagal dalam pemeriksaan. Gunakan placeholder lokal dengan proporsi panel foto yang sama bila aset pengganti belum tersedia. Aset runtime harus bekerja tanpa CDN, font remote, atau URL foto.
6. Pindahkan teks scaffold ke resource atau hapus scaffold jika telah digantikan. Konfigurasi build menyediakan nilai yang berbeda per lingkungan dan fixture menyediakan data contoh untuk Preview/debug/test. Kata sandi dan token adalah data sementara. Hindari menyimpannya ke resource, parameter navigasi, atau log. Selesaikan Sync sebelum tahap layar.

TAHAP 2 — KOMPONEN DAN ARSITEKTUR

- Gunakan Material 3, MVVM, Navigation Compose, UiState dari ViewModel, dan event UI. Pisahkan composable presentasi dari operasi repository. Pertahankan implementasi sederhana mengikuti struktur proyek yang ada.
- Pakai komponen yang sama untuk top bar, aksi utama dan destruktif, input berlabel dengan supporting text, banner, chip status, baris katalog, empty/error state, dialog, serta snackbar. Bagikan komponen form antara Tambah dan Edit. Letakkan tema, komponen, dan fitur pada paket yang mudah ditemukan.
- Gunakan state graf sesi untuk Masuk dan graf terlindung untuk Katalog, Detail(id), Tambah, dan Edit(id). Layar dan state khusus direpresentasikan melalui state/parameter, termasuk sesi berakhir dan item tidak ditemukan. Kedua konfirmasi muncul sebagai dialog di atas layar induk, sehingga Batal mempertahankan konteks.
- Kelola state layar dan operasi asinkron agar pengiriman ganda dicegah dari UI dan ViewModel. Pesan sukses ditampilkan sekali berdasarkan hasil operasi. Detail dan katalog menggunakan ID stabil. Sinkronkan daftar dan detail setelah mutasi berhasil.
- Terapkan edge-to-edge dengan system bar Android asli, padding insets yang tidak berlipat, dan IME handling. Form tetap dapat digulir dengan tombol simpan terjangkau. Pertahankan label aksesibilitas pada ikon interaktif dan status sebagai teks selain warna. Pada 360 dp dan font diperbesar, biarkan harga atau chip pindah baris saat nama panjang.

TAHAP 3 — LAYAR DAN INTERAKSI

1. Masuk, validasi gagal, dan sesi berakhir.
   Tampilkan wordmark dan panel foto sempit, judul Masuk, subjudul, Email dan Kata sandi, toggle kata sandi, dan tombol utama. Form produksi mulai kosong. Pakai keyboard email dan kata sandi yang sesuai. Validasi format email dan kata sandi kosong. Kesalahan input muncul di field. Saat request berjalan, nonaktifkan tombol dan tampilkan indikator Memproses. Kredensial ditolak menampilkan banner dan mengaktifkan kembali tombol. Bila sesi berakhir, tampilkan banner sesuai frame dan izinkan login ulang. Logout atau sesi kedaluwarsa membersihkan rute terlindung dari back stack. Setelah autentikasi berhasil, masuk ke Katalog dan hapus rute Masuk dari back stack.
2. Katalog, loading, kosong, gagal, dan hasil pencarian kosong.
   Top bar berisi judul dan aksi Keluar. State berisi data menampilkan search, Tambah ternak, dan daftar kartu. Setiap kartu punya ikon, nama, jenis, harga Rupiah, dan chip status. Ketuk kartu untuk membuka ID yang tepat. Pencarian menyaring nama dan jenis secara lokal dengan trim dan tanpa membedakan huruf besar-kecil. Gunakan kueri aktual di state tidak ada hasil. Hapus pencarian mengosongkan kueri dan menampilkan daftar lagi. Pada loading, gunakan input nonaktif, label progres, dan skeleton. State tanpa data awal menampilkan CTA Tambah ternak. State gagal memuat menampilkan Coba lagi yang mengulang operasi. Keluar membuka dialog. Tampilkan snackbar tambah atau hapus setelah berhasil.
3. Detail dan detail tidak ditemukan.
   Tampilkan kartu identitas, harga, jenis, tanggal lahir, status, tombol Edit ternak, dan outline merah Hapus ternak. Format harga seperti Rp18.500.000 dan tanggal detail seperti 12 Agustus 2024. Gunakan Belum dicatat untuk tanggal null. State item hilang menampilkan Kembali ke katalog. State jaringan gagal menyediakan Coba lagi dan dibedakan dari item hilang. Saat kembali dari Edit sukses, tampilkan data baru dan snackbar Perubahan disimpan.
4. Tambah dan validasi gagal.
   Siapkan nama, dropdown jenis, harga berawalan Rp dan keyboard angka, pemilih tanggal lahir opsional, serta dropdown status awal Tersedia. Opsi jenis dari desain adalah Sapi, Kambing, Domba, Kerbau, dan Lainnya. Bila memilih Lainnya, pengguna dapat mengisi jenis sebagai teks sesuai kontrak. Nama dan jenis wajib terisi. Harga harus berupa integer Rupiah positif dalam rentang model dan input dengan huruf atau format ambigu harus ditolak. Tanggal boleh kosong dan dapat dihapus sesudah dipilih. Pakai format tanggal API yyyy-MM-dd bila diperlukan. Tekan Simpan untuk menampilkan validasi field atau mengirim perubahan. Gunakan komponen yang sama pada keadaan gagal dan pertahankan isian. Kembali ke Katalog dan tampilkan snackbar hanya setelah hasil sukses.
5. Edit.
   Muat record sesuai ID dan prefill seluruh field dari repository. Gunakan dropdown jenis yang mampu mempertahankan jenis lama di luar pilihan serta kontrol status dua segmen dengan indikator terpilih. Simpan perubahan harus menyertakan status terpilih. Terapkan validasi dan perilaku gagal simpan yang sama dengan Tambah. Back sebelum sukses kembali ke Detail tanpa mengubah data. Pada sukses, perbarui Detail dan daftar.
6. Konfirmasi hapus.
   Buat dialog dengan nama ternak dari state, Batal, dan aksi merah Hapus. Batal kembali ke Detail tanpa mutasi. Saat diproses, tombol menampilkan Menghapus dan pengiriman ulang dicegah. Jika gagal, tetap di Detail atau dialog dengan konteks serta kesempatan mencoba lagi. Pada sukses, kembali ke Katalog, perbarui daftar, dan tampilkan snackbar.
7. Konfirmasi keluar.
   Buat dialog di atas Katalog. Batal mempertahankan daftar, posisi, dan kueri. Keluar mengakhiri sesi dan membuka Masuk dengan state yang bersih. Periksa tombol Back Android.

TAHAP 4 — DATA, DEMO, DAN BATAS INTEGRASI

- Gunakan model dan batas repository yang sesuai kontrak backend. Referensinya ada di PERAN-SUBAGEN.md. Login memakai email dan password, sukses mengembalikan token dan user di tingkat atas. Rute katalog memakai ID, nama, jenis, harga, status, tanggal_lahir, serta JWT Bearer saat API terhubung. Status wire adalah tersedia atau terjual.
- Jika implementasi backend yang relevan sudah disediakan di workspace dan dapat dipakai, manfaatkan wiring Android yang tersedia. Bila backend belum siap, selesaikan seluruh UI melalui Preview dan repository fixture khusus debug/test untuk alur login, CRUD, dan state gagal. Aktivasi mode demo harus eksplisit dan hanya tersedia pada build debug. Data contoh berasal dari fixture, termasuk data transaksi CRUD selama demo. Build biasa memakai jalur data sebenarnya bila dikonfigurasi dan perlu memiliki state ketidaktersediaan yang jelas bila integrasi masih menunggu. Laporkan hasil demo dan hasil uji REST secara terpisah.
- Gunakan SnackbarHost dan hasil operasi native. Ekspor memakai tautan HTML yang rusak, hardcoded contoh, serta parameter toast di URL. Gantikan perilaku itu dengan operasi repository dan navigasi native. Pencarian, pilihan status, validasi, dan toggle password harus dapat dipakai pada semua state yang relevan.

TAHAP 5 — VERIFIKASI DAN SERAH TERIMA

- Jalankan Gradle Sync dan Run konfigurasi Android dari Android Studio pada Xiaomi yang terdeteksi ADB. Pastikan versi Android dan API perangkat, bahwa target dipilih di Android Studio, APK bisa dipasang, dan aplikasi terbuka. Jika lingkungan hanya mengizinkan pemeriksaan CLI, laporkan bukti CLI secara terpisah dan status verifikasi Android Studio yang masih tertunda. Verifikasi model dan jenis target sebelum menyebutnya emulator.
- Jalankan build debug, unit test yang relevan, dan lint dengan Gradle wrapper. Tambahkan pengujian fokus bila diperlukan untuk menangkap regresi pencarian, validasi harga/draft, data status mutasi, atau pemulihan sesi.
- Uji login salah dan benar, tampil/sembunyikan kata sandi, pencarian hingga nol dan reset, katalog kosong, loading, coba lagi, buka detail sesuai ID, tambah dengan dan tanpa tanggal, edit status, harga invalid, simpan gagal dengan draft utuh, batal hapus dan hapus sukses, gagal hapus, data hilang, keluar, sesi berakhir, dan Back Android. Periksa dialog dan snackbar, compact width, font besar, scrolling form, serta keyboard yang sedang terbuka.
- Audit resource sebelum penyerahan. Periksa semua teks user-facing termasuk deskripsi aksesibilitas, nilai visual yang diduplikasi, resource aset, konfigurasi lingkungan, dan pemisahan fixture. Laporkan cakupan terhadap semua 15 frame, sumber foto atau placeholder, file utama yang berubah, langkah menjalankan build, perintah dan hasil verifikasi, serta bukti Run atau penghambat yang ada. Catat hasil ke P-006 tanpa menimpa teks prompt.
```

### Hasil implementasi dan verifikasi P-006

**Pelaksana** Role Android di OpenCode, model DeepSeek V4.1 Flash Free. **Tanggal** 8 Desember 2026.

**Status** Implementasi selesai di `Application/MobileApps/`. Paket `com.nusadataindonesia.ucp2_pam` dan `applicationId` tidak berubah. Seluruh teks UI berada di `strings.xml`, warna di `colors.xml`, sedangkan spacing, radius, ukuran, dan tipografi memakai token tema. Foto Masuk memakai ilustrasi vektor lokal; ikon memakai vektor Material Symbols (Apache 2.0) yang dibundel, tanpa URL atau CDN saat runtime.

**Cakupan 15 frame Stitch** Masuk, Masuk validasi gagal, Katalog, Katalog loading, Katalog gagal memuat, Katalog kosong, Katalog tidak ada hasil, Detail, Detail tidak ditemukan, Tambah, Tambah validasi gagal, Edit, Konfirmasi hapus, Konfirmasi keluar, dan Sesi berakhir. Semua frame memiliki `@Preview` khusus debug di `app/src/debug/java/com/nusadataindonesia/ucp2_pam/ui/previews/StitchFramePreviews.kt`. Verifikasi perangkat mencakup Masuk, validasi Masuk, Katalog, loading, tidak ada hasil, Detail, Detail gagal memuat, Tambah, validasi Tambah, Edit, konfirmasi hapus, konfirmasi keluar, dan sesi berakhir. Katalog kosong serta Katalog gagal memuat diverifikasi melalui Preview karena mode demo selalu menyediakan fixture.

**Build, test, dan lint**

- `./gradlew :app:assembleDebug` berhasil. APK: `Application/MobileApps/app/build/outputs/apk/debug/app-debug.apk`.
- `./gradlew :app:testDebugUnitTest` berhasil, 37 test lulus tanpa kegagalan. Cakupan: validasi harga, validasi login, validasi form, pencarian, format Rupiah/tanggal, pemetaan status wire, manajer sesi, dan CRUD repository demo.
- `./gradlew :app:lintDebug` berhasil tanpa error. Peringatan tersisa hanya pembaruan versi dependency/AGP yang sengaja dipertahankan.
- `./gradlew :app:assembleRelease` berhasil. `BuildConfig` release berisi `DEMO_MODE=false` dan `API_BASE_URL` kosong, sehingga build release memakai jalur REST dan menampilkan state layanan belum tersedia sampai URL diisi.
- Debug demo aktif eksplisit melalui `ternakku.demo=true`; fixture dan repository demo hanya ada di source set `debug`.

**Verifikasi perangkat (bukti CLI)** Xiaomi `21061119AG`, Android 13/API 33, 1080x2400, 440 dpi, serial `105397ba0507`. Perangkat fisik, bukan emulator. Dipasang dan dijalankan melalui adb. Alur yang diverifikasi: login salah dan benar, tampil/sembunyikan kata sandi, pencarian hingga nol dan reset, detail sesuai ID, edit status, tambah dengan harga invalid, tipe kustom, tanggal, dan status, batal hapus, hapus sukses, keluar, Back Android, snackbar sekali jalan, dialog, keyboard terbuka, lebar 360 dp, serta font 1,3x. Dua cacat yang ditemukan saat uji sudah diperbaiki: chip status yang membungkus vertikal pada 360 dp dan tombol reset pencarian yang tertutup keyboard. Tombol hapus kata kunci di dalam kolom pencarian juga ditambahkan.

**Hasil REST terpisah** Diuji dengan server mock lokal `127.0.0.1:3001` melalui `adb reverse` dan build debug `-Pternakku.demo=false -Pternakku.apiBaseUrl=http://127.0.0.1:3001/`. Token demo lama ditolak `401`, aplikasi menampilkan banner "Sesi berakhir. Masuk kembali untuk melanjutkan." dengan tumpukan layar login yang bersih. Login `200` membuka katalog hasil `GET /api/v1/hewan`; detail `GET /api/v1/hewan/1` tampil; tambah mengirim `POST` dan menerima `201`; edit mengirim `PUT` dan menerima `200`; hapus mengirim `DELETE` dan menerima `200`; setiap mutasi diikuti muat ulang daftar. Saat server dimatikan, login menampilkan "Tidak dapat terhubung ke server"; setelah server hidup kembali, login berhasil. APK final dikembalikan ke build demo default dan data aplikasi dibersihkan agar mulai dari layar Masuk.

**Berkas utama** `ui/navigation/TernakKuNavHost.kt`, `ui/AppRoot.kt`, layar dan ViewModel di `ui/login`, `ui/catalog`, `ui/detail`, `ui/form`, komponen bersama di `ui/components`, tema di `ui/theme`, repository di `data/`, fixture demo di `src/debug`, serta test di `src/test` dan `src/testDebug`.

**Yang masih tertunda** Run melalui konfigurasi Android Studio belum dapat diotomasi dari lingkungan CLI ini; bukti pemasangan dan interaksi di atas berasal dari adb. Build release perlu diisi URL backend sebelum dipakai, dan data demo kembali ke fixture setiap proses aplikasi dimulai ulang.

## P-007 Aturan log tunggal dan pengiriman di chat

**Prompt dari Pemilik Proyek** · Pemilik proyek → PM TernakKu

**Tanggal** 8 Desember 2026

**Tujuan** Memusatkan teks prompt, mencatat asal dan model agen, serta mengirim prompt langsung di chat.

**Status** Diterapkan di log ini dan [aturan workspace](Documentation-For-Agent/AGENTS.md#pencatatan-prompt-dan-serah-terima).

```text
Jadi begini di dalam Prompt log itu seharusnya langsung menampilkan text isi prompting nya jangan di arahkan ke dir nya, selain itu misalkan ada prompting dari Role (agent) bukan saya itu tuliskan kalo itu adalah prompting dari Agent Dan sebutkan model Agent tersebut, Masukkan ke dalam aturan workspace ini. serta di dalam root space hanya berisikan 1 file .md yang merupakan log prompting saja, Misalkan kamu memberikan kepada saya sebuah prompting atau saya meminta sebuah prompting kamu berikan kepada saya langsung di chat ini jangan di bikin file di dalam workspace
```

## P-011 Evaluasi Android dan pekerjaan paralel

**Prompt dari Pemilik Proyek** · Pemilik proyek → PM TernakKu

**Tanggal** 8 Desember 2026

**Tujuan** Evaluasi P-006, aturan commit parsial, dan integrasi Database, Backend, serta Android.

**Status** PM memverifikasi 15 Preview debug, build konfigurasi Android API 33, artefak debug dan release, serta hasil awal 37 tes tanpa kegagalan. UI P-006 siap diintegrasikan. Uji mock lama belum menjadi bukti backend nyata. Role Database, Backend, dan Android ditugaskan paralel melalui P-012, P-013, dan P-014.

```text
Analisa hasil laporan tersebut serta analisa hasil pekerjaan nya serta saya ingin, setiap kali pekerjaan di setiap agent wajib melakukan commit secara parsial, setiap perubahan code yang di lakkukan di bikin commit. Masukkan ke dalam aturan serta berikan kepada prompting lanjutan apakah Android sudha selesai? Misalkan sudah Mulai memberikan pekerjana untuk DB dan juga BE serta misalkan sudah langsung suruh Android Melakukan integrasi nya dengan API nya dan wajib menggunakan Sub Agent Sekaligus untuk develop nya yang sekarang dan setiap prompting sub agent pastikan masuk ke dalam Log Prompting.
```

## P-012 Provisioning Database MySQL

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Role Database

**Tanggal** 8 Desember 2026

**Tujuan** Menyiapkan MySQL terisolasi untuk pengembangan.

**Status** MySQL 9.6.0 berjalan pada `127.0.0.1:3307`. Akun aplikasi dapat memakai tabel `Accounts` dan `Hewans` pada skema tugas, sementara akses ke skema sistem ditolak. Commit provisioning `7b3a517` dan panduan `f4b7c0a` sudah masuk branch `backend` melalui `b0525d2`. Instance MySQL yang sudah ada pada port 3306 tetap berjalan.

```text
Kamu Role Database TernakKu. Kerja di /Users/user/.codex/worktrees/ternakku-database/ucp2_pertemuan_ketigabelas pada branch ternakku/db-setup. Scope commit hanya Application/Back-End/database/. Baca aturan dan peran dari workspace utama. Siapkan MySQL lokal terisolasi untuk dua model Sequelize Account dan Hewan. MySQL existing memakai port 3306, jadi gunakan instance dan datadir khusus pada 127.0.0.1:3307 jika kosong, dengan binary MySQL Homebrew sebagai jalur utama karena Docker daemon tidak tersedia. Jaga database existing dan gunakan data sintetis. Siapkan langkah pengulangan yang ringkas, akun database dengan akses hanya ke skema tugas, dan verifikasi koneksi menggunakan akun aplikasi. Simpan kredensial di /tmp/ternakku-live.wXetwz/database.env dengan izin privat dan format dotenv DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD. Beri tahu PM serta Role Backend saat siap tanpa mengirim nilai rahasia. Selaraskan provisioning dengan sequelize dan hindari pengubahan schema otomatis destruktif. Commit parsial pada setiap perubahan koheren yang kamu kerjakan, lalu laporkan hash dan bukti. Rekam prompt tambahan yang benar-benar dikirim di log utama melalui PM sebelum pengiriman agar log tunggal tidak bertabrakan. Pertahankan layanan lokal siap dipakai untuk integrasi.
```

## P-013 Implementasi Backend REST

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Role Backend

**Tanggal** 8 Desember 2026

**Tujuan** Menyiapkan starter API kompatibel dengan Android dan MySQL lokal.

**Status** Express berjalan pada `127.0.0.1:3087` dengan Sequelize dan MySQL. Backend commit `d38a126`, `5f59d58`, `b144e59`, `87d16bc`, `e9ed3c4`, `202ed50`, dan `0f9d994`. PM menjalankan ulang `npm test` pada checkout final dan keenam tes lulus. Uji independen memeriksa health 200, token hilang 401, token ditolak 403, harga nol 400, login, CRUD, dan 404 sesudah hapus. Query MySQL langsung mengonfirmasi hasil tambah, edit, hapus, dan tanggal nullable.

```text
Kamu Role Backend TernakKu. Kerja di /Users/user/.codex/worktrees/ternakku-backend/ucp2_pertemuan_ketigabelas pada branch backend, dalam Application/Back-End/ kecuali database/ milik Role Database. Ambil source starter PascalPPshaa/ternak-be sesuai PDF tanpa membawa riwayat upstream atau .env yang dilacaknya. Commit import source bersih sebagai checkpoint, kemudian commit parsial setiap perubahan API, konfigurasi, atau pengujian yang koheren. Pakai Express, Sequelize, MySQL, dan kompatibilitas Android existing /api/v1. Butuh login email/password dengan token dan user top-level, proteksi JWT untuk seluruh CRUD hewan, 404 untuk item tidak ada, validasi harga integer positif, status tersedia/terjual, dan tanggal opsional, serta respons error yang aman. Pertahankan jalur registrasi starter untuk menyediakan akun uji. Gunakan MySQL terisolasi dari Role Database melalui /tmp/ternakku-live.wXetwz/database.env. Sediakan dokumentasi konfigurasi tanpa rahasia, hindari alter/force pada startup rutin, jalankan API asli pada 127.0.0.1:3087 dan verifikasi health, validasi serta login dan CRUD terhadap MySQL. Buat akun uji sintetis dengan kredensial hanya di /tmp/ternakku-live.wXetwz/android-test.env berizin privat. Beri tahu PM dan Role Android saat endpoint siap, tanpa menuliskan rahasia ke log. Tinggalkan layanan berjalan dan laporkan hash serta bukti. Prompt tambahan yang benar-benar dikirim harus dicatat terlebih dahulu melalui PM di log utama.
```

## P-014 Integrasi Android dengan Backend

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Role Android

**Tanggal** 8 Desember 2026

**Tujuan** Menghubungkan UI P-006 ke API dan memverifikasi alur pada Xiaomi.

**Status** Integrasi lulus pada Xiaomi fisik 21061119AG, Android API 33, dengan Express dan MySQL nyata. Bukti ADB mencakup penolakan token lama, login, katalog, tambah, detail, data tetap ada setelah proses aplikasi dimulai ulang, edit, batal hapus, hapus, 404 sesudah hapus, dan keluar. Login berhasil kembali setelah backend memakai dependensi final. Android commit `ef4efec` untuk URL REST invalid, `7712eac` untuk konfigurasi lokal IDE, dan `221e1f5` untuk validasi nama serta jenis maksimal 255 karakter sesuai API. Build debug dan release berhasil, 40 tes unit lulus, dan lint tanpa error. Debug lokal memakai REST dengan ADB reverse port 3087. Build release tetap memerlukan URL backend untuk dijalankan di luar setup lokal.

**Bukti Android Studio** Sync selesai 14.46.14 WIB. Log Run pada 14.48.29–14.48.33 WIB mencatat konfigurasi `app` memasang APK dan membuka `MainActivity` pada Xiaomi. PM juga mengonfirmasi aktivitas tersebut berada di foreground. Bukti ini terpisah dari alur CRUD yang dijalankan melalui ADB.

```text
Kamu Role Android TernakKu untuk tahap integrasi API. Kerja di proyek existing Application/MobileApps/ pada branch main di workspace utama. Pertahankan UI P-006 dan resource tanpa hardcode. Audit jalur ApiHewanRepository dan konfigurasi Gradle terhadap kontrak Express. Sambil Backend dan Database disiapkan, perbaiki cacat integrasi yang terbukti dan jalankan build/lint/test Android. Pakai commit parsial untuk setiap perubahan koheren dan stage hanya file Android milikmu. Saat Role Backend mengonfirmasi API asli di 127.0.0.1:3087 dan akun sintetis dalam /tmp/ternakku-live.wXetwz/android-test.env, aktifkan REST dengan ternakku.demo=false dan base URL dari konfigurasi build, lalu sambungkan Xiaomi API 33 dengan adb reverse port tersebut. Verifikasi Login → Katalog → Tambah → Detail → Edit → Hapus → Keluar pada backend dan MySQL nyata, termasuk sesi ditolak dan persistensi data jika dapat dibuktikan. Coba Gradle Sync dan Run nyata melalui Android Studio pada Xiaomi, selama akses UI memungkinkan, dan pisahkan bukti Run tersebut dari install/launch ADB. Hindari menghapus data atau pengaturan perangkat yang tidak terkait. Pertahankan release REST dan fixture debug terpisah. Laporkan hash, bukti, dan kendala. Catat prompt tambahan yang benar-benar dikirim melalui PM sebelum pengiriman; jaga teks P-006 tetap utuh.
```

## P-015 Verifikasi restart MySQL

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Role Database

**Tanggal** 8 Desember 2026

**Tujuan** Membuktikan runtime yang sudah memiliki data dapat dijalankan ulang.

**Status** Commit `99d2804` menerapkan restart dengan datadir, port, dan kredensial yang sama. Uji port 3309 menunjukkan baris sintetis tetap tersimpan setelah stop dan start. Instance uji telah dihentikan. Commit terintegrasi pada `b0525d2`.

```text
Lanjutkan Role Database di worktree yang sama. Review PM menemukan dokumentasi menyediakan perintah shutdown tetapi script menolak runtime directory yang sudah berisi data. Sediakan cara menjalankan ulang instance yang telah diprovisioning dengan data lama tetap utuh, tanpa menyentuh instance integrasi aktif. Verifikasi siklus start → tulis data sintetis → stop → start lagi pada instance kedua dengan port dan direktori sementara berbeda, lalu hentikan hanya instance uji kedua. Buat commit parsial khusus perbaikan ini dan laporkan hash serta bukti.
```

## P-016 Verifikasi Run Android Studio

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Role Android

**Tanggal** 8 Desember 2026

**Tujuan** Menjalankan konfigurasi Android Studio melalui menu native pada Xiaomi.

**Status** Jalur otomatisasi ini dikoreksi melalui P-017. Role Android kemudian menyelesaikan Sync dan Run melalui kontrol native yang tersedia.

```text
Lanjutkan verifikasi Android Studio pada penugasan P-014 memakai menu native jika CUA terhalang. PM sudah membuktikan macOS System Events dapat membaca jendela project Ucp2-PAM dan menemukan menu File → Sync Project with Gradle Files serta Run → Select Device dan Run 'app'. Gunakan jalur itu untuk memilih Xiaomi, sinkronisasi, dan menjalankan konfigurasi app. Gunakan konfigurasi lokal yang diabaikan Git bila perlu agar Run memakai API asli; setiap perubahan kode konfigurasi harus punya commit parsial dan bukti. Catat bukti terpisah dari adb dan hindari mengganggu perangkat lain.
```

## P-017 Koreksi jalur verifikasi IDE

**Prompt dari Agent** · PM TernakKu (GPT-6 (Codex)) → Role Android

**Tanggal** 8 Desember 2026

**Tujuan** Memisahkan bukti CLI dan IDE sesuai akses perangkat yang tersedia.

**Status** Role Android menjalankan Sync dan Run dari proyek Ucp2-PAM melalui Android Studio. PM membaca bukti pemasangan dan pembukaan aplikasi pada Xiaomi di log IDE. Waktu dan hasil tercatat pada P-014.

```text
Koreksi P-016. Gunakan jalur Android Studio dan kontrol perangkat yang diizinkan lingkungan, tanpa mengandalkan System Events untuk tindakan UI jika petunjuk alat melarangnya. Utamakan pembuktian integrasi API asli melalui ADB dan catat Sync atau Run dari Android Studio sebagai terverifikasi hanya jika benar-benar bisa dilakukan. Laporkan keterbatasan yang spesifik jika GUI tetap tidak tersedia.
```

## Format entri berikutnya

- ID dan tanggal WIB.
- Asal prompt, nama atau peran penulis, model penulis untuk prompt dari Agent, serta penerima dan model tujuan jika diketahui.
- Tujuan dan status, termasuk rujukan hasil atau aset bila ada.
- Teks prompt lengkap dalam blok yang bisa disalin.
