package id.rifal.bransatuakun;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Logika murni Kantor AI, diuji di host tanpa Android. */
public final class Logic {
    public static final String MUSE_URL = "https://muse.ai";
    public static final String CLAUDE_URL = "https://claude.ai/login";
    public static final String CLAUDE_SIGNUP_URL = "https://claude.ai";

    private Logic() {}

    /**
     * Navigasi hierarkis sederhana seperti WhatsApp. Beralih tab tidak
     * menumpuk riwayat; tombol kembali selalu menuju induk logis layar ini,
     * bukan menelusuri menu-menu lama yang pernah dibuka.
     */
    public static final class NavigationHistory {
        public static final String ROOT = "Beranda";
        private String current = ROOT;
        private String tambahOrigin = "Akun";

        public String current() { return current; }
        public String tambahOrigin() { return tambahOrigin; }
        public boolean canGoBack() { return parentOf(current, tambahOrigin) != null; }
        public boolean atRoot() { return ROOT.equals(current); }

        /** Pindah layar tanpa menumpuk riwayat tab/menu lama. */
        public boolean navigate(String next) {
            String target = normalizeScreen(next);
            if (target.equals(current)) return false;
            if ("Tambah".equals(target)
                    && ("Akun".equals(current) || ROOT.equals(current))) {
                tambahOrigin = current;
            }
            current = target;
            return true;
        }

        /** Induk logis layar saat ini, atau null di Beranda. */
        public String back() {
            String parent = parentOf(current, tambahOrigin);
            if (parent == null) return null;
            current = parent;
            return current;
        }

        public static String parentOf(String screen, String tambahOrigin) {
            switch (normalizeScreen(screen)) {
                case "Grup": return "Chat";
                case "GrupInfo": return "Grup";
                case "Tambah":
                    return ROOT.equals(tambahOrigin) ? ROOT : "Akun";
                case "Pegawai":
                case "Brankas":
                case "VPN":
                case "Backup":
                case "Hasil": return "Menu";
                case "Akun":
                case "Chat":
                case "Budget":
                case "Menu": return ROOT;
                default: return null;
            }
        }

        /** Rantai induk untuk kompatibilitas snapshot lama. */
        public List<String> snapshotPrevious() {
            List<String> out = new ArrayList<>();
            String cursor = current;
            while (true) {
                String parent = parentOf(cursor, tambahOrigin);
                if (parent == null || out.contains(parent)) break;
                out.add(parent);
                cursor = parent;
            }
            return out;
        }

        public void restore(String restoredCurrent, List<String> restoredPrevious) {
            current = normalizeScreen(restoredCurrent);
            tambahOrigin = "Akun";
            if ("Tambah".equals(current) && restoredPrevious != null) {
                for (String screen : restoredPrevious) {
                    String normalized = normalizeScreen(screen);
                    if ("Akun".equals(normalized) || ROOT.equals(normalized)) {
                        tambahOrigin = normalized;
                        break;
                    }
                }
            }
        }

        public void restore(String restoredCurrent, String restoredTambahOrigin) {
            current = normalizeScreen(restoredCurrent);
            tambahOrigin = ROOT.equals(restoredTambahOrigin) ? ROOT : "Akun";
        }

        public static String normalizeScreen(String screen) {
            if (screen == null) return ROOT;
            switch (screen.trim()) {
                case "Beranda":
                case "Struktur":
                    return ROOT;
                case "Akun":
                case "Tambah":
                case "Chat":
                case "Grup":
                case "GrupInfo":
                case "Budget":
                case "Menu":
                case "Pegawai":
                case "Brankas":
                case "VPN":
                case "Backup":
                case "Hasil":
                    return screen.trim();
                default:
                    return ROOT;
            }
        }
    }

    /** URL resmi layanan yang namanya mirip, jangan sampai tertukar. */
    public static String serviceUrl(String service) {
        if (service == null) return "";
        String s = service.trim().toLowerCase(Locale.ROOT);
        if (s.equals("muse")) return MUSE_URL;
        if (s.equals("claude")) return CLAUDE_URL;
        return "";
    }

    /**
     * Perbaiki profil lama yang dibuat sebagai Muse tetapi salah membuka Claude.
     * Profil yang memang layanan Claude tidak diubah.
     */
    public static String migratedProfileUrl(String name, String service, String url) {
        if (url == null) return "";
        String svc = service == null ? "" : service.trim().toLowerCase(Locale.ROOT);
        String nm = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        boolean museProfile = svc.equals("muse")
                || (!svc.equals("claude") && (nm.equals("muse") || nm.startsWith("muse ")));
        String u = url.trim().toLowerCase(Locale.ROOT);
        if (museProfile && (u.equals("https://claude.ai") || u.startsWith("https://claude.ai/")
                || u.equals("https://www.claude.ai") || u.startsWith("https://www.claude.ai/"))) {
            return MUSE_URL;
        }
        return url;
    }

    public static String normalizeMode(String mode, boolean activeFallback) {
        if (mode == null) return activeFallback ? "standby" : "off";
        String m = mode.trim().toLowerCase(Locale.ROOT);
        if (m.equals("off") || m.equals("standby") || m.equals("active")) return m;
        return activeFallback ? "standby" : "off";
    }

    /** Beranda hanya menampilkan AI yang lagi kerja atau siaga. */
    public static boolean visibleOnHome(String mode) {
        return !"off".equals(normalizeMode(mode, true));
    }

    /** Nonaktif tidak pernah jalan. Siaga hemat hanya bila dipanggil. Aktif ikut putaran. */
    public static boolean shouldRun(String mode, boolean mentioned) {
        String m = normalizeMode(mode, true);
        if (m.equals("off")) return false;
        if (m.equals("standby")) return mentioned;
        return true;
    }

    /**
     * Identitas pengirim chat. Nama saja tidak cukup: pegawai AI bisa
     * bernama "Bran" seperti pemilik. Pesan lama tanpa senderKind
     * dikenali dari peran ATASAN (pemilik) / nama Sistem; selain itu AI.
     */
    public static String senderKind(String explicitKind, String who, String role) {
        String kind = explicitKind == null ? ""
                : explicitKind.trim().toLowerCase(Locale.ROOT);
        if (kind.equals("owner") || kind.equals("ai") || kind.equals("system"))
            return kind;
        if (role != null && role.trim().equalsIgnoreCase("ATASAN")) return "owner";
        if (who != null && who.trim().equalsIgnoreCase("Sistem")) return "system";
        return "ai";
    }

    /** Arah gelembung: pemilik kanan, AI kiri, sistem tengah kecil. */
    public static String bubbleSide(String explicitKind, String who, String role) {
        String kind = senderKind(explicitKind, who, role);
        if (kind.equals("owner")) return "right";
        if (kind.equals("system")) return "center";
        return "left";
    }

    /**
     * Pesan pemilik adalah panggilan langsung: anggota API Siaga/Aktif
     * membalas sekali per putaran. Nonaktif/manual/belum siap tidak
     * dipaksa; yang sudah membalas di putaran yang sama tidak berantai.
     */
    public static boolean shouldReplyToOwner(String mode, boolean apiReady,
                                             boolean alreadyRepliedThisRound) {
        if (!apiReady || alreadyRepliedThisRound) return false;
        String m = normalizeMode(mode, true);
        return m.equals("standby") || m.equals("active");
    }

    /**
     * Bran meminta semua anggota menjawab. Kata kunci mandiri
     * kalian/klian/semua (boleh #/@ di depan dan tanda baca di sekitarnya)
     * memanggil semua anggota siap, masing-masing menurut peran/pendapatnya.
     * Kata lain yang hanya mengandung rangkaian huruf itu tidak memicu.
     */
    public static boolean asksAllMembers(String text) {
        if (text == null) return false;
        if (java.util.regex.Pattern.compile(
                "(?<![\\p{L}\\p{N}_])[#@]?(?:kalian|klian|semua)"
                        + "(?![\\p{L}\\p{N}_])")
                .matcher(text.toLowerCase(Locale.ROOT)).find()) return true;
        String t = " " + text.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim() + " ";
        String[] phrases = {" semuanya jawab ", " masing masing jawab "};
        for (String phrase : phrases) if (t.contains(phrase)) return true;
        return false;
    }

    /**
     * Kata kunci semua hanya berlaku dari pesan/caption Bran pemilik.
     * Pesan AI/sistem yang berisi kalian/klian/semua tidak memicu putaran
     * semua, supaya balasan AI tidak berantai/loop.
     */
    public static boolean asksAllMembers(String text, String senderKind) {
        return "owner".equals(senderKind) && asksAllMembers(text);
    }

