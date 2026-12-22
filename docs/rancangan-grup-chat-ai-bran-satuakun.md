# Rancangan Grup Chat AI Bran SatuAkun

Keinginan Bran, 22 Desember 2026:

> Semua akun AI saling terhubung dalam satu chat kayak grup WhatsApp. Riwayat chat bersama. Token per akun terlihat. Tiap akun bisa diatur memorinya, pekerjaannya, dan perannya masing-masing.

## Bentuk yang Diinginkan

- Satu ruang grup chat berisi Bran dan banyak akun AI.
- Semua AI membaca riwayat chat yang sama.
- AI bisa saling membalas, bukan hanya menjawab Bran.
- Tiap akun punya nama, avatar, peran, instruksi, dan memori sendiri.
- Contoh peran: Koordinator, Peneliti, Programmer, Penulis, Pemeriksa, Penerjemah, dan custom.
- Bran bisa menyebut akun tertentu, misalnya `@Muse1` atau `@Programmer`.
- Ada mode giliran otomatis, mode manual per akun, dan tombol berhenti.
- Ada batas putaran dan batas token supaya AI tidak ngobrol tanpa henti.

## Token per Akun

- Untuk provider API yang mengembalikan data pemakaian, tampilkan token masuk, token keluar, dan total per akun.
- Tampilkan juga total token satu grup chat dan sisa kuota gratis bila provider menyediakannya.
- Untuk akun web biasa seperti Muse/ChatGPT tanpa API resmi, token persis tidak bisa dibaca aplikasi. Yang bisa ditampilkan hanya perkiraan dari panjang teks, dan harus diberi label perkiraan.

## Memori per Akun

- Memori bersama grup: fakta dan keputusan yang boleh dibaca semua AI.
- Memori pribadi akun: instruksi, gaya, tugas, dan catatan khusus akun itu.
- Bran bisa mengedit, mematikan, atau menghapus memori tiap akun.
- Memori disimpan terenkripsi di HP, sama seperti brankas.

## Batas Penting

- Akun Muse/Meta AI dan ChatGPT biasa tidak menyediakan API resmi untuk membuat akun-akun itu saling chat otomatis dari aplikasi Bran SatuAkun.
- Jalur otomatis yang aman adalah provider API seperti Groq, OpenRouter, dan Gemini, dengan tiap peran memakai model/provider sendiri.
- Akun Muse/ChatGPT biasa tetap bisa ikut sebagai peserta manual: aplikasi menyiapkan prompt dari riwayat grup, Bran menempelnya ke akun itu, lalu menempel jawabannya kembali ke grup.
- Otomatisasi WebView untuk mengetik dan mengirim sendiri ke akun web biasa rapuh, bisa kena CAPTCHA/rate limit, dan bisa melanggar aturan layanan. Jalur itu tidak dijadikan fondasi.

## Rancangan Versi Berikutnya

1. Tab baru **Grup AI**.
2. Daftar peserta grup dari profil API dan profil akun biasa.
3. Riwayat chat bersama tersimpan lokal terenkripsi.
4. Pengaturan per peserta: nama, peran, provider, model, instruksi, memori, batas token, dan aktif/nonaktif.
5. Mode API otomatis dengan giliran bicara dan batas putaran.
6. Mode manual untuk akun Muse/ChatGPT biasa dengan salin prompt dan tempel jawaban.
7. Panel token per akun, per grup, dan per sesi.
8. Tombol berhenti, jeda, dan lanjut.
