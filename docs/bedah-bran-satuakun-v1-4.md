# Bedah Aplikasi Bran SatuAkun v1.4

Tanggal bedah: 22 Desember 2026.

Metode: analisis statis saja. Aplikasi tidak dipasang dan tidak dijalankan.

## Identitas File

- Nama file: `BranSatuAkun-v1.4_5_rusx.apk`
- Ukuran: 7,6 MB
- SHA-256: `deda674973d2e046faf75ce53a23481d74c499cc27412ff730d7991ee541f287`
- Package: `id.rifal.bransatuakun`
- Nama versi: `1.4`
- Version code: `5`
- Android minimum: API 28, yaitu Android 9
- Target Android: API 34, yaitu Android 14
- Ditandatangani skema APK Signature v2 dan v3, sertifikat `BRANSATU`

## Isi Paket

Paket hanya berisi 15 file:

- `AndroidManifest.xml`
- `classes.dex` sekitar 3,7 MB
- Library WireGuard untuk `arm64-v8a` dan `armeabi-v7a`
- Ikon aplikasi
- File tanda tangan

Tidak terlihat file iklan, analytics, atau tracking di dalam paket.

## Izin Aplikasi

Hanya empat izin yang diminta:

- `INTERNET`
- `ACCESS_NETWORK_STATE`
- `USE_BIOMETRIC`
- `USE_FINGERPRINT` untuk Android lama

Tidak ada izin kamera, mikrofon, lokasi, kontak, SMS, atau penyimpanan.

## Komponen Utama

- `MainActivity` sebagai layar utama.
- Sepuluh slot browser profil terpisah, `Slot0` sampai `Slot9`.
- Setiap slot berjalan di proses sendiri, `:profile0` sampai `:profile9`.
- Layanan VPN WireGuard resmi `GoBackend$VpnService`.
- Kelas `Crypto`, `Store`, `AiClient`, `TeamState`, dan `Wg`.

## Layanan yang Dikenali Aplikasi

Dari URL dan daftar package yang terlihat:

- Muse, ChatGPT, Gemini, Groq, OpenRouter, dan Google AI Studio
- Gmail dan Google
- Facebook, Instagram, TikTok, X, LinkedIn, YouTube, Telegram, MAX, dan PR.SOCIAL
- Proton VPN dan Windscribe untuk panduan VPN

## Fitur yang Terbukti dari Isi Aplikasi

- Banyak profil akun untuk tiap layanan.
- Sepuluh slot browser dengan proses terpisah.
- Brankas kata sandi yang dibuka sidik jari atau PIN.
- Impor konfigurasi WireGuard `.conf`.
- Antrean akun AI biasa tanpa API key, dengan salin prompt dan tempel jawaban manual.
- Klien AI memakai API Groq, OpenRouter, atau Gemini.
- Cek IP melalui `ipapi.co`.
- Backup aplikasi dimatikan, lalu lintas HTTP tanpa enkripsi dimatikan.

## Catatan Keamanan

- Izinnya ramping dan masuk akal untuk fungsi aplikasi.
- `allowBackup=False` dan `usesCleartextTraffic=False` adalah pilihan yang baik.
- Aplikasi sendiri menyatakan tidak ada iklan, analytics, tracking, anti-deteksi, fake timezone/locale, bypass region/kuota/verifikasi, atau auto-create akun.
- Pernyataan itu cocok dengan isi paket yang terlihat, tetapi analisis statis tidak membuktikan perilaku saat aplikasi berjalan.
- Brankas hanya ada di HP. Bila HP hilang/rusak atau aplikasi dihapus, isi brankas ikut hilang.
- Google sign-in di WebView bisa diblokir Google, jadi jalur aplikasi resmi/web resmi tetap penting.

## Yang Belum Terbukti

- Apakah sepuluh slot benar-benar terisolasi penuh untuk cookie, cache, dan storage WebView.
- Apakah login Google, Instagram, TikTok, dan Telegram berhasil di semua slot.
- Apakah VPN WireGuard tersambung stabil di HP Bran.
- Apakah brankas tetap aman setelah update aplikasi.
- Apakah notifikasi dan deep link tetap membuka slot yang benar.

## Pertanyaan untuk Bran

1. Versi 1.4 ini sudah terpasang dan dipakai di HP lu, atau masih file cadangan?
2. Slot profil yang paling sering bermasalah layanan apa: Google, Instagram, TikTok, Telegram, atau AI?
3. VPN WireGuard di aplikasi ini sudah pernah tersambung sukses, atau masih gagal?
4. Brankas sidik jari/PIN sudah pernah terkunci atau gagal dibuka?
5. Update berikutnya mau fokus ke mana: tambah slot, perbaiki login, perbaiki VPN, atau rapikan tampilan?
