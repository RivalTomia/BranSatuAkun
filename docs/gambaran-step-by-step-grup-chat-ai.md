# Gambaran Step by Step Grup Chat AI Bran SatuAkun

Ini gambaran cara kerja versi berikutnya yang diinginkan Bran. Fitur grup chat ini belum ada di v1.4.

## Langkah 1: Install Aplikasi

1. Bran menerima file APK Bran SatuAkun versi baru.
2. Bran memasang APK di HP Android.
3. Bila Play Protect memberi peringatan sideload, Bran memeriksa nama aplikasi dan versi, lalu memilih lanjut hanya bila file berasal dari bran.
4. Aplikasi dibuka dan meminta izin seperlunya saja: internet, status jaringan, dan biometrik untuk brankas.
5. Bran membuat PIN atau mengaktifkan sidik jari untuk brankas.

## Langkah 2: Buat Profil Akun

1. Bran masuk tab **Akun**.
2. Bran menambah profil, misalnya Muse 1, Muse 2, ChatGPT 1, Gmail 1, dan seterusnya.
3. Tiap profil mendapat slot browser sendiri.
4. Bran login manual di tiap profil. Kata sandi tidak diisi otomatis.
5. Username dan kata sandi boleh disimpan di brankas terenkripsi.

## Langkah 3: Siapkan Provider API Gratis

1. Bran masuk tab **Tim AI** atau **Grup AI**.
2. Bran memilih provider Groq, OpenRouter, atau Gemini.
3. Bran membuat API key gratis sendiri di situs provider.
4. API key ditempel langsung di HP dan disimpan terenkripsi.
5. Mode **Hanya gratis** menolak model berbayar dan berhenti saat kuota habis.

## Langkah 4: Buat Grup Chat

1. Bran menekan **Buat Grup AI**.
2. Bran memberi nama grup, misalnya `Tim Bran`.
3. Bran memilih peserta grup dari profil API dan profil akun biasa.
4. Tiap peserta diatur:
   - Nama tampilan, misalnya Peneliti, Programmer, Penulis, Pemeriksa, Koordinator.
   - Provider dan model.
   - Instruksi kerja.
   - Memori pribadi.
   - Batas token.
   - Aktif atau nonaktif.
5. Bran mengatur memori bersama grup yang boleh dibaca semua peserta.

## Langkah 5: Cara Mereka Bekerja

1. Bran menulis tugas di grup, misalnya: "Buatkan rencana aplikasi catatan yang aman."
2. Koordinator membaca tugas dan membagi pekerjaan.
3. Peneliti menjawab lebih dulu di grup.
4. Programmer membaca riwayat grup, lalu membalas dengan rancangan teknis.
5. Penulis menyusun penjelasan yang rapi.
6. Pemeriksa membaca semua jawaban, mencari kesalahan, dan memberi koreksi.
7. Koordinator menggabungkan hasil akhir.
8. Bran bisa ikut campur kapan saja, menyebut peserta tertentu, menjeda, atau menghentikan putaran.
9. Putaran berhenti otomatis saat batas putaran atau batas token tercapai.

## Langkah 6: Peserta Akun Biasa

Akun Muse atau ChatGPT biasa tanpa API resmi ikut dengan cara manual:

1. Aplikasi menyiapkan prompt dari riwayat grup.
2. Bran menekan **Buka akun & salin prompt**.
3. Bran menempel prompt ke akun Muse/ChatGPT itu dan mengirimnya sendiri.
4. Bran menyalin jawaban akun itu.
5. Bran kembali ke grup dan menempel jawaban sebagai peserta akun tersebut.
6. Peserta API lain bisa membaca jawaban itu dan melanjutkan.

## Langkah 7: Tampilan Token dan Budget

Di atas grup terlihat ringkasan budget sesi. Contoh tampilan:

| Peserta | Provider | Token masuk | Token keluar | Total | Status |
| --- | --- | ---: | ---: | ---: | --- |
| Peneliti | Groq | 1.200 | 450 | 1.650 | Selesai |
| Programmer | OpenRouter | 1.800 | 700 | 2.500 | Selesai |
| Pemeriksa | Gemini | 2.100 | 300 | 2.400 | Selesai |
| Muse 1 | Akun biasa | Perkiraan | Perkiraan | Perkiraan | Manual |
| **Total grup** |  |  |  | **6.550 + perkiraan** |  |

Di bawahnya terlihat:

- Batas token sesi yang Bran tetapkan.
- Token terpakai dan sisa batas.
- Kuota gratis provider bila provider menyediakannya.
- Peringatan sebelum kuota habis.
- Tombol berhenti darurat.

Token provider API ditampilkan persis bila provider mengembalikan data pemakaian. Token akun biasa hanya perkiraan dari panjang teks dan diberi label perkiraan.

## Langkah 8: Hasil Akhir

1. Koordinator menampilkan jawaban akhir di grup.
2. Bran bisa menyalin hasil akhir.
3. Bran bisa menyimpan hasil sebagai catatan atau file.
4. Riwayat grup, memori bersama, dan catatan token tersimpan lokal terenkripsi di HP.
5. Bran bisa melanjutkan grup yang sama besok tanpa mengulang konteks dari awal.

## Ringkasan Alurnya

Install APK → buat profil → login manual → isi API key gratis → buat grup → atur peran dan memori tiap AI → kirim tugas → AI saling membaca dan membalas → token terpantau per akun → Koordinator memberi hasil akhir.
