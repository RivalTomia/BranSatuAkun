# Bran SatuAkun

Aplikasi Android kantor AI Bran: grup chat banyak akun AI, WebView per akun, brankas, budget token, dan VPN WireGuard.

## Fitur

- 👑 Bran sebagai atasan, satu Admin/Koordinator, dan pegawai AI dalam grup chat seperti WhatsApp.
- 💬 Mention `#Nama`, `@Nama`, `#semua`, serta kata kunci `kalian`, `klian`, dan `semua` dari Bran untuk memanggil semua anggota yang siap menjawab masing-masing.
- ↩️ Reply seperti WhatsApp, album banyak foto/video/file dengan caption, voice note, dan format chat rapi.
- 🌐 Akun WebView tanpa batas jumlah dari aplikasi, sesi login terisolasi dan persisten per akun.
- 🧩 Balasan otomatis memakai API Groq, Gemini, dan OpenRouter dalam satu pegawai dengan routing otomatis dan fallback provider.
- 📥 Impor Memori Akun manual per pegawai lewat prompt salin/tempel atau file `.md`/`.txt`, tanpa scraping sesi atau cookie.
- 💰 Budget token per akun dan per provider, batas persen pilihan ketuk, serta Perbarui Token manual untuk akun Muse/WebView.
- 🔐 Brankas dibuka dengan sidik jari atau kunci layar HP.
- 🛡️ VPN WireGuard dengan banyak config `.conf`, label negara, dan cek IP.
- 💾 Backup terenkripsi untuk data aplikasi, akun, grup, chat, media, pegawai, budget, API key, VPN, dan brankas. Cookie sesi WebView tidak ikut backup.
- 🎨 UI ungu estetik dengan tema Terang, Malam, dan Otomatis mengikuti HP.

## File

- 📱 APK: `bran-satuakun.apk`
- 💻 Source: `app/src/main/java/id/rifal/bransatuakun/`
- 🧪 Tes: `tests/HostTests.java`
- 📄 Dokumen: `docs/`
- 🖼️ Gambar: `gambar/`

## Build

Build memakai JDK 17 dan Android SDK lokal:

```bash
./build.sh
./run-host-tests.sh
```

Keystore rilis, password, API key, token, dan cookie tidak dipublikasikan. Gunakan keystore sendiri untuk build rilis.

## Atribusi

WireGuard Tunnel Library (Apache-2.0), AndroidX WebKit, AndroidX Core, dan AndroidX Annotation (Apache-2.0).
