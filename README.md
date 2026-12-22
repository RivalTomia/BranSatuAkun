# Bran SatuAkun v3.7

UI estetik persis gambar acuan Bran (ungu gelap, violet, biru neon, aksen emas/hijau status), album multi-media, mention #/@, kantor AI saling mention/reply terbatas, Impor Memori Akun manual per pegawai, 22 Desember 2026. Tanda tangan sama, install menimpa, data/sesi/API key tetap.

- Package: `id.rifal.bransatuakun`
- versionName: `3.7`, versionCode: `28`, minSdk 28, targetSdk 34
- APK final: `bran-satuakun-v37.apk`
- Build: `./build.sh` memakai JDK 17 dan Android SDK lokal
- Keystore rilis dan password tidak dipublikasikan; gunakan keystore sendiri untuk build rilis

## Baru di v3.7
- Kata kunci chat grup dari Bran pemilik: kata mandiri `kalian`, singkatan `klian`, dan `semua` (tidak peka kapital, boleh tanda baca serta `#`/`@` di depan, termasuk caption) memanggil semua anggota AI yang siap menjawab masing-masing menurut peran/pendapatnya, sama seperti `#semua`.
- Hanya pesan Bran pemilik yang memicu kata kunci polos itu; pesan AI/sistem berisi kalian/klian/semua tidak memicu putaran semua. Kata lain yang hanya mengandung rangkaian hurufnya tidak memicu.
- Mention nama khusus, mention eksplisit menang atas reply, Siaga hemat, manual/nonaktif/budget/error, dan fitur v3.6 dipertahankan. Uji host 247 pemeriksaan, clean build, secret scan bersih, tanda tangan sama, install menimpa, data/sesi/API key tetap. Belum device-tested di HP Bran.

## Baru di v3.6
- 🧩 Gabungan Semua API dalam satu pegawai: key Groq+Gemini+OpenRouter tersimpan sekaligus per pegawai di database terenkripsi (fallback key global lama), pilihan ketuk di Edit Pegawai dan Aktifkan Balasan, kolom key tiap provider boleh kosong bila tersimpan, Simpan & Tes menguji tiap provider yang punya key.
- Routing Mode Otomatis Gabungan hemat: chat teks cepat Groq, gambar/video/audio/file Gemini, tugas berat/cadangan OpenRouter; provider error/kosong fallback provider lain tanpa spam, token tercatat per provider dan tampil di gelembung + Budget.
- Media nyata dikirim ke Gemini (inline_data): gambar diperkecil JPEG 1280px, video jadi frame awal/tengah/akhir + file asli bila ≤8 MB, audio/PDF/teks inline bila MIME didukung; format tak didukung dicatat jujur. OpenRouter menerima gambar vision; Groq teks diberi tahu hanya label.
- Beranda: kartu Chat dihapus (tinggal Tambah Akun, Kelola Pegawai, VPN, Brankas), daftar pegawai scroll vertikal lebar penuh, ikon kartu tidak kepotong, skill kartu ringkas maks 3 + sisanya.
- Token sapaan jauh lebih hemat: pesan pendek/sapaan memakai prompt ringkas tanpa memori impor penuh dan riwayat 2 pesan; respons provider kosong mencoba model/provider cadangan.
- Konteks pr.social dikenali dari memori impor/bersama/pribadi (baris relevan), bukan jawaban public relations generik.
- Label lampiran bersih Foto 1 (tanpa ukuran), tombol Simpan kecil. Budget: bar token Muse asli manual dari Pengaturan Umum tetap tampil + Perbarui Token walau pegawai tertaut API, rincian token per provider; API otomatis tetap.
- Uji host 240 pemeriksaan, clean build, secret scan bersih, tanda tangan sama. Belum device-tested di HP Bran.

## Baru di v3.5
- Impor Memori Akun per pegawai/akun tertaut: tombol di kartu Pegawai, kartu Akun, dan Edit Pegawai, jelas untuk akun masing-masing. Akun yang belum tertaut pegawai dibuatkan pegawai tertaut saat tombol di kartu Akun diketuk.
- Langkah 1 Salin Prompt Memori: prompt siap tempel ke Muse/akun asli meminta rangkuman terstruktur (identitas Bran, preferensi, proyek, akun tanpa rahasia, keputusan, komitmen, gaya), tanpa password/token/API key/cookie/kode dan tanpa mengarang.
- Langkah 2 Buka Akun tertaut (WebView) untuk tempel prompt manual; draft dialog dipertahankan dan dialog impor dibuka lagi saat kembali. Langkah 3 tempel hasil rangkuman atau impor file .md/.txt, pratinjau jumlah karakter/sumber, pilihan Gabung/Ganti memori impor (memori pribadi tetap), lalu Simpan. Hasil yang kelihatan memuat rahasia diberi peringatan sebelum simpan.
- Memori impor tersimpan terenkripsi per pegawai di database Store yang sama, dipakai balasan grup pegawai itu bersama memori pribadinya, tampil tanggal dan sumber akun/file di kartu Pegawai/Akun/Edit Pegawai, bisa diedit dan dihapus impornya tanpa menghapus memori pribadi/akun asli.
- Tidak ada scraping sesi/cookie/memori akun. Uji host 229 pemeriksaan, clean build, secret scan bersih, tanda tangan sama. Belum device-tested di HP Bran.

