import id.rifal.bransatuakun.Backup;
import id.rifal.bransatuakun.Logic;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class HostTests {
    static int passed = 0;
    static void check(boolean cond, String name) {
        if (!cond) throw new AssertionError("FAIL: " + name);
        passed++;
        System.out.println("OK " + name);
    }
    public static void main(String[] args) throws Exception {
        // Mode pegawai
        check(!Logic.shouldRun("off", true), "nonaktif tidak jalan walau dipanggil");
        check(!Logic.shouldRun("standby", false), "siaga hemat diam tanpa panggilan");
        check(Logic.shouldRun("standby", true), "siaga hemat bangun saat dipanggil");
        check(Logic.shouldRun("active", false), "aktif ikut putaran");
        check(Logic.normalizeMode("", true).equals("standby"), "default siaga hemat");
        check(Logic.normalizeMode("aneh", false).equals("off"), "mode aneh jatuh ke fallback");
        check(Logic.visibleOnHome("standby") && Logic.visibleOnHome("active")
                && !Logic.visibleOnHome("off"), "beranda hanya AI kerja/siaga");
        // Panggilan nama/peran
        check(Logic.mentionedIn("Peneliti, tolong riset ini", "Peneliti", "Peneliti"), "sebut nama");
        check(Logic.mentionedIn("Admin bagi tugas ya", "Muse", "Admin/Koordinator"), "sebut peran admin");
        check(Logic.mentionedIn("Paket untuk Semua pegawai", "Penulis", "Penulis"), "paket semua pegawai");
        check(!Logic.mentionedIn("Buatkan laporan", "Peneliti", "Peneliti"), "tidak disebut tidak bangun");
        // Budget
        check(Logic.remaining(35040, 100000) == 64960, "sisa budget");
        check(Logic.percentUsed(35040, 100000) == 35, "persen budget");
        check(Logic.budgetReached(100000, 100000), "budget tercapai");
        check(!Logic.budgetReached(10, 100000), "budget belum tercapai");
        check(Logic.percentUsed(5, 0) == 100, "limit nol aman");
        // Model gratis / berbayar
        check(Logic.isFreeModel("openrouter", "openrouter/free"), "openrouter free");
        check(Logic.isFreeModel("openrouter", "meta-llama/llama-3.3-70b-instruct:free"), "openrouter :free");
        check(!Logic.isFreeModel("openrouter", "openai/gpt-4o"), "openrouter berbayar ditolak");
        check(Logic.isFreeModel("gemini", "gemini-flash-lite-latest"), "gemini flash gratis");
        check(!Logic.isFreeModel("gemini", "gemini-2.5-pro"), "gemini pro ditolak");
        check(!Logic.isFreeModel("manual", "apa saja"), "manual bukan model API");
        check(Logic.validProvider("groq") && !Logic.validProvider("xyz"), "validasi provider");
        check(Logic.isHttps("https://claude.ai") && !Logic.isHttps("http://claude.ai"), "validasi https");
        // Pemetaan layanan Muse vs Claude + migrasi profil lama
        check(Logic.serviceUrl("Muse").equals("https://muse.ai"), "Muse membuka muse.ai");
        check(Logic.serviceUrl("Claude").equals("https://claude.ai/login"), "Claude membuka claude.ai");
        check(Logic.migratedProfileUrl("Muse 1", "Muse", "https://claude.ai/login").equals("https://muse.ai"), "profil Muse lama dimigrasi");
        check(Logic.migratedProfileUrl("Claude 1", "Claude", "https://claude.ai/login").equals("https://claude.ai/login"), "profil Claude tidak diubah");
        check(Logic.migratedProfileUrl("Muse 2", "", "https://www.claude.ai/").equals("https://muse.ai"), "nama Muse tanpa layanan dimigrasi");
        // Navigasi kembali hierarkis seperti WhatsApp: tab tidak menumpuk riwayat
        Logic.NavigationHistory nav = new Logic.NavigationHistory();
        check(nav.atRoot() && nav.back() == null, "beranda akar menunggu konfirmasi keluar");
        nav.navigate("Akun"); nav.navigate("Chat"); nav.navigate("Budget");
        nav.navigate("Menu"); nav.navigate("Chat");
        check("Beranda".equals(nav.back()), "daftar grup kembali langsung ke beranda");
        check(nav.atRoot() && nav.back() == null, "tab switching tidak menumpuk menu lama");
        nav.navigate("Chat"); nav.navigate("Grup");
        check(!nav.navigate("Grup"), "kirim/refresh grup tidak menambah riwayat");
        check("Chat".equals(nav.back()), "ruang grup kembali ke daftar grup");
        check("Beranda".equals(nav.back()), "daftar grup kembali ke beranda");
        check(nav.back() == null, "setelah beranda konfirmasi keluar");
        nav.navigate("Chat"); nav.navigate("Grup"); nav.navigate("GrupInfo");
        check("Grup".equals(nav.back()), "info grup kembali ke ruang grup");
        check("Chat".equals(nav.back()), "ruang grup sesudah info ke daftar grup");
        check("Beranda".equals(nav.back()), "daftar grup sesudah info ke beranda");
        for (String submenu : new String[]{"Pegawai", "Brankas", "VPN", "Backup", "Hasil"}) {
            nav.navigate("Menu"); nav.navigate(submenu);
            check("Menu".equals(nav.back()), submenu + " kembali ke menu");
            check("Beranda".equals(nav.back()), "menu sesudah " + submenu + " ke beranda");
        }
        nav.navigate("Akun"); nav.navigate("Tambah");
        check("Akun".equals(nav.back()), "tambah akun dari akun kembali ke akun");
        check("Beranda".equals(nav.back()), "akun kembali ke beranda");
        nav.navigate("Tambah");
        check("Beranda".equals(nav.back()), "tambah akun dari beranda kembali ke beranda");
        nav.navigate("Budget"); nav.navigate("Akun");
        check("Beranda".equals(nav.back()), "tab akun tidak kembali ke budget lama");
        Logic.NavigationHistory restored = new Logic.NavigationHistory();
        nav.navigate("Chat"); nav.navigate("Grup");
        restored.restore(nav.current(), nav.tambahOrigin());
        check("Grup".equals(restored.current()) && "Chat".equals(restored.back())
                && "Beranda".equals(restored.back()) && restored.back() == null,
                "navigasi grup pulih tanpa riwayat lama");
        // Backup enkripsi
        byte[] plain = "{\"db\":\"rahasia-uji\"}".getBytes(StandardCharsets.UTF_8);
        byte[] enc = Backup.encryptBytes(plain, "kata-sandi-uji");
        check(!Arrays.equals(enc, plain), "backup bukan plaintext");
        check(new String(enc, StandardCharsets.UTF_8).startsWith("BRANBAK1"), "magic backup");
        check(Arrays.equals(Backup.decryptBytes(enc, "kata-sandi-uji"), plain), "dekripsi backup benar");
        boolean rejected = false;
        try { Backup.decryptBytes(enc, "kata-sandi-salah"); }
        catch (Exception e) { rejected = true; }
        check(rejected, "kata sandi salah ditolak");
        boolean tamperRejected = false;
        byte[] tampered = enc.clone();
        tampered[tampered.length - 1] ^= 1;
        try { Backup.decryptBytes(tampered, "kata-sandi-uji"); }
        catch (Exception e) { tamperRejected = true; }
        check(tamperRejected, "file backup diubah ditolak");
        boolean shortRejected = false;
        try { Backup.encryptBytes(plain, "pendek"); }
        catch (Exception e) { shortRejected = true; }
        check(shortRejected, "kata sandi backup pendek ditolak");
        // Grup, anggota, media
        check(Logic.memberKey("emp", "abc").equals("emp:abc"), "kunci anggota pegawai");
        check(Logic.memberId("profile:xyz").equals("xyz"), "id anggota akun");
        check(Logic.validGroupName("Grup Kantor AI") && !Logic.validGroupName("  "), "nama grup valid");
        check(Logic.mediaKind("image/jpeg", "a.bin").equals("photo"), "jenis foto");
        check(Logic.mediaKind("", "clip.mp4").equals("video"), "jenis video");
        check(Logic.mediaKind("audio/mp4", "voice.m4a").equals("voice"), "jenis voice");
        check(Logic.maxMediaBytes("video") == 25L * 1024 * 1024, "batas video");
        check(Logic.maxMediaBytes("voice") == 5L * 1024 * 1024, "batas voice");
        byte[] mediaPlain = "{\"media\":{\"media_1\":\"aGVsbG8=\"}}".getBytes(StandardCharsets.UTF_8);
        byte[] mediaEnc = Backup.encryptBytes(mediaPlain, "kata-sandi-media");
        check(Arrays.equals(Backup.decryptBytes(mediaEnc, "kata-sandi-media"), mediaPlain), "media backup terenkripsi");
        // Chat grup: tambah anggota -> sapaan, pesan -> pemanggilan, tanpa API key
        check(Logic.joinMessage("Peneliti").contains("Peneliti bergabung"), "pesan sistem anggota bergabung");
        check(Logic.greetingPrompt("Peneliti", "Grup Kantor AI").contains("Sapa Bran"), "prompt sapaan anggota baru");
        check(Logic.apiStatus("groq", Logic.defaultModel("groq"), "", true).equals("missing_key"), "tanpa API key status jelas");
        check(Logic.apiStatus("groq", "", "key", true).equals("missing_model"), "tanpa model status jelas");
        check(Logic.apiStatus("manual", "", "", true).equals("manual"), "akun manual relay");
        check(Logic.apiStatus("openrouter", "openrouter/free", "key", true).equals("ready"), "pegawai API siap menyapa");
        check(Logic.shouldRun("standby", Logic.mentionedIn("Peneliti, halo", "Peneliti", "Peneliti")), "pesan Bran memanggil pegawai siaga");
        check(Logic.isGreetingMessage("halo")
                && Logic.mentionedIn("halo", "Muse 1", "Muse")
                && Logic.shouldRun("standby", Logic.mentionedIn("halo semua", "Gemini 1", "Gemini")),
                "halo Bran memanggil semua pegawai siaga");
        check(!Logic.isGreetingMessage("tolong buatkan laporan")
                && !Logic.mentionedIn("tolong buatkan laporan", "Muse 1", "Muse"),
                "pesan biasa tanpa sebutan tidak membangunkan siaga");
        check(!Logic.shouldRun("off", Logic.mentionedIn("Peneliti, halo", "Peneliti", "Peneliti")), "pegawai nonaktif tidak dipanggil");
        // Cek IP fallback 429 + cache/cooldown
        check(Logic.IP_PROVIDERS.length >= 3, "cek IP banyak penyedia");
        check(Logic.shouldTryNextIpProvider(429), "HTTP 429 lanjut penyedia berikutnya");
        check(Logic.parseIp("{\"ip\":\"203.0.113.7\"}").equals("203.0.113.7"), "parse IP JSON");
        check(Logic.parseIp("203.0.113.8\n").equals("203.0.113.8"), "parse IP teks");
        check(Logic.ipCacheFresh(1000, 30000) && !Logic.ipCacheFresh(1000, 100000), "cache cek IP singkat");
        check(Logic.ipOnCooldown(1000, 5000) && !Logic.ipOnCooldown(1000, 20000), "cooldown klik cek IP");
        // Daftar config VPN, migrasi, bendera
        check(Logic.shouldMigrateLegacyVpn("[Interface] x", 0), "migrasi config VPN lama");
        check(!Logic.shouldMigrateLegacyVpn("[Interface] x", 2), "config lama tidak dimigrasi dobel");
        check(Logic.vpnDisplayName("proton-netherlands-01.conf", 1).equals("proton netherlands 01"), "nama server dari file");
        check(Logic.countryCodeFromText("proton-netherlands-01").equals("NL"), "negara dari nama file");
        check(Logic.countryCodeFromText("server SG 01").equals("SG"), "kode negara dari nama");
        check(Logic.flagForCountryCode("ID").equals("🇮🇩"), "bendera Indonesia");
        check(Logic.vpnFlag("Server Jepang", "", "").equals("🇯🇵"), "bendera dari nama negara");
        check(Logic.vpnFlag("Server", "[Peer]\nEndpoint = sg.example.com:51820", "").equals("🇸🇬"), "bendera dari endpoint config");
        // v2.4 pilihan ketuk pegawai + anti-spam manual + negara VPN
        check(Logic.providerAt(Logic.providerIndex("groq")).equals("groq"), "chip provider groq");
        check(Logic.providerAt(Logic.providerIndex("aneh")).equals("manual"), "provider aneh jadi manual");
        check(Logic.defaultModel("groq").equals("openai/gpt-oss-20b"), "model groq otomatis pengganti llama pensiun");
        check(Logic.defaultModel("openrouter").equals("openrouter/free"), "model openrouter otomatis");
        check(Logic.defaultModel("gemini").startsWith("gemini-"), "model gemini otomatis");
        check(Logic.defaultModel("manual").isEmpty(), "manual tanpa model");
        check(Logic.modeAt(Logic.modeIndex("standby")).equals("standby")
                && Logic.MODE_LABELS[0].contains("Siaga hemat"), "chip mode siaga hemat default");
        check(Logic.modeAt(Logic.modeIndex("active")).equals("active")
                && Logic.modeAt(Logic.modeIndex("off")).equals("off"), "chip mode aktif/nonaktif");
        check(Logic.roleAt(Logic.roleIndex("Programmer"), "").equals("Programmer"), "chip peran programmer");
        check(Logic.roleAt(Logic.ROLE_OPTIONS.length - 1, "Editor").equals("Editor"), "peran lainnya custom");
        check(Logic.tokenLimitAt(Logic.tokenLimitIndex(20000), 0) == 20000, "chip token 20 ribu");
        check(Logic.tokenLimitAt(Logic.tokenLimitIndex(0), 0) == 0, "chip token tanpa batas");
        check(Logic.tokenLimitIndex(12345) == -1, "token custom masuk lanjutan");
        java.util.Set<String> shown = new java.util.HashSet<>();
        check(Logic.shouldShowManualNotice(shown, "g1", "muse"), "pemberitahuan manual pertama tampil");
        shown.add(Logic.manualNoticeKey("g1", "muse"));
        check(!Logic.shouldShowManualNotice(shown, "g1", "muse"), "pemberitahuan manual tidak berulang");
        check(Logic.shouldShowManualNotice(shown, "g2", "muse"), "grup lain boleh sekali");
        java.util.Set<String> seen = new java.util.HashSet<>();
        check(Logic.shouldKeepMessage(seen, "Sistem", "MANUAL", "👋 Muse 1 akun manual"), "spam manual lama pertama disimpan");
        check(!Logic.shouldKeepMessage(seen, "Sistem", "MANUAL", "👋 Muse 1 akun manual"), "spam manual lama berikutnya disembunyikan");
        check(Logic.shouldKeepMessage(seen, "Bran", "ATASAN", "halo"), "pesan Bran selalu tampil");
        check(Logic.shouldKeepMessage(seen, "Muse", "Admin", "halo Bran"), "balasan AI selalu tampil");
        check(Logic.vpnCountryLabel("proton-netherlands-01", "", "").contains("Belanda"), "label negara VPN belanda");
        check(Logic.vpnCountryLabel("server", "", "SG").contains("Singapura"), "label negara VPN singapura");
        check(Logic.vpnCountryLabel("server-xyz", "", "").contains("belum dikenali"), "negara VPN belum dikenali jelas");
        // v2.5 pemetaan provider-model, fallback 404, migrasi, anti-spam error
        check(Logic.modelAt("groq", 0).equals("openai/gpt-oss-20b")
                && Logic.modelAt("groq", 1).equals("openai/gpt-oss-120b"), "pilihan model groq");
        check(Logic.modelLabels("groq").length == Logic.modelValues("groq").length
                && Logic.modelLabels("openrouter").length == Logic.modelValues("openrouter").length
                && Logic.modelLabels("gemini").length == Logic.modelValues("gemini").length,
                "label model option semua provider");
        check(Logic.defaultModel("openrouter").equals("openrouter/free")
                && Logic.defaultModel("gemini").equals("gemini-flash-lite-latest"),
                "default openrouter dan gemini");
        check(Logic.isObsoleteModel("groq", "llama-3.3-70b-versatile")
                && Logic.isObsoleteModel("groq", "llama-3.1-8b-instant"), "model groq lama usang");
        check(Logic.migrateModel("groq", "llama-3.3-70b-versatile").equals("openai/gpt-oss-20b"),
                "migrasi groq 70b ke default baru");
        check(Logic.migrateModel("groq", "llama-3.1-8b-instant").equals("openai/gpt-oss-20b"),
                "migrasi groq 8b ke default baru");
        check(Logic.migrateModel("groq", "openai/gpt-oss-120b").equals("openai/gpt-oss-120b"),
                "model groq valid tidak diubah");
        check(Logic.migrateModel("openrouter", "model/lama:free").equals("openrouter/free"),
                "migrasi openrouter usang ke router gratis");
        check(Logic.migrateModel("gemini", "gemini-2.0-flash-lite").equals("gemini-flash-lite-latest"),
                "migrasi gemini usang ke default baru");
        check(Logic.migrateModel("manual", "apa saja").isEmpty(), "manual tanpa model sesudah migrasi");
        String[] groqFallback = Logic.fallbackModels("groq", "openai/gpt-oss-120b");
        check(groqFallback.length == 2 && groqFallback[0].equals("openai/gpt-oss-120b")
                && groqFallback[1].equals("openai/gpt-oss-20b"), "fallback groq dari model terpilih");
        String[] migratedFallback = Logic.fallbackModels("groq", "llama-3.3-70b-versatile");
        check(migratedFallback[0].equals("openai/gpt-oss-20b")
                && migratedFallback[1].equals("openai/gpt-oss-120b"), "fallback groq sesudah migrasi");
        check(Logic.fallbackModels("openrouter", "openrouter/free").length >= 3
                && Logic.fallbackModels("gemini", "gemini-flash-lite-latest").length >= 3,
                "fallback openrouter dan gemini tersedia");
        check(Logic.shouldTryNextModel(404) && !Logic.shouldTryNextModel(429)
                && !Logic.shouldTryNextModel(401), "hanya HTTP 404 coba model cadangan");
        check(Logic.modelIndex("groq", "llama-3.1-8b-instant") == 0
                && Logic.modelIndex("gemini", "gemini-2.5-flash-lite") == 1,
                "indeks model option sesudah migrasi");
        String err404 = "⚠️ Gagal merespons: Model/endpoint tidak ditemukan (HTTP 404).";
        check(Logic.isModelErrorMessage(err404), "error model 404 dikenali");
        java.util.Set<String> errSeen = new java.util.HashSet<>();
        check(!Logic.shouldKeepMessage(errSeen, "Muse", "Admin", err404),
                "gelembung error 404 pertama disembunyikan jadi kartu");
        check(!Logic.shouldKeepMessage(errSeen, "bran", "Admin", err404),
                "gelembung error 404 berulang tidak spam");
        java.util.Set<String> shownCards = new java.util.HashSet<>();
        check(Logic.shouldShowModelErrorCard(shownCards, "g1", "muse", err404),
                "kartu error model pertama tampil");
        shownCards.add(Logic.modelErrorKey("g1", "muse", err404));
        check(!Logic.shouldShowModelErrorCard(shownCards, "g1", "muse", err404),
                "kartu error model sama tidak berulang");
        check(Logic.VPN_COUNTRY_CHOICES.length >= 10
                && Logic.vpnCountryLabel("proton-netherlands-01", "", "").contains("Belanda"),
                "daftar server VPN asli dan pilihan negara tetap ada");
        // v2.6 pegawai manual dulu + anggota grup pilihan Bran + format chat
        check(Logic.defaultProviderForNewEmployee().equals("manual"),
                "pegawai baru default manual");
        check(Logic.providerForEmployeeSave(true, "groq").equals("manual")
                && Logic.providerForEmployeeSave(true, "gemini").equals("manual"),
                "tambah pegawai tidak langsung provider API");
        check(Logic.providerForEmployeeSave(false, "groq").equals("groq"),
                "edit pegawai lama provider tetap bisa diatur");
        check(Logic.isManualDefaultRole("Peneliti")
                && Logic.isManualDefaultRole("Programmer")
                && Logic.isManualDefaultRole("Penulis")
                && Logic.isManualDefaultRole("Pemeriksa")
                && Logic.isManualDefaultRole("Penerjemah"),
                "peran tim default manual");
        check(Logic.isSeedEmployee("123_Peneliti", "Peneliti", "Peneliti", "", false)
                && Logic.isSeedEmployee("999_Muse", "Muse", "Admin/Koordinator", "", false),
                "pegawai seed lama dikenali");
        check(!Logic.isSeedEmployee("emp_123", "Peneliti", "Peneliti", "", false),
                "peneliti buatan Bran bukan seed");
        check(!Logic.isSeedEmployee("emp_uuid", "Muse 1", "Muse", "profile_1", false),
                "akun tertaut Bran bukan seed");
        check(!Logic.isSeedEmployee("emp_456", "bran", "Admin/Koordinator", "", false),
                "bran koordinator buatan Bran bukan seed");
        check(Logic.isSeedEmployee("seed_id", "Apa Saja", "Pegawai AI", "", true),
                "penanda seed dikenali");
        check(!Logic.shouldKeepBuiltinGroupMember("emp:seed", "", true, true),
                "seed dikeluarkan dari grup kantor lama");
        check(Logic.shouldKeepBuiltinGroupMember("emp:seed", "bran", true, true),
                "seed yang Bran tambahkan sendiri tetap anggota");
        check(Logic.shouldKeepBuiltinGroupMember("emp:bran", "", true, false),
                "bran koordinator tetap anggota grup");
        check(Logic.shouldKeepBuiltinGroupMember("profile:muse1", "", true, false),
                "akun tertaut tetap anggota grup");
        check(!Logic.shouldKeepBuiltinGroupMember("emp:hilang", "bran", false, false),
                "anggota stale tidak tampil di header");
        check(!Logic.initialGroupMemberChecked(),
                "grup baru mulai kosong selain Bran");
        String formatted = Logic.formatChatText(
                "Halo Bran 👋\r\n\r\n\r\n- Poin satu  \r\n* Poin dua\n+ Poin tiga\n\nPenutup");
        check(formatted.equals("Halo Bran 👋\n\n• Poin satu\n• Poin dua\n• Poin tiga\n\nPenutup"),
                "format chat bullet dan enter rapi");
        check(Logic.formatChatText("Baris satu\nBaris dua").contains("\n"),
                "line break chat dipertahankan");
        check(Logic.chatFormatInstruction().contains("poin •")
                && Logic.chatFormatInstruction().contains("natural")
                && Logic.chatFormatInstruction().contains("enter"),
                "instruksi format balasan AI");
        check(Logic.greetingPrompt("Peneliti", "Grup Kantor AI").contains("natural"),
                "sapaan AI diarahkan format rapi");
        // v2.7 markdown tebal chat tanpa tanda bintang terlihat
        Logic.MarkdownBold bold = Logic.parseMarkdownBold(
                "• **Muse**\\n• **Deadline:** 5 hari\\n**Catatan:** siap");
        check(bold.text.equals("• Muse\\n• Deadline: 5 hari\\nCatatan: siap")
                && !bold.text.contains("**"),
                "markdown tebal dibersihkan dari tanda bintang");
        check(bold.boldRanges.size() == 3
                && bold.text.substring(bold.boldRanges.get(0)[0], bold.boldRanges.get(0)[1]).equals("Muse")
                && bold.text.substring(bold.boldRanges.get(1)[0], bold.boldRanges.get(1)[1]).equals("Deadline:")
                && bold.text.substring(bold.boldRanges.get(2)[0], bold.boldRanges.get(2)[1]).equals("Catatan:"),
                "rentang tebal markdown tepat");
        Logic.MarkdownBold unclosedBold = Logic.parseMarkdownBold("halo **belum ditutup");
        check(unclosedBold.text.equals("halo **belum ditutup") && unclosedBold.boldRanges.isEmpty(),
                "markdown tak berpasangan dibiarkan");
        check(Logic.parseMarkdownBold("__Penting__").text.equals("Penting"),
                "markdown garis bawah tebal");
        // v2.8 format chat WhatsApp/markdown, penanda tidak terlihat
        Logic.ChatFormat wa = Logic.parseChatFormat(
                "Halo *Bran*, ~coret~, `kode`, **tebal**, __kuat__");
        check(wa.text.equals("Halo Bran, coret, kode, tebal, kuat"),
                "format WA bersih tanpa penanda");
        check(wa.rangesOf(Logic.CHAT_BOLD).size() == 3
                && wa.rangesOf(Logic.CHAT_STRIKE).size() == 1
                && wa.rangesOf(Logic.CHAT_MONO).size() == 1,
                "rentang gaya WA tepat");
        Logic.ChatFormat waItalic = Logic.parseChatFormat("ini _miring WA_ ya");
        check(waItalic.text.equals("ini miring WA ya")
                && waItalic.rangesOf(Logic.CHAT_ITALIC).size() == 1,
                "miring garis bawah WA");
        Logic.ChatFormat shot = Logic.parseChatFormat(
                "• **Muse**\n• **Deadline:** 5 hari\n**Catatan:** siap");
        check(shot.text.equals("• Muse\n• Deadline: 5 hari\nCatatan: siap")
                && shot.rangesOf(Logic.CHAT_BOLD).size() == 3,
                "kasus screenshot poin tebal");
        Logic.ChatFormat mdItalic = Logic.parseChatFormat(
                "**Judul** lalu *miring markdown* dan _miring juga_");
        check(mdItalic.text.equals("Judul lalu miring markdown dan miring juga")
                && mdItalic.rangesOf(Logic.CHAT_ITALIC).size() == 2
                && mdItalic.rangesOf(Logic.CHAT_BOLD).size() == 1,
                "miring markdown bila ada konteks markdown");
        Logic.ChatFormat strike2 = Logic.parseChatFormat("~~salah~~ benar");
        check(strike2.text.equals("salah benar")
                && strike2.rangesOf(Logic.CHAT_STRIKE).size() == 1,
                "coret ganda markdown");
        Logic.ChatFormat codeBlock = Logic.parseChatFormat(
                "Contoh:\n```java\nint x = 2 * 3; // nama_file\n```\nSelesai");
        check(codeBlock.text.equals("Contoh:\nint x = 2 * 3; // nama_file\nSelesai")
                && codeBlock.rangesOf(Logic.CHAT_MONO).size() == 1,
                "blok kode tanpa penanda dan isi utuh");
        check(Logic.formatChatText("A\n\n```\nbaris 1\n\n\nbaris 2\n```\nB")
                .contains("baris 1\n\n\nbaris 2"),
                "enter di blok kode dipertahankan");
        Logic.ChatFormat safe = Logic.parseChatFormat(
                "Lihat https://contoh.id/a_b*c~d dan 2 * 3 * 4 dan 2*3*4 "
                        + "dan file nama_file_test.apk dan a~b");
        check(safe.text.contains("https://contoh.id/a_b*c~d")
                && safe.text.contains("2 * 3 * 4")
                && safe.text.contains("2*3*4")
                && safe.text.contains("nama_file_test.apk")
                && safe.text.contains("a~b") && safe.spans.isEmpty(),
                "URL perkalian nama file tidak dirusak");
        check(Logic.parseChatFormat("halo *belum ditutup").text
                .equals("halo *belum ditutup"),
                "penanda WA tak berpasangan dibiarkan");
        Logic.ChatFormat nested = Logic.parseChatFormat("**_tebal miring_**");
        check(nested.text.equals("tebal miring")
                && nested.rangesOf(Logic.CHAT_BOLD).size() == 1
                && nested.rangesOf(Logic.CHAT_ITALIC).size() == 1,
                "tebal miring bersarang");
        // v2.8 Beranda/avatar/pegawai
        check(Logic.accountVisibleOnHome("off")
                && Logic.accountVisibleOnHome("standby")
                && Logic.accountVisibleOnHome("active"),
                "semua akun tampil kartu di Beranda");
        check(!Logic.autoCreateEmployeeOnAccountAdd(),
                "tambah akun tidak otomatis membuat pegawai");
        check(Logic.normalizeAvatarEmoji("🦊", "🤖").equals("🦊")
                && Logic.normalizeAvatarEmoji("", "🧠").equals("🧠"),
                "emoji avatar pilihan dan bawaan layanan");
        check(Logic.avatarColorAt(1) == Logic.AVATAR_COLORS[1]
                && Logic.avatarColorIndex(Logic.AVATAR_COLORS[2]) == 2
                && Logic.avatarColorAt(99) == Logic.AVATAR_COLORS[0],
                "warna avatar pilihan ketuk");
        // v2.8 Budget per akun + batas persen
        check(Logic.tokenRemaining(12500, 20000) == 7500
                && Logic.tokenRemaining(25000, 20000) == 0,
                "sisa token budget");
        check(Logic.formatTokenCount(1017).equals("1.017")
                && Logic.formatTokenCount(20000).equals("20 rb")
                && Logic.formatTokenCount(1500000).equals("1,5 jt"),
                "format angka token ringkas");
        check(Logic.budgetSourceLabel("Muse", false, false)
                .equals("✋ Data Muse: diperbarui manual")
                && Logic.budgetSourceLabel("Groq", true, true)
                        .contains("API: otomatis"),
                "label sumber budget manual vs API");
        check(Logic.DEFAULT_USAGE_PERCENT == 90
                && Logic.normalizeUsagePercent(33) == 90
                && Logic.normalizeUsagePercent(75) == 75,
                "default batas persen aman 90");
        check(Logic.effectiveTokenLimit(20000, 90) == 18000
                && Logic.tokenReserve(20000, 90) == 2000
                && Logic.effectiveTokenLimit(20000, 25) == 5000,
                "batas efektif dan cadangan persen");
        check(Logic.apiHeldByPercent(18000, 20000, 90)
                && !Logic.apiHeldByPercent(17999, 20000, 90),
                "pegawai API ditahan di batas persen");
        check(Logic.usageWarningLevel(17000, 20000, 90) == 1
                && Logic.usageWarningLevel(18500, 20000, 90) == 2
                && Logic.usageWarningLevel(1000, 20000, 90) == 0,
                "peringatan manual mendekati/melewati batas");
        // v2.8 Brankas autentikasi perangkat
        check(Logic.vaultAuthDecision(false, true, false).equals("device")
                && Logic.vaultAuthDecision(false, false, false)
                        .equals("need_lock_screen"),
                "brankas baru pakai autentikasi HP atau arahan kunci layar");
        check(Logic.vaultAuthDecision(true, true, false).equals("legacy_migrate")
                && Logic.vaultAuthDecision(true, false, false).equals("legacy_only")
                && Logic.vaultAuthDecision(true, true, true).equals("device"),
                "migrasi brankas lama sekali ke autentikasi HP");
        check(Logic.normalizeWallpaper("gradasi_biru").equals("gradasi_biru")
                && Logic.normalizeWallpaper("aneh").equals("default")
                && Logic.wallpaperIndex("foto") == Logic.WALLPAPER_IDS.length - 1
                && Logic.wallpaperColor("mint") == 0xFFD1FAE5,
                "wallpaper grup pilihan ketuk dan reset bawaan");
        check(Logic.themeIsDark("dark", false)
                && !Logic.themeIsDark("light", true)
                && Logic.themeIsDark("system", true)
                && !Logic.themeIsDark("aneh", false)
                && Logic.themePrefIndex("dark") == 1,
                "mode terang malam ikuti HP");
        // v2.9 Beranda/Pegawai default kosong, seed tidak tampil
        check(!Logic.employeeVisibleInLists(true, false)
                && Logic.employeeVisibleInLists(true, true)
                && Logic.employeeVisibleInLists(false, false),
                "seed bawaan sembunyi, pegawai buatan Bran tampil");
        check(!Logic.employeeVisibleInLists(
                        Logic.isSeedEmployee("1_Peneliti", "Peneliti",
                                "Peneliti", "", true), false)
                && Logic.employeeVisibleInLists(
                        Logic.isSeedEmployee("emp_1", "Peneliti",
                                "Peneliti", "", false), true),
                "peneliti seed kosong, peneliti buatan Bran tampil");
        // v3.0 arah gelembung: AI bernama Bran tetap kiri, pemilik kanan
        check(Logic.senderKind("ai", "Bran", "Admin/Koordinator").equals("ai")
                && Logic.bubbleSide("ai", "Bran", "Admin/Koordinator").equals("left"),
                "AI bernama Bran tampil kiri");
        check(Logic.senderKind("", "Bran", "Admin/Koordinator").equals("ai")
                && Logic.bubbleSide("", "Bran", "Koordinator").equals("left"),
                "balasan AI lama bernama Bran tampil kiri");
        check(Logic.senderKind("owner", "Bran", "ATASAN").equals("owner")
                && Logic.bubbleSide("", "Bran", "ATASAN").equals("right"),
                "Bran pemilik tampil kanan");
        check(Logic.bubbleSide("", "Sistem", "GRUP").equals("center")
                && Logic.bubbleSide("system", "Sistem", "BUDGET").equals("center"),
                "sistem tampil tengah kecil");
        check(Logic.bubbleSide("", "Muse", "Admin/Koordinator").equals("left"),
                "pegawai AI lain tampil kiri");
        // v3.0 pemicu balasan pesan pemilik, sekali per putaran
        check(Logic.shouldReplyToOwner("standby", true, false)
                && Logic.shouldReplyToOwner("active", true, false),
                "API siaga dan aktif membalas pesan Bran");
        check(!Logic.shouldReplyToOwner("off", true, false)
                && !Logic.shouldReplyToOwner("standby", false, false),
                "nonaktif atau API belum siap tidak dipaksa");
        check(!Logic.shouldReplyToOwner("active", true, true),
                "satu pegawai sekali per putaran tanpa rantai");
        // v3.0 header grup ringkas: judul utuh di layar Bran
        check(Logic.groupHeaderTitleWidthDp(360) == 142
                && Logic.groupHeaderTitleFits(360)
                && Logic.groupHeaderTitleFits(411),
                "Grup Kantor AI muat utuh di header ringkas");
        check(Logic.bubbleColorIndex("emp_admin", "Muse",
                        "Admin/Koordinator", true) == -1
                && Logic.bubbleColorIndex("emp_bran", "Bran",
                        "Koordinator", false) == -1,
                "gelembung admin abu-abu khusus");
        int colorA = Logic.bubbleColorIndex("emp_a", "Peneliti", "Peneliti", false);
        check(colorA == Logic.bubbleColorIndex("emp_a", "Nama Baru", "Peneliti", false)
                && colorA >= 0 && colorA < Logic.BUBBLE_COLOR_COUNT,
                "warna gelembung konsisten per akun");
        java.util.Set<Integer> bubbleColors = new java.util.HashSet<>();
        for (int i = 0; i < 24; i++)
            bubbleColors.add(Logic.bubbleColorIndex("emp_" + i, "AI " + i, "Pegawai", false));
        check(bubbleColors.size() >= 6,
                "akun lain mendapat warna gelembung berbeda");
        check(Logic.joinGreetingText("Muse").startsWith("👋 Halo Bran!")
                && Logic.joinGreetingText("Muse").contains("Saya Muse"),
                "sapaan stiker anggota baru");
        // v3.1 bar Budget putih terang dengan track ungu kontras
        check(Logic.BUDGET_BAR_FILL_COLOR == 0xFFFFFFFF
                && Logic.budgetBarTrackColor(true) == 0xFF2A2566
                && Logic.budgetBarTrackColor(false) == 0xFF6D28D9,
                "isian bar budget putih di track ungu dark dan light");
        check(Logic.budgetBarOutlineColor(true) != Logic.BUDGET_BAR_FILL_COLOR
                && Logic.budgetBarOutlineColor(false) != Logic.BUDGET_BAR_FILL_COLOR,
                "outline bar budget kontras terhadap isian putih");
        // v3.2 chip flow tidak terjepit vertikal dan kartu ringkas
        check(Logic.flowRowCount(new int[]{90, 130, 90, 170}, 324, 6) == 2
                && Logic.flowRowCount(new int[]{300, 170}, 324, 6) == 2
                && Logic.flowRowCount(new int[]{80, 90}, 324, 6) == 1,
                "chip panjang membungkus ke baris baru");
        check(Logic.appHeaderTitleFits(360, true)
                && Logic.appHeaderTitleFits(411, true)
                && Logic.appHeaderTitleWidthDp(360, false) == 180,
                "judul Bran SatuAkun utuh dengan ikon VPN tema ringkas");
        // v3.2 routing nama anggota hemat token
        java.util.List<Integer> mentioned = Logic.mentionedNameIndexes(
                "muse 2 tugas sebagai apa?", new String[]{"bran", "Muse 2", "Muse"});
        check(mentioned.size() == 1 && mentioned.get(0) == 1,
                "sebut Muse 2 tidak ikut memanggil Muse");
        check(Logic.shouldRouteToMember(false, true, true, false, true, false)
                && !Logic.shouldRouteToMember(false, true, false, true, true, false),
                "sebut nama hanya anggota itu yang menjawab");
        check(Logic.shouldRouteToMember(false, false, false, true, true, false)
                && !Logic.shouldRouteToMember(false, false, false, false, true, false),
                "tanpa nama hanya Admin yang menjawab");
        check(Logic.asksAllMembers("kalian semua jawab ya")
                && Logic.asksAllMembers("semua pegawai tolong jawab")
                && Logic.asksAllMembers("akses penuh ke semua fitur AI")
                && Logic.shouldRouteToMember(true, false, false, false, true, false),
                "kata semua mandiri memanggil semua anggota");
        check(Logic.adminFallbackExplanation("Muse 2",
                        "masih Relay Manual").contains("Muse 2 belum bisa menjawab")
                && Logic.adminFallbackExplanation("Muse 2", "error")
                        .contains("token tidak boros"),
                "Admin menjelaskan anggota disebut yang gagal");
        check(Logic.replyQuoteText("Muse 2", "Tugas saya menyusun laporan")
                        .equals("↩️ Muse 2: Tugas saya menyusun laporan")
                && Logic.replyTargetsAi("ai")
                && !Logic.replyTargetsAi("owner")
                && !Logic.replyTargetsAi("system"),
                "reply mengutip dan mengarah hanya ke pengirim AI");
        // v3.3 album multi-media + caption
        check(Logic.albumLabel(2, 1, 0).contains("2 foto")
                && Logic.albumLabel(2, 1, 0).contains("1 video")
                && Logic.mediaDraftError("a.jpg", "photo", 100, 0, 0) == null
                && Logic.mediaDraftError("big.mp4", "video",
                        Logic.MAX_VIDEO_BYTES + 1, 0, 0).contains("terlalu besar")
                && Logic.mediaDraftError("x.jpg", "photo", 100,
                        Logic.MAX_ALBUM_ITEMS, 0).contains("maksimal"),
                "album banyak foto video dengan batas per item");
        // v3.3 mention #/@ picker dan routing identitas
        String[] token = Logic.mentionTokenAt("halo #Mu", 8);
        check(token != null && token[1].equals("#") && token[2].equals("Mu")
                && Logic.mentionTokenAt("halo @Muse 2", 12)[1].equals("@")
                && Logic.mentionTokenAt("email@contoh", 12) == null
                && Logic.insertMention("halo #Mu", 8, "Muse 2")
                        .equals("halo #Muse 2 "),
                "ketik hashtag atau at memunculkan mention anggota");
        java.util.List<Integer> explicit = Logic.explicitMentionIndexes(
                "#Muse 2 kerjakan ini, lapor ke @bran",
                new String[]{"bran", "Muse 2", "Muse"});
        check(explicit.size() == 2 && explicit.get(0) == 0
                && explicit.get(1) == 1,
                "mention eksplisit admin ke pegawai dan pegawai ke admin");
        check(Logic.replaceMentionName("#Muse 2 halo @Muse 2",
                        "Muse 2", "Muse Baru").equals("#Muse Baru halo @Muse Baru"),
                "mention lama mengikuti nama terbaru");
        check(Logic.shouldContinueChain(0, 1, false)
                && Logic.shouldContinueChain(1, 2, false)
                && !Logic.shouldContinueChain(2, 3, false)
                && !Logic.shouldContinueChain(0, 1, true)
                && !Logic.shouldContinueChain(0,
                        Logic.MAX_AI_REPLIES_PER_TURN, false),
                "rantai mention terbatas dan berhenti saat Bran menyela");
        check(Logic.wantsVideo("Muse 2 buatkan video promosi")
                && Logic.wantsVideo("Admin suruh dia kirim video")
                && !Logic.wantsVideo("video kemarin bagus")
                && Logic.videoSlides("Judul\n• Poin satu\n• Poin dua").size() == 3,
                "tugas video lokal terdeteksi dan naskah jadi slide");
        check(Logic.SKILL_IDS.length == Logic.SKILL_LABELS.length
                && Logic.defaultSkillsForRole("Penulis").contains("narasi")
                && Logic.defaultSkillsForRole("Programmer").contains("kode")
                && Logic.defaultSkillsForRole("Admin/Koordinator")
                        .contains("rencana")
                && Logic.skillLabel("video").contains("Video")
                && Logic.wantsImage("buatkan gambar poster kantor")
                && !Logic.wantsImage("gambar kemarin bagus"),
                "skill bawaan pegawai pilihan ketuk dan tugas gambar");
        // v3.4 catatan bug Bran
        check(Logic.asksAllMembers("#semua pendapat kalian?")
                && Logic.asksAllMembers("@semua jawab ya")
                && Logic.asksAllMembers("semua fitur bagus"),
                "#semua @semua dan semua polos semua anggota menjawab");
        check(Logic.replyQuoteText("Muse 2",
                        "*Hai Bran!* Saya **Muse 2**, anggota **Grup**.")
                        .equals("↩️ Muse 2: Hai Bran! Saya Muse 2, anggota Grup.")
                && !Logic.replyQuoteText("Muse 2", "**tebal** _miring_")
                        .contains("*"),
                "kutipan reply tanpa markdown mentah");
        check(Logic.friendlyMediaLabel("photo", 1).equals("Foto 1")
                && Logic.friendlyMediaLabel("photo", 3).equals("Foto 3")
                && Logic.friendlyMediaLabel("video", 2).equals("Video 2"),
                "label media ramah Foto 1 2 3");
        check(Logic.relevantForGeneralQuestion("tolong cek bug aplikasi ini",
                        "Programmer", "Kode")
                && !Logic.relevantForGeneralQuestion("halo apa kabar",
                        "Programmer", "Kode"),
                "pertanyaan umum memilih pegawai relevan");
        check(Logic.shouldCallMentionedAi(false, false, false, 0, 1, false)
                && Logic.shouldCallMentionedAi(false, false, false, 1, 2, false)
                && !Logic.shouldCallMentionedAi(true, false, false, 0, 1, false)
                && !Logic.shouldCallMentionedAi(false, true, false, 1, 2, false)
                && !Logic.shouldCallMentionedAi(false, false, false, 0, 1, true),
                "mention antar-AI memanggil yang disebut, terbatas");

        // v3.5 Impor Memori Akun manual per pegawai/akun tertaut
        String memPrompt = Logic.memoryImportPrompt("Muse 2", "Muse 2", "Muse");
        check(memPrompt.contains("RANGKUMAN MEMORI LENGKAP")
                && memPrompt.contains("Identitas Bran")
                && memPrompt.contains("Preferensi")
                && memPrompt.contains("Proyek")
                && memPrompt.contains("Akun dan layanan (tanpa rahasia)")
                && memPrompt.contains("Keputusan penting")
                && memPrompt.contains("Komitmen")
                && memPrompt.contains("gaya")
                && memPrompt.contains("jangan sertakan password, token, API key, cookie")
                && memPrompt.contains("jangan mengarang"),
                "prompt salin memori Muse terstruktur tanpa rahasia");
        check(Logic.cleanImportedMemory("```markdown\n# Memori\n\n\nIsi\n```")
                        .equals("# Memori\n\nIsi")
                && Logic.importedMemoryError("  ") != null
                && Logic.importedMemoryError("# Memori\nIsi") == null,
                "hasil tempel/file dibersihkan dan divalidasi");
        check(Logic.mergeImportedMemory("Lama", "Baru", false)
                        .equals("Lama\n\n---\n\nBaru")
                && Logic.mergeImportedMemory("Lama\n\nBaru", "Baru", false)
                        .equals("Lama\n\nBaru")
                && Logic.mergeImportedMemory("Lama", "Baru", true)
                        .equals("Baru"),
                "gabung memori impor tanpa dobel, ganti mengganti lama");
        check(Logic.isMemoryImportFile("memori.md", "")
                && Logic.isMemoryImportFile("memori.txt", "text/plain")
                && !Logic.isMemoryImportFile("foto.jpg", "image/jpeg"),
                "impor file hanya md dan txt");
        String memForPrompt = Logic.memoryForPrompt("Suka poin-poin",
                "# Memori Muse 2\nBran suka UI ungu", "Muse 2 • Muse");
        check(memForPrompt.contains("Memori impor dari akun aslimu")
                && memForPrompt.contains("Muse 2 • Muse")
                && memForPrompt.contains("Bran suka UI ungu")
                && memForPrompt.contains("Memori pribadimu")
                && memForPrompt.contains("Suka poin-poin"),
                "memori impor dan pribadi dipakai balasan grup pegawai");
        check(Logic.likelySecretInMemory("password: contoh")
                && Logic.likelySecretInMemory("token: contoh")
                && !Logic.likelySecretInMemory("Akun Muse 2, tanpa rahasia"),
                "peringatan rahasia pada hasil impor");
        // v3.6 gabungan semua API dalam satu pegawai
        check(Logic.validProvider("gabungan")
                && Logic.normalizeProvider("gabungan").equals("gabungan")
                && Logic.providerAt(Logic.providerIndex("gabungan"))
                        .equals("gabungan"),
                "provider gabungan valid dan terpetakan");
        check(Logic.combinedProviderOrder(false, false, true, true, true)
                        .equals(java.util.Arrays.asList(
                                "groq", "gemini", "openrouter")),
                "routing teks cepat Groq dulu lalu fallback");
        check(Logic.combinedProviderOrder(true, false, true, true, true)
                        .equals(java.util.Arrays.asList(
                                "gemini", "openrouter", "groq")),
                "routing media Gemini dulu lalu fallback");
        check(Logic.combinedProviderOrder(false, true, true, true, true)
                        .equals(java.util.Arrays.asList(
                                "openrouter", "groq", "gemini")),
                "routing tugas berat OpenRouter dulu lalu fallback");
        check(Logic.combinedProviderOrder(true, false, true, false, false)
                        .equals(java.util.Arrays.asList("groq"))
                && Logic.combinedProviderOrder(false, false,
                        false, false, false).isEmpty(),
                "routing hanya provider yang punya key");
        check(Logic.apiStatus("gabungan", "otomatis", "ada", true)
                        .equals("ready")
                && Logic.apiStatus("gabungan", "otomatis", "", true)
                        .equals("missing_key")
                && Logic.migrateModel("gabungan", "apa saja")
                        .equals("otomatis"),
                "status gabungan siap bila ada satu key");
        check(Logic.isHeavyTask("tolong analisis mendalam strategi ini")
                && !Logic.isHeavyTask("halo, apa kabar?")
                && Logic.isShortChat("halo")
                && Logic.isShortChat("hai astra")
                && !Logic.isShortChat("jelaskan panjang lebar tentang "
                        + "sejarah dan cara kerja semua hal ini ya"),
                "deteksi tugas berat dan sapaan pendek hemat token");
        check(Logic.geminiMimeSupported("image/jpeg")
                && Logic.geminiMimeSupported("video/mp4")
                && Logic.geminiMimeSupported("audio/mp4")
                && Logic.geminiMimeSupported("application/pdf")
                && Logic.geminiMimeSupported("text/plain")
                && !Logic.geminiMimeSupported("application/zip"),
                "mime media nyata Gemini didukung, zip tidak");
        check(Logic.compactSkillsLabel(java.util.Arrays.asList(
                        "Narasi", "Video", "Gambar", "Riset", "Kode"), 3)
                        .equals("Narasi \u2022 Video \u2022 Gambar \u2022 +2 lainnya"),
                "skill kartu ringkas maks tiga");
        String prCtx = Logic.prSocialContext("pr.social itu apa?",
                "# Memori\n- pr.social bran0: tugas like dan komentar IG/TikTok\n- UI ungu");
        check(prCtx.contains("like dan komentar IG/TikTok")
                && prCtx.contains("jangan jawab generik"),
                "konteks pr.social dari memori impor");
        check(Logic.prSocialContext("pr.social itu apa?")
                        .contains("bukan public relations umum")
                && Logic.prSocialContext("halo apa kabar").isEmpty(),
                "pr.social tanpa memori tetap bukan PR umum");
        // v3.7 kata kunci kalian/klian/semua dari Bran pemilik
        check(Logic.asksAllMembers("kalian pendapatnya gimana?", "owner")
                && Logic.asksAllMembers("KALIAN, jawab masing-masing!", "owner")
                && Logic.asksAllMembers("(kalian) tolong cek ini", "owner")
                && Logic.asksAllMembers("#kalian jawab ya", "owner")
                && Logic.asksAllMembers("@KALIAN jawab ya", "owner"),
                "kalian dari Bran memanggil semua yang siap");
        check(Logic.asksAllMembers("klian pendapatnya?", "owner")
                && Logic.asksAllMembers("KLIAN! jawab dong", "owner")
                && Logic.asksAllMembers("#klian cek ini", "owner")
                && Logic.asksAllMembers("@Klian cek ini", "owner"),
                "singkatan klian dari Bran memanggil semua");
        check(Logic.asksAllMembers("semua pendapatnya?", "owner")
                && Logic.asksAllMembers("SEMUA. Jawab masing-masing", "owner")
                && Logic.asksAllMembers("#semua jawab ya", "owner")
                && Logic.asksAllMembers("@SEMUA jawab ya", "owner"),
                "semua polos dan mention dari Bran memanggil semua");
        check(!Logic.asksAllMembers("berkalian itu bukan kata kunci", "owner")
                && !Logic.asksAllMembers("kalianku sayang", "owner")
                && !Logic.asksAllMembers("kliannya belum datang", "owner")
                && !Logic.asksAllMembers("kesemuanya bagus", "owner")
                && !Logic.asksAllMembers("semuanya bagus", "owner")
                && !Logic.asksAllMembers("#kalianku @kliannya semua2", "owner"),
                "kata mengandung rangkaian kalian klian semua tidak memicu");
        check(!Logic.asksAllMembers("kalian semua klian #semua", "ai")
                && !Logic.asksAllMembers("kalian semua klian #semua", "system")
                && !Logic.asksAllMembers("kalian semua klian #semua", null),
                "pesan AI atau sistem tidak memicu putaran semua");
        check(Logic.shouldRouteToMember(true, false, false, false, true, false)
                && Logic.shouldRouteToMember(true, true, false, true, true, false)
                && Logic.shouldReplyToOwner("standby", true, false)
                && Logic.shouldReplyToOwner("active", true, false)
                && !Logic.shouldReplyToOwner("off", true, false)
                && !Logic.shouldReplyToOwner("standby", false, false),
                "kata kunci semua hanya anggota siap siaga aktif menjawab");
        java.util.List<Integer> specificOnly = Logic.mentionedNameIndexes(
                "Muse 2 saja yang jawab", new String[]{"bran", "Muse 2", "Muse"});
        check(specificOnly.size() == 1 && specificOnly.get(0) == 1
                && Logic.shouldRouteToMember(false, true, true, false, true, false)
                && !Logic.shouldRouteToMember(false, true, false, true, true, false)
                && Logic.replyTargetsAi("ai")
                && !Logic.asksAllMembers("Muse 2 saja yang jawab", "owner"),
                "mention nama khusus dan reply lama tidak regresi");
        System.out.println("SEMUA UJI HOST LULUS: " + passed + " pemeriksaan");
    }
}