    /**
     * Indeks nama anggota yang disebut Bran. Nama terpanjang dicocokkan
     * dulu dan disamarkan, jadi "Muse 2" tidak ikut memanggil "Muse".
     */
    public static java.util.List<Integer> mentionedNameIndexes(
            String text, String[] names) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        if (text == null || names == null) return out;
        String work = " " + text.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ") + " ";
        Integer[] order = new Integer[names.length];
        for (int i = 0; i < names.length; i++) order[i] = i;
        java.util.Arrays.sort(order, (a, b) -> Integer.compare(
                names[b] == null ? 0 : names[b].trim().length(),
                names[a] == null ? 0 : names[a].trim().length()));
        for (int idx : order) {
            String name = names[idx] == null ? "" : names[idx].trim()
                    .toLowerCase(Locale.ROOT)
                    .replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
            if (name.isEmpty()) continue;
            String needle = " " + name + " ";
            int at = work.indexOf(needle);
            if (at < 0) continue;
            out.add(idx);
            char[] chars = work.toCharArray();
            for (int i = at + 1; i < at + needle.length() - 1; i++)
                chars[i] = '#';
            work = new String(chars);
        }
        java.util.Collections.sort(out);
        return out;
    }

    /**
     * Routing hemat token: sebut nama = hanya yang disebut; minta semua =
     * semua; tanpa nama = Admin saja (atau satu cadangan bila tak ada Admin).
     */
    public static boolean shouldRouteToMember(boolean asksAll,
            boolean mentionedAny, boolean isMentioned, boolean isAdmin,
            boolean hasAdmin, boolean isFallback) {
        if (asksAll) return true;
        if (mentionedAny) return isMentioned;
        return hasAdmin ? isAdmin : isFallback;
    }

    /** Penjelasan Admin bila anggota yang disebut tidak bisa menjawab. */
    public static String adminFallbackExplanation(String memberName,
            String reason) {
        String name = memberName == null || memberName.trim().isEmpty()
                ? "Anggota yang disebut" : memberName.trim();
        String why = reason == null || reason.trim().isEmpty()
                ? "belum bisa menjawab saat ini" : reason.trim();
        return "⚠️ Bran, " + name + " belum bisa menjawab karena " + why
                + ".\n\n• Anggota lain saya tahan agar token tidak boros."
                + "\n• Perbaiki pengaturan " + name
                + ", lalu panggil namanya lagi.";
    }

    /** Kutipan reply ringkas seperti WhatsApp. */
    public static String replyQuoteText(String name, String text) {
        String who = name == null || name.trim().isEmpty()
                ? "Pesan" : name.trim();
        String body = text == null ? "" : parseChatFormat(
                formatChatText(text)).text.trim()
                .replaceAll("\\s+", " ");
        if (body.length() > 90) body = body.substring(0, 87) + "…";
        return "↩️ " + who + (body.isEmpty() ? "" : ": " + body);
    }

    /** Reply ke AI mengarahkan hanya ke pengirim yang dikutip. */
    public static boolean replyTargetsAi(String senderKind) {
        return "ai".equals(senderKind);
    }

    /** Perintah membuat video (Bran/Admin), bukan sekadar membahas video. */
    public static boolean wantsVideo(String text) {
        if (text == null) return false;
        String t = " " + text.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim() + " ";
        if (!t.contains(" video ") && !t.contains(" vidio ")) return false;
        String[] verbs = {" buat ", " buatkan ", " bikin ", " bikinkan ",
                " kirim ", " kirimkan ", " hasilkan ", " render ",
                " bisa buat ", " tolong buat "};
        for (String verb : verbs) if (t.contains(verb)) return true;
        return false;
    }

    /** Potong hasil tugas jadi slide teks video lokal (maks 5). */
    public static java.util.List<String> videoSlides(String text) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (text != null) {
            for (String raw : text.split("\\n")) {
                String line = raw.trim()
                        .replaceAll("^[•\\-*+]\\s*", "")
                        .replace("**", "").replace("__", "").trim();
                if (line.length() < 3) continue;
                if (line.length() > 150) line = line.substring(0, 147) + "…";
                out.add(line);
                if (out.size() >= 5) break;
            }
        }
        if (out.isEmpty()) out.add("Video animasi lokal dari tugas grup.");
        return out;
    }

    public static final int MAX_ALBUM_ITEMS = 20;
    /** Batas balasan AI per pesan Bran agar kantor hidup tapi hemat. */
    public static final int MAX_AI_REPLIES_PER_TURN = 10;
    /** Rantai Admin->pegawai->Admin penutup; sesudah itu berhenti. */
    public static boolean shouldContinueChain(int depth, int replies,
                                              boolean branInterjected) {
        return !branInterjected && depth < 2
                && replies < MAX_AI_REPLIES_PER_TURN;
    }
    public static final long MAX_ALBUM_BYTES = 60L * 1024 * 1024;

    /** Label album media; caption Bran tetap teks utama bila diisi. */
    public static String albumLabel(int photos, int videos, int files) {
        java.util.List<String> parts = new java.util.ArrayList<>();
        if (photos > 0) parts.add("🖼 " + photos + " foto");
        if (videos > 0) parts.add("🎬 " + videos + " video");
        if (files > 0) parts.add("📎 " + files + " file");
        return parts.isEmpty() ? "📎 Media" : String.join(" • ", parts);
    }

    /** Label media ramah: Foto 1, Video 2, File 3 (bukan nama file teknis). */
    public static String friendlyMediaLabel(String kind, int index) {
        String k = kind == null ? "" : kind.trim().toLowerCase(Locale.ROOT);
        String base = k.equals("photo") ? "Foto"
                : k.equals("video") ? "Video"
                : k.equals("voice") ? "Voice" : "File";
        return base + " " + Math.max(1, index);
    }

    /**
     * Pegawai relevan untuk pertanyaan umum (tanpa mention/reply):
     * cocokkan kata tugas dengan peran/skill, agar yang menjawab sesuai
     * kebutuhan dan tidak semua bangun memboroskan token.
     */
    public static boolean relevantForGeneralQuestion(String text,
            String role, String skills) {
        if (text == null) return false;
        String t = " " + text.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ") + " ";
        String who = ((role == null ? "" : role) + " "
                + (skills == null ? "" : skills)).toLowerCase(Locale.ROOT);
        String[][] groups = {
            {"programmer", "kode", "program", "aplikasi", "bug", "error"},
            {"peneliti", "riset", "data", "cari", "analisis", "fakta"},
            {"penulis", "narasi", "tulis", "cerita", "caption", "puisi"},
            {"pemeriksa", "periksa", "cek", "review", "koreksi"},
            {"video", "video", "film", "animasi"},
            {"gambar", "gambar", "poster", "desain", "visual"},
            {"bangunan", "bangunan", "rumah", "arsitektur", "denah"},
            {"dokumen", "dokumen", "surat", "laporan", "file"},
            {"penerjemah", "terjemah", "translate", "bahasa inggris"},
            {"suara", "suara", "voice", "audio", "lagu"}};
        for (String[] g : groups) {
            if (!who.contains(g[0])) continue;
            for (int i = 1; i < g.length; i++)
                if (t.contains(" " + g[i] + " ")) return true;
        }
        return false;
    }

    /** Mention antar-AI boleh memanggil anggota lain, tetap terbatas. */
    public static boolean shouldCallMentionedAi(boolean sameEmployee,
            boolean alreadyReplied, boolean adminClosing, int depth,
            int replies, boolean branInterjected) {
        if (sameEmployee || branInterjected) return false;
        if (alreadyReplied && !adminClosing) return false;
        return shouldContinueChain(depth, replies, false);
    }

    /** Error per item album; null berarti item boleh masuk draft. */
    public static String mediaDraftError(String name, String kind, long size,
                                         int currentCount, long currentBytes) {
        String label = name == null || name.trim().isEmpty() ? "Media" : name.trim();
        if (currentCount >= MAX_ALBUM_ITEMS)
            return label + ": album maksimal " + MAX_ALBUM_ITEMS + " item";
        if (size > maxMediaBytes(kind))
            return label + ": terlalu besar (maks "
                    + (maxMediaBytes(kind) / (1024 * 1024)) + " MB)";
        if (currentBytes + size > MAX_ALBUM_BYTES)
            return label + ": total album melebihi "
                    + (MAX_ALBUM_BYTES / (1024 * 1024)) + " MB";
        return null;
    }

    /**
     * Token mention yang sedang diketik di posisi kursor.
     * Mengembalikan {start, trigger, query} atau null. Trigger # atau @
     * harus di awal kata agar email/hashtag tengah kata tidak memicu.
     */
    public static String[] mentionTokenAt(String text, int cursor) {
        if (text == null) return null;
        int end = Math.max(0, Math.min(cursor, text.length()));
        int start = end;
        while (start > 0) {
            char c = text.charAt(start - 1);
            if (c == '#' || c == '@') { start--; break; }
            if (c == '\n') return null;
            start--;
            if (end - start > 40) return null;
        }
        if (start >= end) return null;
        char trigger = text.charAt(start);
        if (trigger != '#' && trigger != '@') return null;
        if (start > 0 && !Character.isWhitespace(text.charAt(start - 1)))
            return null;
        String query = text.substring(start + 1, end);
        if (query.contains("#") || query.contains("@")) return null;
        return new String[]{String.valueOf(start), String.valueOf(trigger), query};
    }

    /** Sisipkan mention terpilih mengganti token yang sedang diketik. */
    public static String insertMention(String text, int cursor, String name) {
        String[] token = mentionTokenAt(text, cursor);
        if (token == null || name == null || name.trim().isEmpty()) return text;
        int start = Integer.parseInt(token[0]);
        int end = Math.max(start, Math.min(cursor, text.length()));
        return text.substring(0, start) + token[1] + name.trim() + " "
                + text.substring(end);
    }

    /**
     * Teks mention lama mengikuti nama terbaru: #NamaLama/@NamaLama
     * diganti trigger yang sama + nama sekarang (identitas tertaut).
     */
    public static String replaceMentionName(String text, String oldName,
                                            String currentName) {
        if (text == null || oldName == null || oldName.trim().isEmpty()
                || currentName == null || currentName.trim().isEmpty()
                || oldName.trim().equals(currentName.trim())) return text;
        String out = text;
        for (String trigger : new String[]{"#", "@"}) {
            out = out.replace(trigger + oldName.trim(),
                    trigger + currentName.trim());
        }
        return out;
    }

    /** Mention eksplisit #Nama/@Nama dalam teks (bukan sebutan biasa). */
    public static java.util.List<Integer> explicitMentionIndexes(
            String text, String[] names) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        if (text == null || names == null) return out;
        String lower = text.toLowerCase(Locale.ROOT);
        Integer[] order = new Integer[names.length];
        for (int i = 0; i < names.length; i++) order[i] = i;
        java.util.Arrays.sort(order, (a, b) -> Integer.compare(
                names[b] == null ? 0 : names[b].trim().length(),
                names[a] == null ? 0 : names[a].trim().length()));
        String work = lower;
        for (int idx : order) {
            String name = names[idx] == null ? "" : names[idx].trim()
                    .toLowerCase(Locale.ROOT);
            if (name.isEmpty()) continue;
            boolean found = work.contains("#" + name)
                    || work.contains("@" + name);
            if (!found) continue;
            out.add(idx);
            work = work.replace("#" + name, "#")
                    .replace("@" + name, "@");
        }
        java.util.Collections.sort(out);
        return out;
    }

    /** Lebar judul header aplikasi sesudah ikon VPN/tema ringkas (dp). */
    public static int appHeaderTitleWidthDp(int screenWidthDp,
            boolean hasBack) {
        // padding 24 + avatar 44 + jarak 8 + VPN 38 + tema 58 + jarak 8
        // (+ kembali 36 + jarak 6 bila tampil).
        return Math.max(0, screenWidthDp - 180 - (hasBack ? 42 : 0));
    }

    public static boolean appHeaderTitleFits(int screenWidthDp,
            boolean hasBack) {
        // "Bran SatuAkun" 13 karakter pada 18sp kira-kira 126dp.
        return appHeaderTitleWidthDp(screenWidthDp, hasBack) >= 126;
    }

    /** Jumlah baris chip flow; chip panjang turun baris, tidak terjepit. */
    public static int flowRowCount(int[] widthsDp, int availableDp,
            int gapDp) {
        if (widthsDp == null || widthsDp.length == 0) return 0;
        int rows = 1;
        int used = 0;
        for (int width : widthsDp) {
            int w = Math.max(0, Math.min(width, Math.max(0, availableDp)));
            if (used > 0 && used + gapDp + w > availableDp) {
                rows++;
                used = w;
            } else {
                used += (used > 0 ? gapDp : 0) + w;
            }
        }
        return rows;
    }

    /** Lebar judul header grup ringkas (dp) sesudah ikon-ikon kecil. */
    public static int groupHeaderTitleWidthDp(int screenWidthDp) {
        // padding 16 + kembali 36 + avatar 38 + jarak 14
        // + VPN 34 + tema 34 + titik tiga 34 + jarak ikon 12 = 218.
        return Math.max(0, screenWidthDp - 218);
    }

    /** Perkiraan "Grup Kantor AI" muat utuh di judul header ringkas. */
    public static boolean groupHeaderTitleFits(int screenWidthDp) {
        // 15 karakter pada 16sp kira-kira 118dp.
        return groupHeaderTitleWidthDp(screenWidthDp) >= 118;
    }

    public static final int BUBBLE_COLOR_COUNT = 8;

    /**
     * Indeks warna gelembung AI yang konsisten per akun/pegawai.
     * -1 khusus Admin (abu-abu). Akun lain memakai hash stabil dari
     * senderId (atau nama+peran untuk pesan lama) ke 8 warna berbeda.
     */
    public static int bubbleColorIndex(String senderId, String who,
                                       String role, boolean admin) {
        String r = role == null ? "" : role.toLowerCase(Locale.ROOT);
        if (admin || r.contains("admin") || r.contains("koordinator"))
            return -1;
        String key = senderId != null && !senderId.trim().isEmpty()
                ? senderId.trim()
                : ((who == null ? "ai" : who.trim()) + "|" + r);
        return Math.floorMod(key.hashCode(), BUBBLE_COLOR_COUNT);
    }

    public static boolean isGreetingMessage(String text) {
        if (text == null) return false;
        String t = " " + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ") + " ";
        return t.contains(" halo ") || t.contains(" hai ") || t.contains(" hello ")
                || t.contains(" assalamualaikum ") || t.contains(" selamat pagi ")
                || t.contains(" selamat siang ") || t.contains(" selamat sore ")
                || t.contains(" selamat malam ");
    }

    public static boolean mentionedIn(String text, String name, String role) {
        if (text == null) return false;
        String t = " " + text.toLowerCase(Locale.ROOT) + " ";
        if (t.contains("semua pegawai") || isGreetingMessage(text)) return true;
        if (name != null && !name.trim().isEmpty()
                && t.contains(name.trim().toLowerCase(Locale.ROOT))) return true;
        if (role != null && !role.trim().isEmpty()) {
            for (String part : role.toLowerCase(Locale.ROOT).split("[/,]")) {
                String p = part.trim();
                if (p.length() >= 4 && t.contains(p)) return true;
            }
        }
        return false;
    }

    public static long remaining(long used, long limit) {
        if (limit <= 0) return 0;
        return Math.max(0, limit - Math.max(0, used));
    }

    public static int percentUsed(long used, long limit) {
        if (limit <= 0) return 100;
        long p = Math.max(0, used) * 100 / limit;
        return (int) Math.min(100, p);
    }

    public static boolean budgetReached(long used, long limit) {
        return limit > 0 && used >= limit;
    }

    public static boolean isFreeModel(String provider, String model) {
        if (provider == null || model == null || model.trim().isEmpty()) return false;
        String p = provider.trim().toLowerCase(Locale.ROOT);
        String m = model.trim().toLowerCase(Locale.ROOT);
        if (m.contains("pro") && p.equals("gemini")) return false;
        switch (p) {
            case "openrouter":
                return m.equals("openrouter/free") || m.endsWith(":free");
            case "groq":
                return m.contains("llama") || m.contains("mixtral") || m.contains("gemma")
                        || m.contains("qwen") || m.contains("deepseek") || m.contains("gpt-oss");
            case "gemini":
                return m.startsWith("gemini-") && !m.contains("pro")
                        && !m.contains("image") && !m.contains("tts") && !m.contains("live");
            default:
                return false;
        }
    }


    // Pilihan pegawai: diketuk, bukan diketik manual.
    public static final String[] PROVIDER_VALUES = {"manual", "gabungan", "groq", "openrouter", "gemini"};
    public static final String[] PROVIDER_LABELS = {"👋 Manual", "🧩 Gabungan Semua", "⚡ Groq", "🌐 OpenRouter", "✨ Gemini"};
    /** Provider API yang bisa digabung dalam satu pegawai. */
    public static final String[] API_PROVIDERS = {"groq", "gemini", "openrouter"};
    public static String providerDisplayName(String provider) {
        switch (normalizeProvider(provider)) {
            case "gabungan": return "🧩 Gabungan Semua";
            case "groq": return "⚡ Groq";
            case "gemini": return "✨ Gemini";
            case "openrouter": return "🌐 OpenRouter";
            default: return "👋 Manual";
        }
    }
    /**
     * Routing Mode Otomatis Gabungan, hemat token:
     * media -> Gemini dulu; tugas berat -> OpenRouter dulu;
     * chat teks cepat -> Groq dulu. Hanya provider ber-key yang masuk,
     * sisanya jadi fallback berurutan bila error/kosong.
     */
    public static java.util.List<String> combinedProviderOrder(
            boolean hasMedia, boolean heavyTask,
            boolean hasGroq, boolean hasGemini, boolean hasOpenRouter) {
        String[] order = hasMedia
                ? new String[]{"gemini", "openrouter", "groq"}
                : heavyTask
                ? new String[]{"openrouter", "groq", "gemini"}
                : new String[]{"groq", "gemini", "openrouter"};
        java.util.List<String> out = new ArrayList<>();
        for (String prov : order) {
            boolean has = prov.equals("groq") ? hasGroq
                    : prov.equals("gemini") ? hasGemini : hasOpenRouter;
            if (has) out.add(prov);
        }
        return out;
    }
    /** Tugas berat: layak model cadangan kuat, bukan chat cepat. */
    public static boolean isHeavyTask(String text) {
        if (text == null) return false;
        String t = text.toLowerCase(Locale.ROOT);
        if (t.length() > 700) return true;
        String[] markers = {"analisis mendalam", "riset mendalam",
                "buat aplikasi", "bikin aplikasi", "kode lengkap",
                "program lengkap", "laporan lengkap", "strategi",
                "bandingkan secara", "perencanaan", "arsitektur",
                "debug", "perbaiki bug", "tulis panjang", "esai",
                "business plan", "rencana bisnis"};
        for (String m : markers) if (t.contains(m)) return true;
        return false;
    }
    /** Sapaan/pesan pendek: prompt ringkas agar token jauh lebih hemat. */
    public static boolean isShortChat(String text) {
        if (text == null) return true;
        String t = text.trim();
        return t.length() <= 40 || isGreetingMessage(t) && t.length() <= 80;
    }
    /** MIME yang diterima Gemini sebagai inline_data. */
    public static boolean geminiMimeSupported(String mime) {
        if (mime == null) return false;
        String m = mime.trim().toLowerCase(Locale.ROOT);
        return m.equals("image/jpeg") || m.equals("image/png")
                || m.equals("image/webp") || m.equals("image/heic")
                || m.equals("image/heif")
                || m.equals("audio/wav") || m.equals("audio/x-wav")
                || m.equals("audio/mpeg") || m.equals("audio/mp3")
                || m.equals("audio/aiff") || m.equals("audio/aac")
                || m.equals("audio/ogg") || m.equals("audio/flac")
                || m.equals("audio/mp4") || m.equals("audio/m4a")
                || m.equals("video/mp4") || m.equals("video/mpeg")
                || m.equals("video/mov") || m.equals("video/quicktime")
                || m.equals("video/avi") || m.equals("video/x-msvideo")
                || m.equals("video/webm") || m.equals("video/wmv")
                || m.equals("video/3gpp")
                || m.equals("application/pdf")
                || m.startsWith("text/");
    }
    /** Label skill ringkas kartu: maks N + sisanya. */
    public static String compactSkillsLabel(java.util.List<String> labels,
                                            int max) {
        if (labels == null || labels.isEmpty()) return "—";
        int show = Math.max(1, Math.min(max, labels.size()));
        String joined = String.join(" • ", labels.subList(0, show));
        if (labels.size() > show)
            joined += " • +" + (labels.size() - show) + " lainnya";
        return joined;
    }
    /**
     * Konteks pr.social dari memori Bran (impor/bersama/pribadi):
     * ambil baris relevan saja. Tanpa memori, tetap jelaskan pr.social
     * yang dimaksud Bran adalah platform tugas media sosial, bukan
     * public relations umum.
     */
    public static String prSocialContext(String ownerText, String... memories) {
        if (ownerText == null) return "";
        String t = ownerText.toLowerCase(Locale.ROOT);
        if (!t.contains("pr.social") && !t.contains("pr social")
                && !t.contains("prsocial")) return "";
        StringBuilder found = new StringBuilder();
        if (memories != null) for (String mem : memories) {
            if (mem == null) continue;
            for (String line : mem.split("\n")) {
                String l = line.trim();
                String low = l.toLowerCase(Locale.ROOT);
                if (l.length() < 8 || l.length() > 300) continue;
                if (low.contains("pr.social") || low.contains("pr social")
                        || low.contains("prsocial")) {
                    if (found.indexOf(l) < 0) found.append("- ").append(l).append("\n");
                    if (found.length() > 700) break;
                }
            }
            if (found.length() > 700) break;
        }
        if (found.length() > 0)
            return "\nKonteks pr.social dari memori Bran (pakai ini, jangan jawab generik):\n"
                    + found;
        return "\nCatatan konteks: pr.social yang dimaksud Bran adalah platform "
                + "tugas media sosial (like/komentar Instagram/TikTok), bukan "
                + "public relations umum. Jawab sesuai konteks itu dan jangan "
                + "mengarang saldo/tugas yang tidak Bran sebutkan.";
    }
    public static final String[] MODE_VALUES = {"standby", "active", "off"};
    public static final String[] MODE_LABELS = {"🌙 Siaga hemat", "▶ Aktif", "⏸ Nonaktif"};
    public static final String[] ROLE_OPTIONS = {
            "Admin/Koordinator", "Peneliti", "Programmer", "Penulis",
            "Pemeriksa", "Penerjemah", "Pegawai AI", "Lainnya"
    };
    // Skill bawaan Muse untuk semua pegawai: pilihan ketuk di Edit Pegawai.
    public static final String[] SKILL_IDS = {
            "narasi", "video", "gambar", "riset", "kode", "desain",
            "dokumen", "pemeriksa", "terjemah", "data", "rencana", "suara"
    };
    public static final String[] SKILL_LABELS = {
            "✍️ Narasi", "🎬 Video Kecil", "🖼 Gambar", "🔎 Riset",
            "💻 Kode", "🏗 Bangunan/Desain", "📄 Dokumen", "✅ Pemeriksa",
            "🌐 Penerjemah", "📊 Data", "🗂 Rencana", "🎙 Suara"
    };
    public static String skillLabel(String id) {
        for (int i = 0; i < SKILL_IDS.length; i++)
            if (SKILL_IDS[i].equals(id)) return SKILL_LABELS[i];
        return id == null ? "" : id;
    }
    /** Skill awal masuk akal per peran; Bran bebas mengubah pilihan ketuk. */
    public static java.util.List<String> defaultSkillsForRole(String role) {
        String r = role == null ? "" : role.toLowerCase(Locale.ROOT);
        java.util.List<String> out = new java.util.ArrayList<>();
        if (r.contains("admin") || r.contains("koordinator")) {
            out.add("rencana"); out.add("narasi"); out.add("pemeriksa");
        } else if (r.contains("peneliti")) {
            out.add("riset"); out.add("data"); out.add("dokumen");
        } else if (r.contains("programmer")) {
            out.add("kode"); out.add("desain"); out.add("pemeriksa");
        } else if (r.contains("penulis")) {
            out.add("narasi"); out.add("dokumen"); out.add("video");
        } else if (r.contains("pemeriksa")) {
            out.add("pemeriksa"); out.add("riset");
        } else if (r.contains("penerjemah")) {
            out.add("terjemah"); out.add("narasi");
        } else {
            out.add("narasi"); out.add("riset");
        }
        return out;
    }
    /** Perintah membuat gambar/poster lokal. */
    public static boolean wantsImage(String text) {
        if (text == null) return false;
        String t = " " + text.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim() + " ";
        if (!t.contains(" gambar ") && !t.contains(" poster ")
                && !t.contains(" ilustrasi ")) return false;
        String[] verbs = {" buat ", " buatkan ", " bikin ", " bikinkan ",
                " kirim ", " kirimkan ", " hasilkan ", " bisa buat "};
        for (String verb : verbs) if (t.contains(verb)) return true;
        return false;
    }

    public static String normalizeProvider(String provider) {
        if (provider == null) return "manual";
        String p = provider.trim().toLowerCase(Locale.ROOT);
        return validProvider(p) ? p : "manual";
    }
    public static int providerIndex(String provider) {
        String p = normalizeProvider(provider);
        for (int i = 0; i < PROVIDER_VALUES.length; i++)
            if (PROVIDER_VALUES[i].equals(p)) return i;
        return 0;
    }
    public static String providerAt(int index) {
        return PROVIDER_VALUES[Math.max(0, Math.min(index, PROVIDER_VALUES.length - 1))];
    }
    // Model pilihan ketuk. Groq Llama 3.1/3.3 lama sudah pensiun untuk
    // tier gratis/developer (HTTP 404), pengganti resminya GPT-OSS.
    public static String[] modelValues(String provider) {
        switch (normalizeProvider(provider)) {
            case "groq": return new String[]{"openai/gpt-oss-20b", "openai/gpt-oss-120b"};
            case "openrouter": return new String[]{"openrouter/free",
                    "nvidia/nemotron-3-ultra-550b-a55b:free",
                    "google/gemma-4-31b-it:free"};
            case "gemini": return new String[]{"gemini-flash-lite-latest",
                    "gemini-2.5-flash-lite", "gemini-flash-latest"};
            default: return new String[]{};
        }
    }
    public static String[] modelLabels(String provider) {
        switch (normalizeProvider(provider)) {
            case "groq": return new String[]{"⚡ GPT-OSS 20B Cepat", "🧠 GPT-OSS 120B Pintar"};
            case "openrouter": return new String[]{"🌐 Gratis Otomatis",
                    "🚀 Nemotron Ultra Gratis", "💎 Gemma 4 Gratis"};
            case "gemini": return new String[]{"✨ Flash-Lite Terbaru",
                    "⚡ 2.5 Flash-Lite", "🌟 Flash Terbaru"};
            default: return new String[]{"👋 Manual"};
        }
    }
    public static String defaultModel(String provider) {
        String[] values = modelValues(provider);
        return values.length == 0 ? "" : values[0];
    }
    public static boolean isKnownModel(String provider, String model) {
        if (model == null) return false;
        for (String value : modelValues(provider))
            if (value.equals(model.trim())) return true;
        return false;
    }
    /** Model lama/usang atau tidak lagi ada di pilihan provider. */
    public static boolean isObsoleteModel(String provider, String model) {
        String p = normalizeProvider(provider);
        if (p.equals("manual")) return model != null && !model.trim().isEmpty();
        if (p.equals("gabungan")) return !"otomatis".equals(model);
        if (model == null || model.trim().isEmpty()) return true;
        return !isKnownModel(p, model);
    }
    /**
     * Migrasi model pegawai lama ke pilihan yang tersedia. API key tidak
     * disentuh di sini; pemanggil hanya mengganti field model pegawai.
     */
    public static String migrateModel(String provider, String model) {
        String p = normalizeProvider(provider);
        if (p.equals("manual")) return "";
        if (p.equals("gabungan")) return "otomatis";
        return isKnownModel(p, model) ? model.trim() : defaultModel(p);
    }
    public static int modelIndex(String provider, String model) {
        String migrated = migrateModel(provider, model);
        String[] values = modelValues(provider);
        for (int i = 0; i < values.length; i++)
            if (values[i].equals(migrated)) return i;
        return 0;
    }
    public static String modelAt(String provider, int index) {
        String[] values = modelValues(provider);
        if (values.length == 0) return "";
        return values[Math.max(0, Math.min(index, values.length - 1))];
    }
    /** Urutan coba: model terpilih hasil migrasi, lalu cadangan provider sama. */
    public static String[] fallbackModels(String provider, String selectedModel) {
        List<String> out = new ArrayList<>();
        String selected = migrateModel(provider, selectedModel);
        if (!selected.isEmpty()) out.add(selected);
        for (String value : modelValues(provider))
            if (!out.contains(value)) out.add(value);
        return out.toArray(new String[0]);
    }
    public static boolean shouldTryNextModel(int httpStatus) {
        return httpStatus == 404;
    }
    public static int modeIndex(String mode) {
        String m = normalizeMode(mode, true);
        for (int i = 0; i < MODE_VALUES.length; i++)
            if (MODE_VALUES[i].equals(m)) return i;
        return 0;
    }
    public static String modeAt(int index) {
        return MODE_VALUES[Math.max(0, Math.min(index, MODE_VALUES.length - 1))];
    }
    public static int roleIndex(String role) {
        if (role != null) for (int i = 0; i < ROLE_OPTIONS.length - 1; i++)
            if (ROLE_OPTIONS[i].equalsIgnoreCase(role.trim())) return i;
        return ROLE_OPTIONS.length - 1;
    }
    public static String roleAt(int index, String customRole) {
        int i = Math.max(0, Math.min(index, ROLE_OPTIONS.length - 1));
        if (i == ROLE_OPTIONS.length - 1)
            return customRole == null || customRole.trim().isEmpty() ? "Pegawai AI" : customRole.trim();
        return ROLE_OPTIONS[i];
    }

    public static final long[] TOKEN_LIMIT_VALUES = {5000, 20000, 50000, 100000, 0};
    public static final String[] TOKEN_LIMIT_LABELS = {
            "5 ribu", "20 ribu", "50 ribu", "100 ribu", "Tanpa batas"
    };
    public static int tokenLimitIndex(long limit) {
        for (int i = 0; i < TOKEN_LIMIT_VALUES.length; i++)
            if (TOKEN_LIMIT_VALUES[i] == limit) return i;
        return -1;
    }
    public static long tokenLimitAt(int index, long customLimit) {
        int i = Math.max(0, Math.min(index, TOKEN_LIMIT_VALUES.length - 1));
        return TOKEN_LIMIT_VALUES[i];
    }

    /** Pemberitahuan manual/API cukup sekali per anggota per grup. */
    public static String manualNoticeKey(String groupId, String memberId) {
        return (groupId == null ? "" : groupId) + "|" + (memberId == null ? "" : memberId);
    }
    public static boolean shouldShowManualNotice(Set<String> shown, String groupId, String memberId) {
        return shown == null || !shown.contains(manualNoticeKey(groupId, memberId));
    }
    public static boolean isManualNotice(String who, String role) {
        return "Sistem".equals(who) && ("MANUAL".equals(role) || "API".equals(role));
    }
    /** Kunci dedupe gelembung sistem lama yang sudah terlanjur spam. */
    public static String manualNoticeDedupeKey(String who, String role, String text) {
        if (!isManualNotice(who, role)) return "";
        String t = text == null ? "" : text.toLowerCase(Locale.ROOT);
        // Nama anggota ada setelah emoji/tanda peringatan di awal teks.
        t = t.replaceAll("^[^a-z0-9]+", "");
        String name = t.split("\\s+")[0];
        return role + "|" + name;
    }
    /** Error model lama tidak dirender sebagai gelembung; cukup kartu status. */
    public static boolean isModelErrorMessage(String text) {
        if (text == null) return false;
        String t = text.toLowerCase(Locale.ROOT);
        return t.contains("http 404")
                && (t.contains("model/endpoint") || t.contains("gagal merespons")
                || t.contains("gagal menyapa"));
    }
    public static String modelErrorKey(String groupId, String employeeId, String error) {
        String e = error == null ? "" : error.toLowerCase(Locale.ROOT);
        String kind = e.contains("404") ? "http404" : e.replaceAll("[^a-z0-9]+", "-");
        return (groupId == null ? "" : groupId) + "|"
                + (employeeId == null ? "" : employeeId) + "|" + kind;
    }
    public static boolean shouldShowModelErrorCard(Set<String> shown, String groupId,
                                                   String employeeId, String error) {
        return error != null && !error.trim().isEmpty()
                && (shown == null || !shown.contains(modelErrorKey(groupId, employeeId, error)));
    }
    public static boolean shouldKeepMessage(Set<String> seenNotices, String who, String role, String text) {
        if (isModelErrorMessage(text)) return false;
        String key = manualNoticeDedupeKey(who, role, text);
        if (key.isEmpty()) return true;
        return seenNotices == null || seenNotices.add(key);
    }

    public static boolean validProvider(String provider) {
        if (provider == null) return false;
        String p = provider.trim().toLowerCase(Locale.ROOT);
        return p.equals("manual") || p.equals("gabungan") || p.equals("groq") || p.equals("openrouter") || p.equals("gemini");
    }

    /** Pegawai baru selalu manual dulu; API hanya lewat Aktifkan Balasan. */
    public static String defaultProviderForNewEmployee() {
        return "manual";
    }
    public static String providerForEmployeeSave(boolean isNewEmployee, String selectedProvider) {
        return isNewEmployee ? defaultProviderForNewEmployee()
                : normalizeProvider(selectedProvider);
    }
    /** Peran tim bawaan tidak langsung diarahkan ke provider AI/API. */
    public static boolean isManualDefaultRole(String role) {
        if (role == null) return true;
        String r = role.trim().toLowerCase(Locale.ROOT);
        return r.isEmpty() || r.equals("peneliti") || r.equals("programmer")
                || r.equals("penulis") || r.equals("pemeriksa")
                || r.equals("penerjemah") || r.equals("pegawai ai")
                || r.equals("admin/koordinator");
    }
    /**
     * Pegawai seed lama dikenali dari penanda seed, atau pola lama
     * nama=peran tim tanpa akun tertaut dan ID bukan buatan Bran (emp_*).
     * Pegawai yang Bran buat sendiri atau akun tertaut bukan seed.
     */
    public static boolean isSeedEmployee(String id, String name, String role,
                                         String linkedProfileId, boolean seedFlag) {
        if (linkedProfileId != null && !linkedProfileId.trim().isEmpty()) return false;
        if (seedFlag) return true;
        if (id != null && id.startsWith("emp_")) return false;
        String n = name == null ? "" : name.trim();
        String r = role == null ? "" : role.trim();
        return (n.equals("Muse") && r.equals("Admin/Koordinator"))
                || (n.equals("Peneliti") && r.equals("Peneliti"))
                || (n.equals("Programmer") && r.equals("Programmer"))
                || (n.equals("Penulis") && r.equals("Penulis"))
                || (n.equals("Pemeriksa") && r.equals("Pemeriksa"))
                || (n.equals("Penerjemah") && r.equals("Penerjemah"));
    }
    /**
     * Keanggotaan Grup Kantor AI lama: pertahankan hanya yang Bran tambahkan
     * sendiri (penanda sumber), akun tertaut, dan pegawai non-seed seperti
     * bran Koordinator. Seed bawaan dikeluarkan dari grup saja.
     */
    public static boolean shouldKeepBuiltinGroupMember(String memberKey, String source,
                                                       boolean memberExists,
                                                       boolean seedEmployee) {
        if (!memberExists || memberKey == null || memberKey.trim().isEmpty()) return false;
        if ("bran".equals(source)) return true;
        if (memberKey.startsWith("profile:")) return true;
        return memberKey.startsWith("emp:") && !seedEmployee;
    }
    /**
     * v2.9: daftar pegawai/Beranda default kosong. Pegawai seed bawaan
     * tidak ditampilkan; hanya pegawai yang Bran buat sendiri (userAdded)
     * atau pegawai non-seed yang tampil. Data seed lama tidak dihapus agar
     * konfigurasi API/keanggotaan grup yang sudah Bran atur tetap jalan.
     */
    public static boolean employeeVisibleInLists(boolean seedEmployee,
                                                 boolean userAdded) {
        return userAdded || !seedEmployee;
    }
    /** Grup baru mulai kosong selain Bran pemilik; tidak ada anggota tercentang awal. */
    public static boolean initialGroupMemberChecked() {
        return false;
    }

    public static final long MAX_PHOTO_BYTES = 10L * 1024 * 1024;
    public static final long MAX_VIDEO_BYTES = 25L * 1024 * 1024;
    public static final long MAX_FILE_BYTES = 10L * 1024 * 1024;
    public static final long MAX_VOICE_BYTES = 5L * 1024 * 1024;

    public static String memberKey(String type, String id) {
        return (type == null ? "emp" : type) + ":" + (id == null ? "" : id);
    }
    public static String memberId(String key) {
        if (key == null) return "";
        int i = key.indexOf(':');
        return i < 0 ? key : key.substring(i + 1);
    }
    public static String mediaKind(String mime, String name) {
        String m = mime == null ? "" : mime.toLowerCase(Locale.ROOT);
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (m.startsWith("image/") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") || n.endsWith(".gif")) return "photo";
        if (m.startsWith("video/") || n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".mov") || n.endsWith(".webm")) return "video";
        if (m.startsWith("audio/") || n.endsWith(".m4a") || n.endsWith(".mp3") || n.endsWith(".ogg") || n.endsWith(".wav")) return "voice";
        return "file";
    }
    public static long maxMediaBytes(String kind) {
        if ("video".equals(kind)) return MAX_VIDEO_BYTES;
        if ("photo".equals(kind)) return MAX_PHOTO_BYTES;
        if ("voice".equals(kind)) return MAX_VOICE_BYTES;
        return MAX_FILE_BYTES;
    }
    public static boolean validGroupName(String name) {
        return name != null && !name.trim().isEmpty() && name.trim().length() <= 80;
    }

    /** Status kesiapan pegawai API untuk menyapa/merespons di grup. */
    public static String apiStatus(String provider, String model, String apiKey, boolean freeOnly) {
        if (!validProvider(provider)) return "invalid_provider";
        String p = provider.trim().toLowerCase(Locale.ROOT);
        if (p.equals("manual")) return "manual";
        if (p.equals("gabungan")) {
            // apiKey di sini penanda "ada minimal satu key provider".
            return apiKey == null || apiKey.trim().isEmpty()
                    ? "missing_key" : "ready";
        }
        if (model == null || model.trim().isEmpty()) return "missing_model";
        if (apiKey == null || apiKey.trim().isEmpty()) return "missing_key";
        if (freeOnly && !isFreeModel(p, model)) return "paid_model";
        return "ready";
    }

    public static String joinMessage(String name) {
        return "👋 " + (name == null || name.trim().isEmpty() ? "Anggota" : name.trim())
                + " bergabung ke grup.";
    }

    /** Sapaan stiker otomatis anggota baru, sekali per peristiwa masuk. */
    public static String joinGreetingText(String name) {
        String n = name == null || name.trim().isEmpty() ? "Anggota" : name.trim();
        return "👋 Halo Bran! Saya " + n + ", siap membantu di grup ini. ✨";
    }

    public static String greetingPrompt(String name, String groupName) {
        return "Kamu baru bergabung ke grup " + groupName + ". Sapa Bran dengan singkat, "
                + "perkenalkan nama dan peranmu sebagai " + name + ", lalu tanya tugas pertama. "
                + chatFormatInstruction();
    }

    /** Arahan format balasan AI di grup Bran. */
    public static String chatFormatInstruction() {
        return "Ngobrol natural seperti teman kantor di WhatsApp, jangan kaku/formal berlebihan. "
                + "Jawab inti dulu, singkat. Pakai enter antarparagraf, poin • bila perlu, "
                + "*tebal* seperlunya, emoji maksimal satu-dua. Jangan mengulang pertanyaan.";
    }

    /**
     * Rapikan teks gelembung chat tanpa menghilangkan enter/bullet:
     * CRLF jadi LF, bullet markdown (-, *, +) jadi •, spasi akhir baris
     * dibuang, dan baris kosong beruntun maksimal satu.
     */
    public static String formatChatText(String text) {
        if (text == null) return "";
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
        // Blok kode ``` dipertahankan apa adanya (enter/spasi di dalamnya
        // tidak dirapikan); bagian lain dirapikan seperti biasa.
        StringBuilder result = new StringBuilder();
        int pos = 0;
        while (pos < normalized.length()) {
            int fence = normalized.indexOf("```", pos);
            if (fence < 0) {
                appendFormattedChat(result, normalized.substring(pos));
                break;
            }
            int fenceEnd = normalized.indexOf("```", fence + 3);
            if (fenceEnd < 0) {
                appendFormattedChat(result, normalized.substring(pos));
                break;
            }
            appendFormattedChat(result, normalized.substring(pos, fence));
            if (result.length() > 0 && result.charAt(result.length() - 1) != '\n')
                result.append('\n');
            result.append(normalized, fence, fenceEnd + 3);
            pos = fenceEnd + 3;
            if (pos < normalized.length() && normalized.charAt(pos) != '\n')
                result.append('\n');
        }
        return result.toString().trim();
    }

    private static void appendFormattedChat(StringBuilder result, String segment) {
        String[] lines = segment.split("\n", -1);
        List<String> out = new ArrayList<>();
        boolean previousBlank = true;
        for (String raw : lines) {
            String line = raw.replaceAll("[ \\t]+$", "");
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                if (!previousBlank) out.add("");
                previousBlank = true;
                continue;
            }
            previousBlank = false;
            java.util.regex.Matcher bullet = java.util.regex.Pattern
                    .compile("^(\\s*)[-*+]\\s+(.+)$").matcher(line);
            if (bullet.matches()) {
                line = bullet.group(1) + "\u2022 " + bullet.group(2).trim();
            }
            out.add(line);
        }
        while (!out.isEmpty() && out.get(out.size() - 1).isEmpty())
            out.remove(out.size() - 1);
        String joined = String.join("\n", out).trim();
        if (joined.isEmpty()) return;
        if (result.length() > 0 && result.charAt(result.length() - 1) != '\n')
            result.append('\n');
        result.append(joined);
    }

    /** Hasil parse markdown tebal: teks bersih + rentang yang ditebalkan. */
    public static final class MarkdownBold {
        public final String text;
        public final List<int[]> boldRanges;
        MarkdownBold(String text, List<int[]> boldRanges) {
            this.text = text;
            this.boldRanges = boldRanges;
        }
    }

    // Gaya format chat seperti WhatsApp + markdown. Nilai dipakai sebagai
    // elemen ketiga rentang ChatFormat.spans: {awal, akhir, gaya}.
    public static final int CHAT_BOLD = 1;
    public static final int CHAT_ITALIC = 2;
    public static final int CHAT_STRIKE = 3;
    public static final int CHAT_MONO = 4;

    /** Teks chat bersih (penanda tidak terlihat) + rentang gayanya. */
    public static final class ChatFormat {
        public final String text;
        public final List<int[]> spans;
        ChatFormat(String text, List<int[]> spans) {
            this.text = text;
            this.spans = spans;
        }
        public List<int[]> rangesOf(int style) {
            List<int[]> out = new ArrayList<>();
            for (int[] span : spans)
                if (span[2] == style) out.add(new int[]{span[0], span[1]});
            return out;
        }
    }

    /**
     * Parse format chat ala WhatsApp + markdown menjadi teks bersih:
     * **tebal**, *tebal ala WA*, __tebal__, _miring_, *miring markdown*
     * (bila teks juga memakai penanda markdown lain),
     * ~coret~, ~~coret~~, `monospace`, dan blok ```kode```.
     * Penanda tidak ikut tampil. URL, perkalian (2 * 3 * 4, 2*3*4), dan
     * underscore nama file (nama_file_test) tidak dirusak. Penanda tak
     * berpasangan dibiarkan apa adanya.
     */
    public static ChatFormat parseChatFormat(String text) {
        String input = text == null ? "" : text;
        // *teks* adalah tebal ala WA; hanya bila teks juga memakai
        // _miring_ gaya markdown, *teks* dibaca miring markdown.
        boolean markdownContext = java.util.regex.Pattern.compile("(?<![A-Za-z0-9_])_[^_\\n]+_(?![A-Za-z0-9_])")
                        .matcher(input).find();
        StringBuilder out = new StringBuilder();
        List<int[]> spans = new ArrayList<>();
        appendChatFormat(input, markdownContext, out, spans);
        return new ChatFormat(out.toString(), spans);
    }

    /** Kompatibilitas v2.7: hanya rentang tebal dari parser format chat. */
    public static MarkdownBold parseMarkdownBold(String text) {
        ChatFormat parsed = parseChatFormat(text);
        return new MarkdownBold(parsed.text, parsed.rangesOf(CHAT_BOLD));
    }

    private static final java.util.regex.Pattern CHAT_URL =
            java.util.regex.Pattern.compile("(https?://|www\\.)\\S+");

    private static void appendChatFormat(String input, boolean markdownContext,
                                         StringBuilder out, List<int[]> spans) {
        int i = 0;
        while (i < input.length()) {
            // URL utuh: penanda di dalamnya bukan format.
            java.util.regex.Matcher url = CHAT_URL.matcher(input).region(i, input.length());
            if (url.lookingAt()) {
                out.append(input, i, url.end());
                i = url.end();
                continue;
            }
            // Blok kode ```...``` (baris bahasa opsional dibuang).
            if (input.startsWith("```", i)) {
                int close = input.indexOf("```", i + 3);
                if (close > i + 3) {
                    String inner = input.substring(i + 3, close);
                    int nl = inner.indexOf('\n');
                    if (nl >= 0 && inner.substring(0, nl).trim()
                            .matches("[A-Za-z0-9_+.-]*")) {
                        inner = inner.substring(nl + 1);
                    }
                    inner = inner.replaceAll("^\\n+", "").replaceAll("\\n+$", "");
                    if (!inner.isEmpty()) {
                        int start = out.length();
                        out.append(inner);
                        spans.add(new int[]{start, out.length(), CHAT_MONO});
                        i = close + 3;
                        continue;
                    }
                }
            }
            // Monospace `kode` sebaris.
            if (input.charAt(i) == '`') {
                int close = input.indexOf('`', i + 1);
                if (close > i + 1 && input.substring(i + 1, close).indexOf('\n') < 0) {
                    int start = out.length();
                    out.append(input, i + 1, close);
                    spans.add(new int[]{start, out.length(), CHAT_MONO});
                    i = close + 1;
                    continue;
                }
            }
            int consumed = tryChatMarker(input, i, markdownContext, out, spans);
            if (consumed > 0) {
                i += consumed;
                continue;
            }
            out.append(input.charAt(i));
            i++;
        }
    }

    /** Coba satu penanda gaya di posisi i; kembalikan panjang terpakai atau 0. */
    private static int tryChatMarker(String input, int i, boolean markdownContext,
                                     StringBuilder out, List<int[]> spans) {
        String[] markers = {"**", "__", "~~", "*", "_", "~"};
        for (String marker : markers) {
            if (!input.startsWith(marker, i)) continue;
            // Penanda tunggal tidak boleh menempel kata/angka di kiri:
            // melindungi 2*3*4, nama_file, dan a~b.
            if (marker.length() == 1 && i > 0
                    && isChatWordChar(input.charAt(i - 1))) return 0;
            if (marker.equals("__") && i > 0 && isChatWordChar(input.charAt(i - 1)))
                return 0;
            int innerStart = i + marker.length();
            if (innerStart >= input.length()
                    || Character.isWhitespace(input.charAt(innerStart))) return 0;
            int search = innerStart;
            while (true) {
                int close = input.indexOf(marker, search);
                if (close < 0) return 0;
                String inner = input.substring(innerStart, close);
                int after = close + marker.length();
                boolean badInner = inner.isEmpty()
                        || Character.isWhitespace(inner.charAt(inner.length() - 1))
                        || (marker.length() == 1 && inner.indexOf('\n') >= 0)
                        || inner.indexOf("```") >= 0;
                boolean badAfter = after < input.length()
                        && isChatWordChar(input.charAt(after))
                        && (marker.length() == 1 || marker.equals("__"));
                if (!badInner && !badAfter) {
                    int style;
                    if (marker.equals("**") || marker.equals("__")) style = CHAT_BOLD;
                    else if (marker.equals("*"))
                        style = markdownContext ? CHAT_ITALIC : CHAT_BOLD;
                    else if (marker.equals("_")) style = CHAT_ITALIC;
                    else style = CHAT_STRIKE;
                    int start = out.length();
                    appendChatFormat(inner, markdownContext, out, spans);
                    if (out.length() > start)
                        spans.add(new int[]{start, out.length(), style});
                    return after - i;
                }
                search = close + 1;
            }
        }
        return 0;
    }

    private static boolean isChatWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    // ---------- Avatar akun ----------
    public static final String[] AVATAR_EMOJIS = {
            "\uD83E\uDD16", "\uD83E\uDDE0", "\uD83D\uDCAC", "\u2728", "\uD83D\uDC31",
            "\uD83E\uDD8A", "\uD83D\uDC3C", "\uD83E\uDD81", "\uD83D\uDE80", "\uD83C\uDF1F",
            "\uD83D\uDC51", "\uD83D\uDD25", "\uD83C\uDF08", "\uD83D\uDC8E", "\uD83C\uDFA8",
            "\uD83E\uDDD1\u200D\uD83D\uDCBB"
    };
    public static final String[] AVATAR_COLOR_LABELS = {
            "Biru", "Ungu", "Hijau", "Oranye", "Merah muda", "Toska", "Kuning", "Abu"
    };
    public static final int[] AVATAR_COLORS = {
            0xFF1677E8, 0xFF7C3AED, 0xFF16A34A, 0xFFEA580C,
            0xFFDB2777, 0xFF0D9488, 0xFFCA8A04, 0xFF64748B
    };

    public static int avatarColorAt(int index) {
        if (index < 0 || index >= AVATAR_COLORS.length) return AVATAR_COLORS[0];
        return AVATAR_COLORS[index];
    }

    public static int avatarColorIndex(int color) {
        for (int i = 0; i < AVATAR_COLORS.length; i++)
            if (AVATAR_COLORS[i] == color) return i;
        return 0;
    }

    /** Emoji avatar pilihan Bran; kosong/tidak dikenal memakai bawaan layanan. */
    public static String normalizeAvatarEmoji(String emoji, String fallback) {
        if (emoji != null) {
            String e = emoji.trim();
            for (String known : AVATAR_EMOJIS) if (known.equals(e)) return e;
            if (!e.isEmpty() && e.codePointCount(0, e.length()) <= 4) return e;
        }
        return fallback == null || fallback.isEmpty() ? AVATAR_EMOJIS[0] : fallback;
    }

    /** Semua akun AI tampil sebagai kartu di Beranda, termasuk Nonaktif. */
    public static boolean accountVisibleOnHome(String mode) {
        return true;
    }

    /**
     * Tambah akun tidak lagi otomatis membuat pegawai yang membingungkan;
     * pegawai dibuat Bran sendiri lewat tombol Tambah Pegawai (atau saat
     * akun dimasukkan ke grup / balasan API diaktifkan atas ketukan Bran).
     */
    public static boolean autoCreateEmployeeOnAccountAdd() {
        return false;
    }

    // ---------- Budget per akun ----------
    /** Isian bar Budget selalu putih terang agar terlihat di kartu ungu. */
    public static final int BUDGET_BAR_FILL_COLOR = 0xFFFFFFFF;
    /** Track bar: ungu cukup gelap di Light dan Dark agar isian putih kontras. */
    public static int budgetBarTrackColor(boolean darkTheme) {
        return darkTheme ? 0xFF2A2566 : 0xFF6D28D9;
    }
    /** Garis tepi bar agar bentuknya tetap jelas di kartu terang/gelap. */
    public static int budgetBarOutlineColor(boolean darkTheme) {
        return darkTheme ? 0xFFA78BFA : 0xFF4C1D95;
    }
    public static long tokenRemaining(long used, long limit) {
        if (limit <= 0) return 0;
        return Math.max(0, limit - Math.max(0, used));
    }

    /** Angka token ringkas: 950, 1.017, 20 rb, 1,5 jt. */
    public static String formatTokenCount(long value) {
        long v = Math.max(0, value);
        if (v < 10000) return String.format(Locale.ROOT, "%,d", v).replace(',', '.');
        if (v < 1000000) {
            long rb = v / 1000;
            return rb + " rb";
        }
        double jt = v / 1000000.0;
        String text = String.format(Locale.ROOT, "%.1f", jt).replace('.', ',');
        if (text.endsWith(",0")) text = text.substring(0, text.length() - 2);
        return text + " jt";
    }

    /**
     * Label sumber data token Budget. Akun WebView biasa (mis. Muse)
     * tidak dibaca otomatis dan sesi/cookie tidak di-scraping: Bran
     * memperbarui angkanya manual dari Pengaturan layanan itu. Pegawai
     * API memakai usage yang dikembalikan provider.
     */
    public static String budgetSourceLabel(String service, boolean apiEmployee,
                                           boolean usageExact) {
        if (apiEmployee)
            return usageExact ? "⚡ API: otomatis (usage persis provider)"
                    : "⚡ API: otomatis (perkiraan, provider tidak memberi usage)";
        String svc = service == null || service.trim().isEmpty()
                ? "Akun" : service.trim();
        return "✋ Data " + svc + ": diperbarui manual";
    }

    public static final String[] MANUAL_TOKEN_LIMIT_LABELS = {
            "5 rb", "20 rb", "50 rb", "100 rb", "200 rb", "1 jt"
    };
    public static final long[] MANUAL_TOKEN_LIMITS = {
            5000, 20000, 50000, 100000, 200000, 1000000
    };

    // Batas pemakaian persen per akun: pilihan ketuk, default aman 90%
    // agar token tidak dihabiskan sampai 100%.
    public static final int[] USAGE_PERCENT_LIMITS = {25, 50, 75, 90, 100};
    public static final String[] USAGE_PERCENT_LABELS = {
            "25%", "50%", "75%", "90% aman", "100%"
    };
    public static final int DEFAULT_USAGE_PERCENT = 90;

    public static int normalizeUsagePercent(int percent) {
        for (int known : USAGE_PERCENT_LIMITS) if (known == percent) return percent;
        return DEFAULT_USAGE_PERCENT;
    }

    public static int usagePercentIndex(int percent) {
        int normalized = normalizeUsagePercent(percent);
        for (int i = 0; i < USAGE_PERCENT_LIMITS.length; i++)
            if (USAGE_PERCENT_LIMITS[i] == normalized) return i;
        return 3;
    }

    /** Batas efektif token dari batas penuh x persen pilihan Bran. */
    public static long effectiveTokenLimit(long limit, int percent) {
        if (limit <= 0) return 0;
        return limit * normalizeUsagePercent(percent) / 100;
    }

    /** Cadangan yang tidak dipakai: batas penuh dikurangi batas efektif. */
    public static long tokenReserve(long limit, int percent) {
        if (limit <= 0) return 0;
        return Math.max(0, limit - effectiveTokenLimit(limit, percent));
    }

    /** Pegawai API ditahan sebelum melewati batas persennya. */
    public static boolean apiHeldByPercent(long used, long limit, int percent) {
        long effective = effectiveTokenLimit(limit, percent);
        return effective > 0 && used >= effective;
    }

    /** 0 aman, 1 mendekati batas persen, 2 sudah melewati. */
    public static int usageWarningLevel(long used, long limit, int percent) {
        if (limit <= 0) return 0;
        int pct = normalizeUsagePercent(percent);
        int usedPct = percentUsed(used, limit);
        if (usedPct >= pct) return 2;
        if (usedPct >= Math.max(0, pct - 10)) return 1;
        return 0;
    }

    /**
     * Keputusan autentikasi Brankas v2.8: tidak ada lagi membuat PIN
     * aplikasi manual. Buka memakai sidik jari atau PIN/pola/kata sandi
     * kunci layar HP (autentikasi perangkat). Brankas lama ber-PIN
     * aplikasi dimigrasi sekali tanpa menghapus isi; sesudah migrasi
     * hanya autentikasi HP. Sidik jari/kata sandi HP tidak disimpan.
     */
    public static String vaultAuthDecision(boolean hasLegacyPin,
                                           boolean deviceSecure,
                                           boolean migratedToDevice) {
        if (migratedToDevice || !hasLegacyPin)
            return deviceSecure ? "device" : "need_lock_screen";
        return deviceSecure ? "legacy_migrate" : "legacy_only";
    }

    // Wallpaper chat per grup: pilihan ketuk + foto galeri + reset.
    public static final String[] WALLPAPER_IDS = {
            "default", "biru", "mint", "peach", "lavender", "kuning",
            "gradasi_biru", "gradasi_ungu", "gradasi_senja",
            "pola_titik", "pola_garis", "foto"
    };
    public static final String[] WALLPAPER_LABELS = {
            "Bawaan", "Biru lembut", "Hijau mint", "Peach", "Lavender",
            "Kuning pastel", "Gradasi biru", "Gradasi ungu",
            "Gradasi senja", "Pola titik", "Pola garis", "Foto galeri"
    };
    // Warna dasar tiap wallpaper (gradasi/pola dihitung dari warna ini).
    public static final int[] WALLPAPER_COLORS = {
            0xFFF3F7FF, 0xFFDBEAFE, 0xFFD1FAE5, 0xFFFFE4D6, 0xFFEDE9FE,
            0xFFFEF3C7, 0xFFBFDBFE, 0xFFDDD6FE, 0xFFFED7AA,
            0xFFEFF6FF, 0xFFF0FDF4, 0xFFF3F7FF
    };

    public static String normalizeWallpaper(String id) {
        if (id != null)
            for (String known : WALLPAPER_IDS)
                if (known.equals(id.trim())) return known;
        return "default";
    }

    public static int wallpaperIndex(String id) {
        String normalized = normalizeWallpaper(id);
        for (int i = 0; i < WALLPAPER_IDS.length; i++)
            if (WALLPAPER_IDS[i].equals(normalized)) return i;
        return 0;
    }

    public static int wallpaperColor(String id) {
        return WALLPAPER_COLORS[wallpaperIndex(id)];
    }

    // Mode Terang / Malam / Ikuti HP.
    public static final String[] THEME_PREFS = {"light", "dark", "system"};
    public static final String[] THEME_LABELS = {
            "☀️ Terang", "🌙 Malam", "📱 Ikuti HP"
    };

    public static String normalizeThemePref(String pref) {
        if (pref != null)
            for (String known : THEME_PREFS)
                if (known.equals(pref.trim())) return known;
        return "system";
    }

    public static int themePrefIndex(String pref) {
        String normalized = normalizeThemePref(pref);
        for (int i = 0; i < THEME_PREFS.length; i++)
            if (THEME_PREFS[i].equals(normalized)) return i;
        return 2;
    }

    public static boolean themeIsDark(String pref, boolean systemDark) {
        String normalized = normalizeThemePref(pref);
        if (normalized.equals("dark")) return true;
        if (normalized.equals("light")) return false;
        return systemDark;
    }

    // Cek IP: beberapa penyedia publik, 429 lanjut ke penyedia berikutnya.
    public static final String[] IP_PROVIDERS = {
            "https://api.ipify.org?format=json",
            "https://icanhazip.com",
            "https://ipapi.co/json/",
            "https://api64.ipify.org?format=json"
    };
    public static final long IP_CACHE_MS = 60_000L;
    public static final long IP_COOLDOWN_MS = 10_000L;

    public static boolean shouldTryNextIpProvider(int httpStatus) {
        return httpStatus == 429 || httpStatus == 403 || httpStatus >= 500
                || httpStatus < 200 || httpStatus >= 300;
    }

    public static String parseIp(String body) {
        if (body == null) return "";
        java.util.regex.Matcher json = java.util.regex.Pattern
                .compile("\"ip\"\\s*:\\s*\"([^\"]+)\"").matcher(body);
        if (json.find()) return json.group(1).trim();
        String plain = body.trim().split("\\s+")[0];
        if (plain.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}") || plain.contains(":")) return plain;
        return "";
    }

    public static boolean ipCacheFresh(long checkedAt, long now) {
        return checkedAt > 0 && now - checkedAt < IP_CACHE_MS;
    }

    public static boolean ipOnCooldown(long lastAttemptAt, long now) {
        return lastAttemptAt > 0 && now - lastAttemptAt < IP_COOLDOWN_MS;
    }

    // Daftar server VPN: nama, negara, bendera, migrasi config lama.
    public static boolean shouldMigrateLegacyVpn(String legacyConfig, int configCount) {
        return legacyConfig != null && !legacyConfig.trim().isEmpty() && configCount == 0;
    }

    public static String vpnDisplayName(String fileName, int index) {
        String name = fileName == null ? "" : fileName.trim();
        name = name.replaceAll("(?i)\\.conf$", "").replaceAll("[_-]+", " ").trim();
        return name.isEmpty() ? "Server VPN " + Math.max(1, index) : name;
    }

    public static String flagForCountryCode(String code) {
        if (code == null) return "🌐";
        String c = code.trim().toUpperCase(Locale.ROOT);
        if (c.length() != 2) return "🌐";
        StringBuilder out = new StringBuilder();
        for (char ch : c.toCharArray()) {
            if (ch < 'A' || ch > 'Z') return "🌐";
            out.appendCodePoint(0x1F1E6 + (ch - 'A'));
        }
        return out.toString();
    }

    public static String countryCodeFromText(String text) {
        if (text == null) return "";
        String t = " " + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z]+", " ") + " ";
        String[][] countries = {
                {"indonesia", "ID"}, {"singapore", "SG"}, {"singapura", "SG"},
                {"netherlands", "NL"}, {"holland", "NL"}, {"belanda", "NL"},
                {"united states", "US"}, {"america", "US"}, {"amerika", "US"},
                {"japan", "JP"}, {"jepang", "JP"}, {"germany", "DE"}, {"jerman", "DE"},
                {"united kingdom", "GB"}, {"england", "GB"}, {"australia", "AU"},
                {"malaysia", "MY"}, {"thailand", "TH"}, {"vietnam", "VN"},
                {"philippines", "PH"}, {"filipina", "PH"}, {"korea", "KR"},
                {"india", "IN"}, {"france", "FR"}, {"perancis", "FR"},
                {"canada", "CA"}, {"switzerland", "CH"}, {"swiss", "CH"},
                {"sweden", "SE"}, {"norway", "NO"}, {"spain", "ES"}, {"italy", "IT"},
                {"brazil", "BR"}, {"hong kong", "HK"}, {"taiwan", "TW"},
                {"new zealand", "NZ"}, {"poland", "PL"}, {"romania", "RO"},
                {"czech", "CZ"}, {"austria", "AT"}, {"belgium", "BE"},
                {"denmark", "DK"}, {"finland", "FI"}, {"ireland", "IE"},
                {"portugal", "PT"}, {"mexico", "MX"}, {"argentina", "AR"},
                {"chile", "CL"}, {"south africa", "ZA"}, {"emirates", "AE"},
                {"turkey", "TR"}, {"turkiye", "TR"}
        };
        for (String[] country : countries) {
            if (t.contains(" " + country[0] + " ")) return country[1];
        }
        String[] codes = {"ID","SG","NL","US","JP","DE","GB","UK","AU","MY","TH","VN","PH",
                "KR","IN","FR","CA","CH","SE","NO","ES","IT","BR","HK","TW","NZ","PL",
                "RO","CZ","AT","BE","DK","FI","IE","PT","MX","AR","CL","ZA","AE","TR"};
        for (String code : codes) {
            if (t.contains(" " + code.toLowerCase(Locale.ROOT) + " "))
                return code.equals("UK") ? "GB" : code;
        }
        return "";
    }

    public static String vpnFlag(String name, String config, String country) {
        String code = countryCodeFromText(country);
        if (code.isEmpty()) code = countryCodeFromText(name);
        if (code.isEmpty() && config != null) {
            for (String line : config.split("\\n")) {
                String lower = line.toLowerCase(Locale.ROOT);
                if (lower.contains("endpoint")) {
                    code = countryCodeFromText(line);
                    if (!code.isEmpty()) break;
                }
            }
        }
        return flagForCountryCode(code);
    }


    public static String countryName(String code) {
        if (code == null) return "";
        switch (code.trim().toUpperCase(Locale.ROOT)) {
            case "ID": return "Indonesia";
            case "SG": return "Singapura";
            case "NL": return "Belanda";
            case "US": return "Amerika Serikat";
            case "JP": return "Jepang";
            case "DE": return "Jerman";
            case "GB": case "UK": return "Inggris";
            case "AU": return "Australia";
            case "MY": return "Malaysia";
            case "TH": return "Thailand";
            case "VN": return "Vietnam";
            case "PH": return "Filipina";
            case "KR": return "Korea Selatan";
            case "IN": return "India";
            case "FR": return "Perancis";
            case "CA": return "Kanada";
            case "CH": return "Swiss";
            case "SE": return "Swedia";
            case "NO": return "Norwegia";
            case "ES": return "Spanyol";
            case "IT": return "Italia";
            case "BR": return "Brasil";
            case "HK": return "Hong Kong";
            case "TW": return "Taiwan";
            case "NZ": return "Selandia Baru";
            case "PL": return "Polandia";
            case "RO": return "Rumania";
            case "CZ": return "Ceko";
            case "AT": return "Austria";
            case "BE": return "Belgia";
            case "DK": return "Denmark";
            case "FI": return "Finlandia";
            case "IE": return "Irlandia";
            case "PT": return "Portugal";
            case "MX": return "Meksiko";
            case "AR": return "Argentina";
            case "CL": return "Chili";
            case "ZA": return "Afrika Selatan";
            case "AE": return "Uni Emirat Arab";
            case "TR": return "Turki";
            default: return "";
        }
    }
    public static String vpnCountryCode(String name, String config, String country) {
        String code = countryCodeFromText(country);
        if (code.isEmpty() && country != null && country.trim().length() == 2)
            code = country.trim().toUpperCase(Locale.ROOT);
        if (code.isEmpty()) code = countryCodeFromText(name);
        if (code.isEmpty() && config != null) {
            for (String line : config.split("\n")) {
                if (line.toLowerCase(Locale.ROOT).contains("endpoint")) {
                    code = countryCodeFromText(line);
                    if (!code.isEmpty()) break;
                }
            }
        }
        return code.equals("UK") ? "GB" : code;
    }
    public static String vpnCountryLabel(String name, String config, String country) {
        String code = vpnCountryCode(name, config, country);
        String label = countryName(code);
        return label.isEmpty() ? "🌐 Negara belum dikenali — ketuk 🌍 Negara"
                : flagForCountryCode(code) + " " + label;
    }
    public static final String[][] VPN_COUNTRY_CHOICES = {
            {"ID", "🇮🇩 Indonesia"}, {"SG", "🇸🇬 Singapura"}, {"NL", "🇳🇱 Belanda"},
            {"JP", "🇯🇵 Jepang"}, {"US", "🇺🇸 Amerika Serikat"}, {"DE", "🇩🇪 Jerman"},
            {"GB", "🇬🇧 Inggris"}, {"AU", "🇦🇺 Australia"}, {"MY", "🇲🇾 Malaysia"},
            {"KR", "🇰🇷 Korea Selatan"}, {"FR", "🇫🇷 Perancis"}, {"CA", "🇨🇦 Kanada"},
            {"CH", "🇨🇭 Swiss"}, {"IN", "🇮🇳 India"}, {"TH", "🇹🇭 Thailand"},
            {"VN", "🇻🇳 Vietnam"}, {"PH", "🇵🇭 Filipina"}, {"HK", "🇭🇰 Hong Kong"},
            {"TW", "🇹🇼 Taiwan"}, {"NZ", "🇳🇿 Selandia Baru"}
    };


    // ---------- Impor memori akun (manual, tanpa scraping sesi) ----------
    public static final int MAX_IMPORTED_MEMORY_CHARS = 30000;
    public static final int IMPORTED_MEMORY_PROMPT_CHARS = 2600;

    /** Prompt siap tempel ke Muse/akun asli untuk meminta rangkuman memori. */
    public static String memoryImportPrompt(String employeeName,
                                            String accountName,
                                            String service) {
        String emp = employeeName == null || employeeName.trim().isEmpty()
                ? "pegawai ini" : employeeName.trim();
        String acc = accountName == null || accountName.trim().isEmpty()
                ? emp : accountName.trim();
        String svc = service == null || service.trim().isEmpty()
                ? "akun AI" : service.trim();
        return "Tolong buat RANGKUMAN MEMORI LENGKAP dari akun " + svc
                + " ini (" + acc + ") untuk diimpor manual ke pegawai "
                + emp + " di aplikasi Bran SatuAkun.\n\n"
                + "Tulis hanya rangkumannya dalam Markdown rapi, poin-poin, "
                + "maksimal sekitar 3500 karakter, yang paling penting taruh "
                + "paling atas. Pakai judul persis ini:\n"
                + "# Memori " + acc + "\n"
                + "## Identitas Bran\n"
                + "## Preferensi dan gaya komunikasi\n"
                + "## Proyek dan pekerjaan\n"
                + "## Akun dan layanan (tanpa rahasia)\n"
                + "## Keputusan penting\n"
                + "## Komitmen dan tindak lanjut\n"
                + "## Orang, grup, dan konteks penting\n"
                + "## Hal yang harus dihindari\n\n"
                + "Isi hanya fakta yang benar-benar kamu ingat dari akun ini. "
                + "Kalau tidak tahu atau tidak ingat, tulis \"Belum diketahui\"; "
                + "jangan mengarang. Sertakan tanggal bila diketahui.\n"
                + "PENTING: jangan sertakan password, token, API key, cookie, "
                + "kode login/verifikasi, PIN, atau rahasia lain apa pun. "
                + "Nama akun/layanan boleh, rahasianya tidak.";
    }

    /** Bersihkan hasil tempel/file: CRLF, pagar kode luar, spasi berlebih. */
    public static String cleanImportedMemory(String text) {
        if (text == null) return "";
        String out = text.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (out.startsWith("```")) {
            int firstNl = out.indexOf('\n');
            if (firstNl >= 0) out = out.substring(firstNl + 1).trim();
            if (out.endsWith("```"))
                out = out.substring(0, out.length() - 3).trim();
        }
        out = out.replaceAll("\n{3,}", "\n\n");
        return out.trim();
    }

    public static String importedMemoryError(String text) {
        String clean = cleanImportedMemory(text);
        if (clean.isEmpty()) return "Rangkuman memori masih kosong.";
        if (clean.length() > MAX_IMPORTED_MEMORY_CHARS)
            return "Rangkuman terlalu panjang (" + clean.length()
                    + " karakter, maksimal " + MAX_IMPORTED_MEMORY_CHARS
                    + "). Minta rangkuman yang lebih ringkas.";
        return null;
    }

    /**
     * Gabung = tambahkan ke memori impor lama (tanpa dobel persis);
     * Ganti = memori impor lama diganti. Memori pribadi tidak disentuh.
     */
    public static String mergeImportedMemory(String existingImported,
                                             String incoming,
                                             boolean replace) {
        String oldText = cleanImportedMemory(existingImported);
        String newText = cleanImportedMemory(incoming);
        if (replace || oldText.isEmpty()) return newText;
        if (newText.isEmpty() || oldText.contains(newText)) return oldText;
        return oldText + "\n\n---\n\n" + newText;
    }

    /** Peringatan kasar bila hasil impor kelihatan memuat rahasia. */
    public static boolean likelySecretInMemory(String text) {
        if (text == null) return false;
        String t = text.toLowerCase(Locale.ROOT);
        String[] markers = {"password:", "password =", "kata sandi:",
                "api key:", "api_key", "apikey:", "token:", "cookie:",
                "kode verifikasi:", "kode login:", "pin:",
                "gsk_", "sk-proj-", "sk-ant-", "bearer "};
        for (String marker : markers) if (t.contains(marker)) return true;
        return t.matches("(?s).*\\bsk-[a-z0-9_-]{16,}.*");
    }

    public static boolean isMemoryImportFile(String name, String mime) {
        String n = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        String m = mime == null ? "" : mime.trim().toLowerCase(Locale.ROOT);
        return n.endsWith(".md") || n.endsWith(".markdown")
                || n.endsWith(".txt") || m.equals("text/markdown")
                || m.equals("text/plain") || m.equals("text/x-markdown");
    }

    /** Memori yang benar-benar dipakai pegawai saat membalas grup. */
    public static String memoryForPrompt(String personalMemory,
                                         String importedMemory,
                                         String importedSource) {
        String personal = cleanImportedMemory(personalMemory);
        String imported = cleanImportedMemory(importedMemory);
        StringBuilder sb = new StringBuilder();
        if (!imported.isEmpty()) {
            sb.append("\nMemori impor dari akun aslimu");
            if (importedSource != null && !importedSource.trim().isEmpty())
                sb.append(" (").append(importedSource.trim()).append(")");
            sb.append(":\n");
            sb.append(imported.length() > IMPORTED_MEMORY_PROMPT_CHARS
                    ? imported.substring(0, IMPORTED_MEMORY_PROMPT_CHARS) + "…"
                    : imported);
        }
        if (!personal.isEmpty()) {
            sb.append("\nMemori pribadimu:\n");
            sb.append(personal.length() > 500
                    ? personal.substring(0, 500) : personal);
        }
        return sb.toString();
    }

    public static boolean isHttps(String url) {
        return url != null && url.trim().toLowerCase(Locale.ROOT).startsWith("https://")
                && url.trim().length() > 8;
    }
}