## Baru di v3.4
- Dari catatan tes HP Bran v3.3: kutipan reply bersih tanpa markdown mentah; mention eksplisit menang atas reply (hanya yang disebut menjawab, Admin fallback); #semua/@semua (juga muncul di panel mention) membuat semua anggota menjawab pendapat masing-masing; mention antar-AI benar memanggil yang disebut dengan putaran terbatas hemat token; pertanyaan umum dijawab Admin + pegawai paling relevan, gaya natural tidak kaku.
- Jujur soal lampiran: AI tidak mengaku melihat foto/video atau mendengar voice, label ramah Foto 1/2/3, Video 1, File 1 di album/draft/riwayat. Token lebih hemat: riwayat pendek, instruksi/memori dipotong, batas output API 450 token.
- Menu bar bawah sembunyi saat keyboard terbuka, muncul lagi saat ditutup.
- Beranda hanya kartu ikon Tambah Akun, Kelola Pegawai (langsung ke Pegawai), VPN, Brankas, Chat; di bawahnya deretan pegawai scroll horizontal berisi info saja tanpa tombol Edit/Buka.
- Menu: Tambah Pegawai dan Tampilan dihilangkan (tema tetap dari ikon matahari/bulan kanan atas). Opsi sifat memori pribadi tidak diubah sesuai koreksi Bran.
- Uji host 223 pemeriksaan, clean build, secret scan bersih, tanda tangan sama. Belum device-tested di HP Bran.

