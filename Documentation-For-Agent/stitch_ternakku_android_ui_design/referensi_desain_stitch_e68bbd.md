# Referensi Visual TernakKu untuk Stitch

Rancangan awal memakai pola daftar seperti buku pencatatan ternak. Per baris, pengguna melihat identitas, harga, dan status. Katalog langsung terbuka setelah login. Di form, label selalu terlihat dan satu kolom memudahkan pengisian di ponsel.

## Referensi UI minimalis

| Referensi | Yang bisa diterapkan di TernakKu |
| --- | --- |
| [Android Reply dalam panduan Material 3 Compose](https://developer.android.com/develop/ui/compose/designsystems/material3) | Screenshot contoh daftar dan detail. Ambil ritme jarak, hirarki nama dan metadata, serta perilaku satu panel pada ponsel. |
| [GSMA AgriTech UX Design Guidebook, contoh Esoko](https://www.gsma.com/solutions-and-impact/connectivity-for-good/mobile-for-development/wp-content/uploads/2025/10/AgriTech-UX-Design-Guidebook.pdf#page=32) | Screenshot form untuk petugas lapangan. Ambil label field yang selalu terlihat, urutan satu kolom, dan tombol simpan yang mudah ditemukan. |
| [Google Material Symbols](https://developers.google.com/fonts/docs/material_symbols) | Gunakan satu gaya ikon untuk pencarian, tambah, edit, hapus, visibilitas kata sandi, kembali, dan keluar. Aset ikon tersedia dengan lisensi Apache 2.0. |

## Referensi foto stok

| Referensi | Penempatan yang direkomendasikan |
| --- | --- |
| [Sapi di padang oleh Wolfgang Hasselmann, Unsplash](https://unsplash.com/photos/a-brown-cow-grazing-on-a-lush-green-field-mEgkSWF-wys) | Pilihan utama untuk panel foto Login. Crop horizontal dengan satu ternak sebagai fokus dan rumput sebagai ruang visual. |
| [Potret sapi cokelat, Pexels](https://www.pexels.com/photo/animal-portrait-of-a-brown-cattle-2581435/) | Contoh framing close-up dan fokus pada satu subjek. Referensi opsional untuk eksplorasi thumbnail mockup. |
| [Potret kambing oleh Nik, Unsplash](https://unsplash.com/photos/a-close-up-of-a-goat-on-a-farm-1rhm3C4vFGQ) | Alternatif referensi framing untuk jenis kambing. Pakai pada moodboard atau mockup saja. |

Gunakan halaman foto sumber untuk melihat dan mengambil foto dengan opsi yang tersedia. Simpan tautan dan atribusi aset yang benar-benar dipakai. [Lisensi Unsplash](https://unsplash.com/license), [lisensi Pexels](https://www.pexels.com/license/).

## Menggunakan referensi di Stitch

1. Buka [Google Stitch](https://stitch.google.com/) dan tempel [prompt utama dari log](../../PROMPT-LOG-TERNAKKU.md#p-002-prompt-utama-stitch).
2. Jika memakai lampiran, pilih gambar sapi di padang untuk suasana Login dan screenshot Reply untuk pola daftar. Gunakan contoh Esoko saat menyempurnakan form jika perlu. Stitch mendukung input gambar sebagai acuan desain. [Panduan Google Stitch](https://developers.googleblog.com/stitch-a-new-way-to-design-uis/).
3. Tinjau alur login sampai katalog dan kelengkapan CRUD. Periksa bahwa format Rupiah, label status, tanggal lahir opsional, dan dialog hapus sesuai prompt. Simpan tautan atau ekspor desain bersama rujukan prompt pada [log workspace](../../PROMPT-LOG-TERNAKKU.md).
