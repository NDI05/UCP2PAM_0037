---
name: "TernakKu — Design System"
description: "Sistem desain Material 3 ringan untuk aplikasi pencatatan katalog ternak Android TernakKu dengan tema terang hijau lapangan dan tipografi Roboto."
---

## Overview

TernakKu adalah aplikasi pencatatan katalog ternak untuk petugas peternakan yang bekerja di lapangan. Antarmuka dirancang menyerupai buku catatan ternak yang rapi, tenang, dan mudah dipindai pada layar ponsel Android portrait (393 × 873 dp, tetap muat pada 360 dp). Pendekatan visual mengikuti **Corporate / Modern (Material 3 Compose)** yang dipadukan dengan **Minimalism** fungsional: permukaan datar, pemisah tipis, satu aksi utama yang jelas per layar, serta banyak ruang kosong agar petugas dapat membaca identitas, harga, dan status ternak dengan cepat tanpa gangguan dekoratif.

## Colors

Palet warna menggunakan tema terang dengan kanvas hijau nyaris putih sebagai latar utama dan permukaan putih bersih untuk kartu pencatatan serta formulir. Hijau hutan gelap digunakan untuk aksi utama, sedangkan merah gelap menandai aksi hapus destruktif dan pesan gagal. Status ketersediaan dibedakan lewat chip bernuansa hijau muda dan abu kehijauan dengan teks gelap yang kontras.

- **Primary:** Hijau hutan `#214B39` dengan teks putih `#FFFFFF` untuk tombol utama, fokus input aktif, dan aksen merek.
- **Background & Surface:** Kanvas `#F4F7F3` dan permukaan `#FFFFFF` dengan teks utama `#182720`, teks sekunder `#486156`, serta garis pemisah `#D6E1D8`.
- **Status & Destructive:** Latar `#DDEFE2` untuk status "Tersedia", latar `#E9EEEA` untuk status "Terjual", dan merah gelap `#A32620` untuk aksi hapus maupun pesan error.

```yaml
colors:
  primary: "#214B39"
  on-primary: "#FFFFFF"
  primary-container: "#DDEFE2"
  on-primary-container: "#182720"
  secondary-container: "#E9EEEA"
  on-secondary-container: "#182720"
  background: "#F4F7F3"
  on-background: "#182720"
  surface: "#FFFFFF"
  on-surface: "#182720"
  surface-variant: "#E9EEEA"
  on-surface-variant: "#486156"
  outline: "#486156"
  outline-variant: "#D6E1D8"
  error: "#A32620"
  on-error: "#FFFFFF"
  error-container: "#FFEDEA"
  on-error-container: "#690004"
  inverse-surface: "#182720"
  inverse-on-surface: "#F4F7F3"
  scrim: "#000000"
```

## Typography

Seluruh antarmuka menggunakan keluarga huruf **Roboto** untuk konsistensi Android Material 3 Compose dan keterbacaan tinggi di luar ruangan. Ikon menggunakan **Material Symbols Outlined** dengan label aksesibilitas eksplisit.

```yaml
typography:
  headline-lg:
    fontFamily: "Roboto"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Roboto"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: 0px
  title-md:
    fontFamily: "Roboto"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0.15px
  body-lg:
    fontFamily: "Roboto"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0.15px
  body-md:
    fontFamily: "Roboto"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0.25px
  label-lg:
    fontFamily: "Roboto"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Roboto"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.4px
```

## Layout & Spacing

Tata letak mengikuti **Fluid Grid** satu kolom untuk ponsel Android portrait (393 × 873 dp, responsif hingga 360 dp) dengan **grid dasar 4 px** dan **margin tepi 20 px**. Setiap elemen interaktif memenuhi target sentuh minimum **48 px** agar nyaman digunakan petugas di lapangan. Area atas menyisakan status bar Android dan area bawah menyisakan navigation insets serta ruang keyboard agar formulir tetap dapat digulir.

```yaml
spacing:
  grid-1: 4px
  grid-2: 8px
  grid-3: 12px
  grid-4: 16px
  page-margin: 20px
  grid-6: 24px
  grid-8: 32px
  touch-target: 48px
```

## Elevation & Depth

Sistem ini memakai strategi **Low-contrast outlines** dan permukaan datar. Tidak ada bayangan berat atau efek blur. Pemisahan hierarki dicapai melalui kontras antara kanvas `#F4F7F3` dan permukaan kartu `#FFFFFF` dengan garis pemisah tipis `#D6E1D8` (1 px). Hanya dialog konfirmasi dan snackbar yang memakai scrim gelap halus atau permukaan terangkat minimal.

## Shapes

Sudut membulat menggunakan radius utama **12 px** untuk kartu pencatatan, kolom input, dan tombol utama, sehingga terasa ramah namun tetap presisi seperti buku catatan modern. Chip status memakai sudut membulat penuh (`9999px`) atau kapsul lembut agar mudah dibedakan dari tombol aksi.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 12px
  lg: 16px
  full: 9999px
```

## Motion & Micro-interaction

Gerakan bersifat cepat dan fungsional tanpa animasi dekoratif. Perubahan status tombol dan fokus input berlangsung seketika, sedangkan dialog dan snackbar muncul dengan perlambatan halus.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Nada suara:** Lugas, ringkas, dan membantu seperti buku catatan kerja. Hindari kata-kata promosi atau istilah teknis yang tidak perlu.
- **Bahasa & Kapitalisasi:** Seluruh copy antarmuka wajib dalam Bahasa Indonesia menggunakan *sentence case* untuk judul layar, label field, tombol, dan pesan status (kecuali nama diri ternak atau kata "Rp").
- **Label aksi:** Gunakan kata kerja yang jelas atas hasilnya, seperti `Masuk`, `Tambah ternak`, `Simpan`, `Simpan perubahan`, `Edit ternak`, `Hapus ternak`, `Keluar`, dan `Coba lagi`.
- **Format data:** Harga selalu memakai format Rupiah tanpa spasi setelah Rp dan pemisah ribuan titik (`Rp18.500.000`). Tanggal memakai format Indonesia lengkap (`12 Agustus 2024`) atau `Belum dicatat` jika kosong.
- **Pesan error & kosong:** Selalu jelaskan apa yang terjadi dan beri satu langkah lanjutan yang jelas (misalnya `Coba lagi`, `Hapus pencarian`, atau `Kembali ke katalog`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Modal** → `@components/modal.html` — `modal-standard`, `modal-alert`, `modal-drawer`
- **Toast** → `@components/toast.html` — `toast-success`
