# Fitur Bran SatuAkun v1.4

Hasil bedah statis APK `id.rifal.bransatuakun` versionCode 5. Aplikasi tidak dipasang dan tidak dijalankan.

## 1. Akun dan Profil

- Tambah, edit, dan hapus profil akun.
- Satu layanan bisa punya banyak profil, misalnya Akun Muse 1, Akun Muse 2, Gmail 1, dan Gmail 2.
- Status profil On/Off.
- Buka halaman masuk atau daftar resmi layanan.
- Layanan bawaan yang terlihat: Muse, ChatGPT, Gemini, Gmail, Facebook, Instagram, TikTok, X, LinkedIn, YouTube, Telegram, MAX, dan PR.SOCIAL.
- Tambah layanan custom dengan URL masuk dan URL daftar HTTPS.

## 2. Browser Profil Terpisah

- Sepuluh slot browser, `Slot0` sampai `Slot9`.
- Setiap slot berjalan di proses sendiri, `:profile0` sampai `:profile9`.
- Hapus sesi browser per profil.
- Buka eksternal bila layanan menolak WebView, terutama Google/Gmail/Gemini/YouTube.

## 3. Brankas

- Simpan username dan kata sandi terenkripsi di HP.
- Buka brankas dengan sidik jari atau PIN.
- Salin username dan kata sandi.
- Kata sandi tidak diisi otomatis ke halaman web.
- Tidak ada sinkronisasi cloud, jadi isi brankas hilang bila HP hilang/rusak atau aplikasi dihapus.

## 4. Tim AI

- Hubungkan profil akun ke peran Peneliti, Programmer, Penulis, Pemeriksa, Penerjemah, Koordinator, atau custom.
- Satu profil hanya terhubung ke satu peran pada satu waktu.
- Mode API gratis: Groq, OpenRouter, dan Gemini.
- Satu prompt didispatch berurutan atau paralel.
- Hasil satu AI menjadi konteks AI berikutnya.
- Koordinator menggabungkan hasil semua peran menjadi jawaban akhir.
- Mode akun biasa tanpa API key: antrean manual salin prompt, kirim sendiri, tempel jawaban, lalu lanjut.
- Mode Hanya gratis menolak model berbayar dan berhenti saat kuota habis, tidak diam-diam beralih ke berbayar.
- API key dibuat sendiri oleh pengguna dan dimasukkan langsung di HP.

## 5. VPN

- VPN WireGuard bawaan dengan impor file `.conf`, termasuk panduan Proton Free.
- Config tersimpan terenkripsi.
- Hubungkan dan putuskan VPN dari aplikasi.
- Cek IP untuk verifikasi negara.
- Panduan Windscribe resmi sebagai alternatif.
- Hapus config WireGuard dari HP.

## 6. Keamanan dan Laporan Error

- Izin hanya internet, status jaringan, biometrik, dan sidik jari lama.
- Backup aplikasi dimatikan.
- Lalu lintas HTTP tanpa enkripsi dimatikan.
- Error modul ditampilkan di layar, bukan langsung force close.
- Laporan error bisa disalin dan tidak memuat kata sandi, API key, atau config VPN.
- Aplikasi menyatakan tidak ada iklan, analytics, tracking, anti-deteksi, fake timezone/locale, bypass region/kuota/verifikasi, atau auto-create akun.

## Belum Ada di v1.4

- Grup chat AI bersama tempat semua AI saling balas bebas dalam satu ruang chat.
- Pengiriman prompt otomatis ke akun Muse/ChatGPT biasa.
- Membaca email Gmail tanpa izin/API resmi.
- Sinkronisasi cloud brankas.