## Baru di v3.3
- Kirim banyak gambar/video/file sekaligus: pilih multi Foto & Video/Foto/Video/File dari galeri/file, kamera masuk draft; pratinjau strip sebelum kirim, bisa tambah/hapus item/batal album, caption ditulis di composer (mention #/@ bisa di caption), baru tekan Kirim. Album tampil grid rapi, foto ketuk membuka besar + Simpan, video ketuk memutar, file ketuk menyimpan. Batas per item foto/file 10 MB, video 25 MB, album maksimal 20 item/60 MB, error jelas per item.
- Mention anggota dengan # dan @: ketik # atau @ di kolom chat, daftar anggota grup muncul (avatar+nama+peran), ketuk menyisip mention. Mention tersimpan tertaut identitas pegawai/akun, mengarahkan jawaban hanya ke anggota itu, Admin fallback bila gagal.
- Kantor AI hidup terbatas: Admin menyuruh pegawai dengan mention #NamaPegawai, pegawai membalas mengutip pesan Admin dan mention #Admin bila selesai/terhambat, Admin penutup sekali, lalu berhenti. Maksimal 4 balasan AI per pesan Bran, rantai berhenti saat Bran menyela (pesan Bran antre putaran berikutnya) dan menghormati mode/budget persen. Indikator mengetik per nama di chat dan header grup.
- Ganti nama akun AI/pegawai otomatis memperbarui nama pengirim di chat, header anggota, mention picker, kutipan reply, riwayat untuk AI, dan teks mention lama yang tertaut identitas mengikuti nama terbaru.
- Kantor AI hidup terbatas: Admin mention pegawai, pegawai membalas mengutip Admin dan mention Admin, Admin penutup sekali, maksimal 4 balasan AI per pesan Bran, berhenti saat Bran menyela, indikator mengetik per nama.
- Video kecil lokal: perintah Bran/Admin membuat video memicu pegawai menulis naskah, aplikasi merender MP4 animasi/slideshow teks ungu 540x960 di HP (MediaCodec), tampil gelembung video bisa diputar dengan caption dan nama pembuat. Jujur dilabeli video animasi lokal, bukan sinematik AI.
- Skill bawaan Muse semua pegawai pilihan ketuk di Edit Pegawai: Narasi, Video Kecil, Gambar, Riset, Kode, Bangunan/Desain, Dokumen, Pemeriksa, Penerjemah, Data, Rencana, Suara; default masuk akal per peran, tampil di kartu Pegawai dan Info Grup. Admin membagi tugas sesuai skill dengan mention/reply (narasi, visual/video, pemeriksa) lalu menggabungkan hasil; hanya yang ditugaskan bangun. Tugas gambar menghasilkan poster PNG lokal ungu dari teks pegawai.
- Fungsi v3.2 dipertahankan. Uji host 218 pemeriksaan, clean build, secret scan bersih. Belum device-tested di HP Bran.

## Baru di v3.2
- Layout chip diperbaiki dengan FlowLayout: chip panjang membungkus rapi ke baris baru, tidak terjepit vertikal sempit. Kartu Budget Muse 2 tidak lagi punya ruang kosong raksasa/bar hijau vertikal; kartu ringkas setinggi isi dan bar token tetap horizontal putih.
- Header aplikasi ringkas: avatar 44dp, judul 18sp, VPN 38dp, toggle tema 58dp, tombol kembali 36dp; judul Bran SatuAkun tampil utuh termasuk di Budget.
- Beranda: status Siaga hanya tampil sekali per kartu; chip sesi/token/Pegawai membungkus horizontal dengan teks utuh.
- Routing chat hemat token: Bran menyebut nama anggota (nama terpanjang dicocokkan dulu, Muse 2 tidak memanggil Muse) = hanya anggota itu bangun/menjawab dan token hanya dia. Tanpa nama = Admin/Koordinator saja. Minta semua/kalian semua = semua anggota menjawab. Anggota disebut yang manual/nonaktif/belum siap/budget/error dijelaskan Admin, anggota lain diam.
- Reply seperti WhatsApp: geser gelembung atau tekan lama > Balas; kutipan tampil di composer dengan tombol batal dan di gelembung terkirim (teks/media/foto/voice). Reply ke AI mengarahkan jawaban hanya ke pengirim yang dikutip, Admin fallback bila gagal.
- Chat berhasil v3.1 dipertahankan: AI kiri warna beda profil+nama, Bran kanan, Budget bar putih. Uji host 211 pemeriksaan, clean build, secret scan bersih. Belum device-tested di HP Bran.

## Baru di v3.1
- Bar/progress Budget dibuat isian putih terang setinggi 12dp di atas track ungu kontras dengan outline: Dark track ungu gelap + outline violet, Light track ungu kuat + outline ungu tua, jadi bar putih tetap terlihat di kartu terang maupun gelap. Persen dan angka token tetap tampil sebagai teks kontras di kartu Budget.
- Semua perbaikan v3.0 dipertahankan. Uji host, clean build, secret scan; belum device-tested di HP Bran.

## Baru di v3.0
- Chat grup: identitas pengirim eksplisit (owner/ai/system + senderId). Semua AI/pegawai tampil di kiri dengan foto profil/avatar dan nama pengirim, termasuk pegawai AI bernama Bran; Bran pemilik gradasi biru/ungu di kanan; Sistem tengah kecil. Pesan lama dikenali dari peran ATASAN/Sistem.
- Warna gelembung konsisten per akun/pegawai: Admin abu-abu, akun lain 8 warna berbeda yang kontras di Light/Dark, Bran pemilik gradasi biru/ungu.
- Header grup ringkas: kembali/avatar/VPN/tema/titik tiga ikon kecil, nama Grup Kantor AI tampil utuh, anggota ringkas; VPN dan Light/Dark/Otomatis tetap ada.
- Balasan grup diperbaiki: pesan teks/media/voice/foto Bran adalah panggilan langsung; anggota API Siaga/Aktif membalas sekali per putaran tanpa rantai, indikator AI mengetik tampil, permintaan saat Tes Sapa berjalan diantrekan, error tampil kartu jelas dengan Perbaiki/Coba Balas Lagi, mode Nonaktif/manual/budget ditampilkan sebagai status, bukan diam. Budget persen dan mode tetap dihormati.
- Badan chat tidak lagi punya tombol +Anggota/Tes Sapa; keduanya ada di titik tiga kanan atas (Info Grup, Tambah Anggota, Tes Sapa, Hapus Grup). Anggota baru otomatis menyapa sekali dengan gelembung emoji/stiker 👋 dari anggota itu tanpa token API dan tanpa spam berulang.
- Edit/Tambah Pegawai punya pilihan jelas 🔗 Hubungkan ke Akun AI: daftar akun buatan Bran (Muse/Claude/dll) tinggal ketuk plus 🚫 Tidak Terhubung. Status tertaut tampil di kartu Pegawai, Beranda, Akun, Budget, dan Info Grup. Mengganti/memutus tautan tidak menghapus akun, sesi, atau pegawai; satu akun tertaut ke satu pegawai.
- UI ungu estetik v2.9, data/sesi/API key dipertahankan. Uji host 201 pemeriksaan, clean build, secret scan bersih. Belum device-tested di HP Bran.

## Baru di v2.9
- Warna mengikuti gambar acuan Bran di semua halaman: Dark ungu gelap premium (header robot bulat neon, Bran SatuAkun + centang, chip Kantor AI Bran, toggle matahari/bulan + VPN/globe kanan atas, hero Selamat datang bulan/bintang/gunung/awan/pinus, kartu kaca ungu membulat glow, tombol gradasi violet-biru neon, aksen emas Premium dan hijau status, bottom nav melayang membulat ikon+label dengan tab aktif gradasi).
- Light pasangan estetiknya: langit terang biru-ungu dengan matahari bersinar (sinar + glow) di posisi bulan mode malam, awan putih, gunung terang. Ganti Light/Dark/Otomatis (Ikuti HP) dengan transisi memudar halus.
- Gaya sama diterapkan ke Akun, Chat/daftar grup/ruang grup (gelembung Bran gradasi violet, AI kartu kaca), Budget, Menu, Pegawai, VPN, Brankas, Backup, dialog (tema Light/Dark ungu), input, chip, dan bottom nav. Keterbacaan dijaga: teks kontras, wallpaper grup tetap berlapis peneduh/penjernih.
- Beranda awal kosong bersih dan pegawai default kosong: instalasi baru tanpa pegawai seed; pegawai seed lama (Muse/Peneliti/Programmer/Penulis/Pemeriksa) tidak ditampilkan di Beranda/Pegawai/Budget/pilihan anggota. Data seed tidak dihapus agar konfigurasi API Muse Admin dan keanggotaan grup yang sudah Bran atur tetap jalan. Kartu gaya gambar hanya untuk akun/pegawai yang Bran tambahkan sendiri; akun baru otomatis muncul di Beranda. Empty state estetik + tombol Tambah Akun/Tambah Pegawai jelas.
- Akun: kartu kaca membulat glow, avatar, nama, layanan, status hijau, tombol Buka gradasi, titik tiga Ubah Mode/Edit/Hapus berwarna.
- Budget mengikuti daftar akun Bran per akun; API otomatis dari usage provider, Muse/WebView manual update jujur tanpa scraping sesi/cookie.
- Uji host 188 pemeriksaan, clean build, secret scan bersih. Belum device-tested di HP Bran.

## Baru di v2.8
- Header Beranda rapat ke kiri tanpa spasi kosong (dari v2.7) dan format chat seperti WhatsApp: **tebal**, *tebal WA*, __tebal__, _miring_, *miring markdown* bila ada konteks _miring_, ~coret~/~~coret~~, `monospace`, blok ```kode```, poin •, enter rapi. Penanda tidak terlihat; URL, perkalian (2 * 3 * 4, 2*3*4), dan underscore nama file tidak dirusak.
- Beranda menampilkan kartu masing-masing akun AI berderet ke bawah: avatar/foto, nama, layanan, peran pegawai tertaut, status/mode, sesi tersimpan, token; bisa Edit dan Buka/Login. Pegawai tanpa akun tertaut tampil sebagai kartu sendiri. Tidak ada ringkasan/grup membingungkan.
- Tombol jelas ➕ Tambah Pegawai di Beranda dan Menu (juga di Pegawai). Tambah akun tidak lagi otomatis membuat pegawai; pegawai dibuat Bran lewat Tambah Pegawai, atau saat akun dimasukkan ke grup / Aktifkan Balasan atas ketukan Bran. Pegawai baru tetap Manual default, pilihan ketuk.
- Menu titik tiga akun hanya tiga: 🎚️ Ubah Mode (ungu), ✏️ Edit (hijau), 🗑️ Hapus (merah, ikon keranjang). Edit Akun hanya Edit Foto Profil + Edit Nama: foto dari HP (tanpa izin baru, diperkecil 256px), avatar emoji pilihan ketuk, warna pilihan ketuk; tersimpan persisten dan tampil konsisten di Beranda/Akun/Budget/Info Grup/chat. URL layanan tetap internal, tidak ditampilkan/diedit di form edit (akun Custom baru tetap mengisi layanan/URL sekali saat dibuat).
- Header grup: ikon kamera di atas dihapus (kamera hanya di composer bawah); kanan atas hanya titik tiga. Menu grup hanya 👥 Info Grup, ➕ Tambah Anggota, 🗑️ Hapus Grup (ikon sampah, tulisan merah, latar merah muda). Tes Sapa tetap di awal chat grup, bukan di menu.
- Info Grup: Edit Grup (nama + foto/avatar emoji/warna), 🖼 Wallpaper Chat, lihat anggota, tambah anggota, keluarkan anggota. Anggota hanya pilihan Bran; mengeluarkan anggota tidak menghapus data pegawai/akun. Foto/avatar grup tampil di header grup dan daftar grup.
- Wallpaper chat tiap grup dari Info Grup: warna pastel, gradasi, pola titik/garis pilihan ketuk, foto dari galeri, Reset Bawaan; tersimpan per grup, gelembung tetap terang/terbaca, foto diberi lapisan peneduh/penjernih sesuai tema.
- Budget daftar per akun yang Bran masukkan, berderet: avatar, nama, layanan, token terpakai, sisa/batas, progress bar, terakhir diperbarui; akun baru otomatis muncul. Pegawai API memakai usage persis provider (label API: otomatis; perkiraan dilabeli bila provider tidak memberi usage). Akun Muse/WebView biasa tidak dibaca otomatis dan sesi/cookie tidak di-scraping: tombol ✋ Perbarui Token per akun untuk Bran memasukkan angka dari Pengaturan layanan (terpakai/batas pilihan cepat atau manual/reset pilihan cepat atau manual), label Data Muse: diperbarui manual.
- Batas pemakaian persen per akun/pegawai pilihan ketuk 25/50/75/90/100%, default aman 90%. Tampil batas efektif token + sisa cadangan. Pegawai API ditahan sebelum melewati batas persen (putaran grup dan sapaan); akun manual tampil peringatan mendekati/melewati. Tersimpan per akun dan disinkronkan ke pegawai tertaut.
- Brankas tidak lagi menyuruh membuat PIN manual. Buka memakai autentikasi perangkat: sidik jari atau PIN/pola/kata sandi kunci layar HP (BiometricPrompt DEVICE_CREDENTIAL, fallback KeyguardManager). Brankas lama ber-PIN aplikasi dimigrasi sekali tanpa menghapus isi: buka dengan autentikasi HP atau PIN lama sekali, sesudah itu PIN aplikasi dihapus dan selalu autentikasi HP. Sidik jari/kata sandi HP tidak disimpan. HP belum punya kunci layar diberi arahan + tombol Pengaturan Keamanan.
- Header kanan atas: ikon 🌐 VPN/globe (latar hijau bila tersambung, ketuk membuka halaman/status VPN) di sebelah ikon mode ☀️/🌙/🌓 (ketuk memilih Terang/Malam/Ikuti HP); di ruang grup titik tiga tetap paling kanan, header kiri tetap rapat.
- Mode ☀️ Terang / 🌙 Malam / 📱 Ikuti HP pilihan ketuk di Menu dan ikon header, tersimpan, diterapkan konsisten Beranda/Akun/Chat/Budget/Menu/dialog dengan teks kontras; wallpaper grup tetap terbaca di mode malam.
- Fungsi v2.7 dipertahankan. Belum device-tested di HP Bran.

## Baru di v2.7
- Header Beranda tidak lagi menyisakan ruang kosong bekas tombol kembali di pojok kiri atas: tombol kembali memakai GONE saat tidak bisa kembali, logo robot dan judul Bran SatuAkun rapat ke kiri dengan padding wajar. Saat tombol kembali tampil, logo bergeser dengan jarak normal.
- Markdown chat **tebal** dan __tebal__ dirender sebagai huruf tebal sungguhan tanpa tanda bintang/garis bawah terlihat, termasuk di dalam poin-poin. Penanda tak berpasangan dibiarkan apa adanya.
- Fungsi v2.6 dipertahankan. Belum device-tested di HP Bran.

## Baru di v2.6
- Pegawai baru selalu Manual dulu, termasuk Peneliti, Programmer, Penulis, Pemeriksa, dan Penerjemah. Provider AI/API tidak langsung diatur saat Tambah Pegawai; API hanya lewat tombol Aktifkan Balasan. Pegawai seed peran tim lama sekali dimigrasi kembali manual, sesudah itu Bran bebas mengaktifkan API lagi.
- Grup Kantor AI lama dibersihkan sekali dari anggota seed bawaan. Data pegawai/akun tidak dihapus, hanya keanggotaan grup. bran Koordinator, pegawai buatan Bran, akun tertaut, dan anggota yang Bran tambahkan sendiri tetap anggota.
- Grup baru dan Grup Kantor AI bawaan mulai kosong selain Bran pemilik. Tidak ada anggota tercentang otomatis; anggota hanya masuk lewat + Anggota pilihan Bran dan dicatat sebagai pilihan Bran.
- Header, kartu grup, dan Info Grup hanya menampilkan anggota aktual yang datanya masih ada.
- Format chat rapi: balasan AI diarahkan memakai enter/baris baru, poin-poin (•) satu poin per baris untuk daftar, serta simbol/emoji secukupnya. Gelembung chat menghormati line break dan bullet, bullet markdown (-, *, +) dirapikan jadi •, dan baris kosong beruntun dibatasi satu.
- Uji host diperbarui untuk default manual, seed/keanggotaan grup, grup kosong, dan format chat. Belum device-tested di HP Bran.

## Baru di v2.5
- Akar HTTP 404: model Groq Llama 3.1/3.3 lama pensiun untuk tier gratis/developer. Default Groq diganti `openai/gpt-oss-20b`, pilihan lain `openai/gpt-oss-120b`. OpenRouter default `openrouter/free` (cadangan Nemotron Ultra/Gemma 4 `:free`), Gemini default `gemini-flash-lite-latest` (cadangan `gemini-2.5-flash-lite`/`gemini-flash-latest`).
- Model dipilih lewat option ketuk di Tambah/Edit Pegawai dan Aktifkan Balasan, bukan ketik manual. Simpan & Tes menguji model terpilih, otomatis coba cadangan provider sama saat HTTP 404, lalu menampilkan model yang berhasil.
- Pegawai lama bermodel usang dimigrasi otomatis ke default baru tanpa menghapus API key. Error model yang sama tidak spam gelembung; cukup satu kartu status dengan tombol Perbaiki Model, dan gelembung 404 lama disembunyikan.
- Kartu contoh negara di Server VPN dihapus; daftar server VPN asli, bendera/label negara tiap server, dan pilihan negara tetap ada.
- Uji host 137 pemeriksaan. Belum device-tested di HP Bran.

## Baru di v2.4
- Tambah/Edit Pegawai semua pilihan ketuk: Peran chip, Provider Manual/Groq/OpenRouter/Gemini, Mode Siaga hemat (default)/Aktif/Nonaktif, Batas token 5/20/50/100 ribu/Tanpa batas. Tidak ada kolom ketik provider/token/mode. Model terisi otomatis per provider; API key opsional; instruksi/memori/model/token custom di Lanjutan tertutup. Admin berupa switch.
- Chat anti-spam: pesan Sistem MANUAL/API tidak lagi dibuat tiap Bran kirim halo, dan spam lama disembunyikan saat render (cukup pertama per anggota). Bila tidak ada AI yang bisa balas otomatis, satu kartu tindakan ringkas Aktifkan Balasan API / Relay Manual.
- Relay Manual 3 langkah jelas: 1 Salin Pesan, 2 Buka Akun Muse (WebView terkait), 3 Tempel Jawaban ke Grup; setelah kembali dari WebView kolom tempel langsung tampil di atas grup. Kartu menjelaskan akun Muse biasa tidak bisa mengetik sendiri; otomatis perlu Aktifkan Balasan API. Admin Muse dan Muse 1 terhubung lewat riwayat grup + relay.
- Header ruang grup dinamis: nama grup + anggota + profil kecil + kamera + titik tiga, bukan Bran SatuAkun/Kantor AI Bran.
- Kartu pegawai manual (termasuk Muse Admin) punya tombol besar Aktifkan Balasan: provider chip, model otomatis, API key, Simpan & Tes.
- Memori Bersama Tim dipindah ke bawah, tertutup, dijelaskan sebagai catatan tim bukan chat, status tersimpan + jumlah karakter, dibaca pegawai API saat bekerja.
- Beranda ringkas info AI kerja/siaga; Tambah Akun hanya di tab Akun, tidak duplikasi.
- VPN: contoh negara berbendera di daftar server, label negara tiap server, tombol 🌍 Negara untuk memilih negara manual.
- Uji host 117 pemeriksaan. Belum device-tested di HP Bran.

## Baru di v2.3
- Navigasi kembali hierarkis sederhana seperti WhatsApp: beralih tab Beranda/Akun/Chat/Budget/Menu tidak menumpuk riwayat. Ruang grup -> daftar grup -> Beranda; Info Grup -> ruang grup; submenu Pegawai/Brankas/VPN/Backup/Hasil -> Menu -> Beranda; Tambah Akun -> Akun/Beranda asal; WebView menelusuri riwayat web lalu kembali ke Akun; Beranda menampilkan konfirmasi keluar. Refresh/kirim pesan tidak menambah riwayat.
- Menu kini layar sendiri, bukan dialog, agar kembali dari submenu jelas ke Menu.
- Header tidak menampilkan label versi.
- Beranda tidak menampilkan grup terakhir. Beranda menampilkan akun AI yang lagi kerja/siaga dengan avatar dan nama; tiap AI bisa diedit langsung dari Beranda (nama, peran, mode, profil akun terkait) dan membuka akun terkait. Tombol + Tambah Akun tetap jelas.
- Chat grup seperti WhatsApp: header foto kecil/nama/status anggota, kamera dan menu titik tiga (Info Grup, + Anggota, Tes Sapa, ganti nama, hapus grup), gelembung masuk kiri beravatar kecil+nama, pesan Bran kanan, waktu kecil kanan bawah, bilah kirim bawah (lampiran file/foto/video, kolom pesan, kamera, mikrofon/kirim), voice mulai/batal/kirim/putar/hentikan.
- Akun AI baru otomatis dibuatkan pegawai grup tertaut agar langsung bisa dimasukkan ke grup. Anggota baru menyapa; pesan halo Bran memanggil pegawai siaga; indikator AI mengetik dan error tampil di chat.
- Akun WebView/manual tidak diam: kartu Aktifkan Balasan API (provider/model/API key + tes koneksi) dan Relay Manual. Status Perlu API Key tampil di Beranda/Info Grup; tombol Tes Sapa di Info Grup dan header grup.
- Cek IP fallback banyak penyedia anti-429 dengan cache/cooldown; status VPN dan hasil IP tampil di kartu VPN utama, tombol Cek IP di bawah kartu. Banyak config WireGuard .conf sebagai daftar server terenkripsi berbendera, satu aktif, migrasi config lama, ikut backup.
- Uji host 93 pemeriksaan, termasuk urutan kembali grup, tab switching, halo memanggil siaga, fallback 429, dan VPN multi-config. Belum device-tested di HP Bran.

## Baru di v2.1 (UI gambar acuan + tombol kembali)
- Tampilan biru-putih lembut seperti gambar Gambaran Lengkap: header terang dengan robot, hero gradien "Kantor AI Siap Bekerja", kartu membulat besar dengan garis/bayangan halus, ikon/emoji, struktur Bran > Muse Admin > Pegawai, navigasi bawah membulat dengan tab aktif berbentuk pill. Tetap minim tulisan; tombol + Tambah Akun dan grid opsi layanan tetap jelas.
- Toolbar WebView diperbaiki dari screenshot Bran: ramping satu baris, judul satu baris ellipsize, tombol ikon ringkas kembali/muat ulang/eksternal/tutup, tidak ada bilah biru raksasa atau teks vertikal.
- Tombol kembali HP dan tombol ‹ di aplikasi memakai back stack layar: dari menu/submenu selalu kembali ke layar tepat sebelumnya, bukan keluar aplikasi atau lompat ke Beranda. Dialog kembali menutup dialog ke layar di bawahnya. Di WebView, kembali menelusuri riwayat web dulu; bila habis, kembali ke layar Akun sebelumnya. Hanya Beranda akar yang menampilkan dialog konfirmasi "Keluar aplikasi?" dengan pilihan Tetap di sini/Keluar.
- Riwayat kembali disimpan saat proses Activity dibuat ulang.

## Baru di v2.0 (opsi visual + minim tulisan)
- Tambah Akun berupa grid kartu besar 3 kolom: ikon + nama saja (Muse, Claude, ChatGPT, Gemini, Gmail, Facebook, Instagram, TikTok, X, LinkedIn, YouTube, Telegram, MAX, PR.SOCIAL, Custom). Tap satu opsi langsung buat akun, lalu tombol besar Buka / Login.
- Halaman utama minim tulisan: Beranda cukup Kantor AI + tombol Tambah Akun + ringkasan Bran/Admin/pegawai/token; Akun daftar nama + mode singkat + Buka / Login + menu ⋮ (Daftar/Ubah Mode/Edit/Hapus); Chat/Budget/Menu label pendek. Penjelasan panjang hanya di Bantuan/Panduan.
- Cara tambah akun: Beranda/Akun > + Tambah Akun > tap kartu layanan > Buka / Login.

## Baru di v1.9 (perbaikan Muse vs Claude)
- Layanan Muse kini membuka https://muse.ai; Claude ditambahkan sebagai layanan terpisah https://claude.ai/login.
- Profil lama bernama/layanan Muse yang URL-nya claude.ai dimigrasi otomatis ke muse.ai tanpa menghapus profil/sesi WebView. Profil Claude tidak diubah.
- URL layanan lain diaudit nama vs tujuan.

## Baru di v1.8 (UI sederhana)
- Tombol besar "+ Tambah Akun" langsung terlihat di Beranda dan di layar Akun.
- Navigasi bawah sederhana: Beranda, Akun, Chat, Budget, Menu. Akun tidak lagi disembunyikan.
- Layar Akun: daftar besar, tombol Buka / Login besar, mode Siaga hemat/Nonaktif/Aktif jelas.
- Menu: Pegawai, Brankas, VPN, Backup, Hasil Akhir.
- Penjelasan teknis dipindah ke Bantuan/Detail.
- Cara tambah akun: Beranda/Akun > + Tambah Akun > pilih layanan > Buka / Login.

## Baru di v1.7 (audit + poles UI sesuai gambar Kantor AI)

- UI biru-putih seperti gambar acuan: header biru, hero "Kantor AI Siap Bekerja", kartu membulat, avatar inisial, progress bar token, gelembung chat Bran biru muda, navigasi bawah Struktur/Pegawai/Chat/Budget/Lainnya (Akun & Slot Login, Brankas & Database, VPN WireGuard, Backup, Hasil Akhir Admin).
- Layar Hasil Akhir Admin: laporan terakhir Admin, salin/bagikan.
- Bug diperbaiki: relay manual pegawai Nonaktif kini ditolak sebelum pesan tercatat; Siaga hemat hanya bangun dari panggilan pada tugas berjalan (sebutan lama tidak dihitung); batas token grup kini menghentikan tim; putaran tim tidak bisa jalan dobel; database rusak dipindah jadi cadangan .corrupt, tidak tertimpa; PIN naik ke PBKDF2 (hash lama diterima sekali lalu dinaikkan); validasi backup lebih dalam dan kegagalan pulihkan dilaporkan jujur; header API Gemini tidak lagi dicampur Bearer; validasi nama/provider/URL daftar HTTPS; cek IP memeriksa kode HTTP; WebView mendukung pilih file dan unduhan; VPN/backup/lampiran tidak lagi antre di belakang putaran AI.
- Uji host: `./run-host-tests.sh` — 29 pemeriksaan logika mode, panggilan, budget, model gratis/berbayar, dan backup enkripsi/dekripsi + penolakan kata sandi salah/file diubah.
- Emulator tidak dijalankan: host tanpa /dev/kvm dan RAM terbatas, jadi UI/fungsi belum terbukti di emulator/HP.

## Baru di v1.6

- **Akun WebView tanpa batas jumlah.** Tiap akun baru memakai profil WebView dinamis AndroidX WebKit Multi-Profile (`acct_<id>`): cookie, localStorage, IndexedDB, dan sesi login terisolasi + persisten per akun, jumlah profil tidak dibatasi aplikasi, hanya penyimpanan HP. Syarat: penyedia WebView HP mendukung `MULTI_PROFILE` (WebView modern); aplikasi menampilkan statusnya di tab Akun. Bila tidak mendukung, aplikasi menawarkan pilihan terbuka (slot cadangan lama / batal), tidak diam-diam berbagi sesi. Profil lama v1.5 tetap dibuka lewat Slot0–Slot9 agar sesi loginnya tidak hilang.
- **Grup chat kirim data.** Lampiran file dari HP (maks 5 MB, tersimpan di database terenkripsi, bisa disimpan lagi ke HP), paket data antarpegawai, isi lampiran teks ikut konteks pegawai API. Admin API membagi tugas dulu lalu menggabungkan hasil; akun WebView biasa ikut relay salin prompt/paket + tempel jawaban, tanpa automasi mengetik di WebView.
- **Tiga mode per akun/pegawai, default Siaga hemat.** Nonaktif total: tidak bekerja di belakang layar, tidak dipanggil API, token 0, sesi tetap tersimpan. Siaga hemat (default): hanya bekerja saat Bran memanggilnya atau Admin Muse memanggilnya untuk kerja, konteks ringkas, jawaban ringkas. Aktif: ikut putaran grup sesuai batas token. Mode + token tampil di Struktur/Pegawai/Budget/Akun; tombol berhenti semua ada di Struktur/Chat/Budget. Pegawai nonaktif tidak pernah dijalankan diam-diam, termasuk relay manual.
- **Backup terenkripsi.** Tab Backup: ekspor file `.branbak` terenkripsi AES-256-GCM, kunci dari kata sandi pilihan Bran (PBKDF2-HmacSHA256 210.000 iterasi, kata sandi tidak disimpan). Isi: profil akun + metadata sesi, brankas, pegawai/peran/memori/mode, grup chat + lampiran, budget, API key, config VPN. Impor memvalidasi magic, tag GCM, dan struktur sebelum menimpa; salinan data lama disimpan sebagai `bran-db.preimport.enc`.
  - Cookie sesi WebView/localStorage/IndexedDB **tidak ikut backup**: Android tidak menyediakan cara resmi mengekspor seluruh sesi situs (termasuk atribut HttpOnly/domain/path/kedaluwarsa) untuk dipulihkan utuh. Pulihkan di HP yang sama menyambung ke profil WebView yang masih ada; di HP baru login manual sekali.

## Dipertahankan dari v1.5

- Struktur Kantor AI: Bran Atasan, Muse Admin/Koordinator, AI lain Pegawai.
- Tab Struktur, Pegawai, Chat, Budget, Akun, Brankas, VPN, Backup.
- Satu database lokal terenkripsi AES-256-GCM (kunci Android Keystore).
- Brankas username/kata sandi PIN/sidik jari, salin manual, kata sandi tidak auto-isi.
- Mode API gratis Groq/OpenRouter/Gemini, mode Hanya gratis menolak model berbayar.
- Budget token per pegawai, total grup, sisa batas, tombol berhenti.
- VPN WireGuard impor `.conf`, config terenkripsi, hubungkan/putuskan, cek IP.
- Izin hanya INTERNET, ACCESS_NETWORK_STATE, USE_BIOMETRIC, USE_FINGERPRINT lama. `allowBackup=false`, `usesCleartextTraffic=false`.

## Atribusi

WireGuard Tunnel Library 1.0.20230706 (Apache-2.0). AndroidX WebKit 1.12.1, AndroidX Core 1.1.0, AndroidX Annotation (Apache-2.0).

## Status uji

- Built: ya, clean build lewat `build.sh`.
- Host-tested: manifest, permissions, signature sama dengan v1.5, isi APK, scan secret.
- Device-tested: belum. Profil dinamis, sesi, lampiran, backup, VPN, biometrik, API harus diuji di HP Bran.

## Baru di v2.2

- Chat grup beneran: grup bawaan Grup Kantor AI, buat/ganti nama/hapus grup, daftar grup seperti WhatsApp, tambah/keluarkan anggota akun/pegawai, mode per anggota (Siaga hemat default/Nonaktif/Aktif), riwayat lama dimigrasi ke grup bawaan.
- Chat WhatsApp: gelembung, avatar, nama, waktu, kirim teks/foto/video/file/voice note rekam langsung dan putar lagi. Media terenkripsi di penyimpanan aplikasi. Batas foto/file 10 MB, video 25 MB, voice 5 MB. Izin RECORD_AUDIO hanya diminta saat rekam; foto/video/file lewat pemilih sistem.
- Backup terenkripsi mencakup data aplikasi/akun, grup/anggota/chat/media, pegawai/memori/mode, budget, API key, config VPN, brankas. Cookie sesi WebView tetap tidak ikut.
- Beranda hidup seperti aplikasi chat: sapaan, + Tambah Akun, + Buat Grup, grup terakhir, akun ringkas, token singkat; hierarki tampil di Info Grup.
- Animasi ringan: perisai VPN berputar+berdenyut saat menghubungkan, berdenyut saat aktif, tenang saat mati; robot header bergerak pelan; kartu/gelembung fade-slide; indikator Bekerja berdenyut. Menghormati skala animasi sistem 0 dan berhenti saat layar ditinggalkan.
- Uji host 55 pemeriksaan. Belum device-tested di HP Bran.


## Gambar

Lihat folder `gambar/` untuk UI acuan dan screenshot aplikasi.

## Dokumen

Lihat folder `docs/` untuk analisis, fitur, rancangan grup chat AI, dan gambaran penggunaan.
