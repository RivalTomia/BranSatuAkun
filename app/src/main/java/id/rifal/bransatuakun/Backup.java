package id.rifal.bransatuakun;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Backup terenkripsi Bran SatuAkun.
 * Format file: magic "BRANBAK1" + salt(16) + iv(12) + AES-256-GCM ciphertext.
 * Kunci diturunkan dari kata sandi pilihan Bran (PBKDF2-HmacSHA256, 210.000
 * iterasi). Kata sandi backup tidak pernah disimpan. File tidak pernah
 * plaintext; kata sandi salah / file rusak ditolak oleh tag autentikasi GCM
 * sebelum data apa pun ditimpa.
 *
 * Isi backup: seluruh database aplikasi (profil akun + metadata sesi,
 * brankas, pegawai/peran/memori, grup chat + lampiran yang dikelola
 * aplikasi, budget, API key, config VPN, PIN hash).
 *
 * Cookie sesi WebView, localStorage, dan IndexedDB TIDAK ikut backup:
 * Android tidak menyediakan cara resmi mengekspor seluruh cookie (termasuk
 * atribut HttpOnly/domain/path/kedaluwarsa) dan storage situs dari profil
 * WebView untuk dipulihkan utuh di perangkat lain. Metadata sesi (id profil
 * WebView, URL terakhir) ikut, jadi memulihkan di HP yang sama menyambung
 * lagi ke profil WebView yang masih ada; di HP baru login manual sekali.
 */
public final class Backup {
    private static final byte[] MAGIC = "BRANBAK1".getBytes(StandardCharsets.UTF_8);
    private static final int ITERATIONS = 210000;

    private Backup() {}

    private static SecretKeySpec key(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        byte[] raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();
        return new SecretKeySpec(raw, "AES");
    }

    public static byte[] export(JSONObject db, String password) throws Exception {
        return export(db, password, new JSONObject());
    }

    public static byte[] export(JSONObject db, String password, JSONObject media) throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("app", "id.rifal.bransatuakun");
        payload.put("backupFormat", 2);
        payload.put("exportedAt", System.currentTimeMillis());
        payload.put("cookiesIncluded", false);
        payload.put("db", new JSONObject(db.toString()));
        payload.put("media", media == null ? new JSONObject() : new JSONObject(media.toString()));

        return encryptBytes(payload.toString().getBytes(StandardCharsets.UTF_8), password);
    }

    public static byte[] encryptBytes(byte[] plain, String password) throws Exception {
        if (password == null || password.length() < 8)
            throw new Exception("Kata sandi backup minimal 8 karakter.");
        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        SecureRandom rnd = new SecureRandom();
        rnd.nextBytes(salt);
        rnd.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key(password, salt), new GCMParameterSpec(128, iv));
        byte[] cipher = c.doFinal(plain);
        byte[] out = new byte[MAGIC.length + salt.length + iv.length + cipher.length];
        System.arraycopy(MAGIC, 0, out, 0, MAGIC.length);
        System.arraycopy(salt, 0, out, MAGIC.length, salt.length);
        System.arraycopy(iv, 0, out, MAGIC.length + salt.length, iv.length);
        System.arraycopy(cipher, 0, out, MAGIC.length + salt.length + iv.length, cipher.length);
        return out;
    }

    public static byte[] decryptBytes(byte[] file, String password) throws Exception {
        int head = MAGIC.length + 16 + 12;
        if (file == null || file.length <= head)
            throw new Exception("File backup terlalu kecil / bukan backup Bran SatuAkun.");
        for (int i = 0; i < MAGIC.length; i++)
            if (file[i] != MAGIC[i])
                throw new Exception("File ini bukan backup Bran SatuAkun (magic tidak cocok).");
        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        System.arraycopy(file, MAGIC.length, salt, 0, 16);
        System.arraycopy(file, MAGIC.length + 16, iv, 0, 12);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key(password, salt), new GCMParameterSpec(128, iv));
        try {
            return c.doFinal(file, head, file.length - head);
        } catch (Exception e) {
            throw new Exception("Kata sandi backup salah atau file rusak. Data sekarang tidak diubah.");
        }
    }

    public static JSONObject importAndValidate(byte[] file, String password) throws Exception {
        return importPayloadAndValidate(file, password).optJSONObject("db");
    }

    /** Validasi + dekripsi. Mengembalikan payload db+media, atau melempar Exception. */
    public static JSONObject importPayloadAndValidate(byte[] file, String password) throws Exception {
        byte[] plain = decryptBytes(file, password);
        JSONObject payload = new JSONObject(new String(plain, StandardCharsets.UTF_8));
        if (!"id.rifal.bransatuakun".equals(payload.optString("app")))
            throw new Exception("Backup ini bukan milik Bran SatuAkun.");
        JSONObject db = payload.optJSONObject("db");
        if (db == null) throw new Exception("Backup tidak memuat database.");
        String[] requiredArrays = {"profiles", "vault", "employees", "chat"};
        for (String k : requiredArrays) {
            JSONArray a = db.optJSONArray(k);
            if (a == null) throw new Exception("Backup tidak valid: bagian " + k + " hilang.");
        }
        if (db.optJSONObject("apiKeys") == null)
            throw new Exception("Backup tidak valid: bagian apiKeys hilang.");
        for (String k : requiredArrays) {
            JSONArray a = db.optJSONArray(k);
            for (int i = 0; i < a.length(); i++)
                if (a.optJSONObject(i) == null)
                    throw new Exception("Backup tidak valid: isi " + k + " rusak.");
        }
        JSONArray emps = db.optJSONArray("employees");
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e.optString("name").isEmpty() || !Logic.validProvider(e.optString("provider", "manual")))
                throw new Exception("Backup tidak valid: data pegawai rusak.");
            e.put("mode", Logic.normalizeMode(e.optString("mode"), e.optBoolean("active", true)));
        }
        if (db.optLong("budgetLimit", 100000) <= 0) db.put("budgetLimit", 100000);
        JSONArray groups = db.optJSONArray("groups");
        if (groups != null) {
            for (int i = 0; i < groups.length(); i++) {
                JSONObject g = groups.optJSONObject(i);
                if (g == null || g.optString("id").isEmpty() || !Logic.validGroupName(g.optString("name"))
                        || g.optJSONArray("members") == null)
                    throw new Exception("Backup tidak valid: data grup rusak.");
            }
        }
        JSONArray vpnConfigs = db.optJSONArray("vpnConfigs");
        if (vpnConfigs != null) {
            for (int i = 0; i < vpnConfigs.length(); i++) {
                JSONObject v = vpnConfigs.optJSONObject(i);
                if (v == null || v.optString("id").isEmpty() || v.optString("config").isEmpty()
                        || !v.optString("config").contains("[Interface]")
                        || !v.optString("config").contains("[Peer]"))
                    throw new Exception("Backup tidak valid: daftar config VPN rusak.");
            }
        }
        JSONObject media = payload.optJSONObject("media");
        if (media == null) { media = new JSONObject(); payload.put("media", media); }
        java.util.Iterator<String> mediaKeys = media.keys();
        while (mediaKeys.hasNext()) {
            String id = mediaKeys.next();
            if (id.contains("/") || id.contains("..") || media.optString(id).isEmpty())
                throw new Exception("Backup tidak valid: media grup rusak.");
            try {
                byte[] decoded = java.util.Base64.getDecoder().decode(media.optString(id));
                if (decoded.length == 0 || decoded.length > Logic.MAX_VIDEO_BYTES)
                    throw new Exception("Backup tidak valid: ukuran media grup tidak wajar.");
            } catch (IllegalArgumentException e) {
                throw new Exception("Backup tidak valid: media grup rusak.");
            }
        }
        return payload;
    }

    public static String summary(JSONObject db) {
        return db.optJSONArray("profiles") == null ? "" :
                db.optJSONArray("profiles").length() + " profil akun, "
                + (db.optJSONArray("vault") == null ? 0 : db.optJSONArray("vault").length()) + " isi brankas, "
                + (db.optJSONArray("employees") == null ? 0 : db.optJSONArray("employees").length()) + " pegawai, "
                + (db.optJSONArray("chat") == null ? 0 : db.optJSONArray("chat").length()) + " pesan, "
                + (db.optJSONArray("groups") == null ? 0 : db.optJSONArray("groups").length()) + " grup, "
                + (db.optJSONArray("vpnConfigs") == null ? 0 : db.optJSONArray("vpnConfigs").length()) + " server VPN";
    }

    public static String b64(byte[] data) {
        return java.util.Base64.getEncoder().encodeToString(data);
    }
}
