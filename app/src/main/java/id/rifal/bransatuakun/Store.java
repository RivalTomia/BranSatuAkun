package id.rifal.bransatuakun;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Satu database lokal terenkripsi (AES-256-GCM, kunci di Android Keystore).
 * Isi: profil akun, brankas, pegawai AI, grup chat, memori, budget,
 * API key, config VPN, dan metadata sesi (slot, URL terakhir, status login
 * yang dicatat manual). Cookie sesi WebView TIDAK disimpan di sini; cookie
 * disimpan storage WebView per slot agar persisten dan terisolasi.
 */
public final class Store {
    private static final String KEY_ALIAS = "bran_satuakun_db_key";
    private static final String FILE_NAME = "bran-db.enc";
    private final Context ctx;
    public JSONObject db;

    public Store(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        this.db = load();
    }

    private JSONObject defaults() {
        try {
            JSONObject d = new JSONObject();
            d.put("profiles", new JSONArray());
            d.put("vault", new JSONArray());
            d.put("employees", new JSONArray()); // v2.9: pegawai default kosong, Bran tambah sendiri
            d.put("chat", new JSONArray());
            d.put("groups", new JSONArray());
            d.put("lastGroupId", "kantor-ai");
            d.put("sharedMemory", "");
            d.put("groupName", "Kantor AI Bran");
            d.put("budgetLimit", 100000);
            d.put("apiKeys", new JSONObject());
            d.put("vpnConfig", "");
            d.put("vpnName", "");
            d.put("vpnConfigs", new JSONArray());
            d.put("activeVpnId", "");
            d.put("pinHash", "");
            d.put("pinSalt", "");
            d.put("freeOnly", true);
            JSONArray emps = d.optJSONArray("employees");
            if (emps != null) {
                for (int i = 0; i < emps.length(); i++) {
                    JSONObject e = emps.optJSONObject(i);
                    if (e != null && e.optString("mode").isEmpty())
                        e.put("mode", e.optBoolean("active", true) ? "standby" : "off");
                }
            }
            return d;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private SecretKey key() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            return ((KeyStore.SecretKeyEntry) ks.getEntry(KEY_ALIAS, null)).getSecretKey();
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return kg.generateKey();
    }

    private JSONObject load() {
        try {
            File f = new File(ctx.getFilesDir(), FILE_NAME);
            if (!f.exists()) {
                JSONObject d = defaults();
                this.db = d;
                save();
                return d;
            }
            byte[] all;
            try (FileInputStream in = new FileInputStream(f)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                all = out.toByteArray();
            }
            int ivLen = all[0] & 0xff;
            byte[] iv = new byte[ivLen];
            System.arraycopy(all, 1, iv, 0, ivLen);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, iv));
            byte[] plain = c.doFinal(all, 1 + ivLen, all.length - 1 - ivLen);
            JSONObject d = new JSONObject(new String(plain, StandardCharsets.UTF_8));
            JSONObject def = defaults();
            java.util.Iterator<String> keys = def.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!d.has(k)) d.put(k, def.get(k));
            }
            JSONArray emps = d.optJSONArray("employees");
            boolean manualSeedRolesV26 = d.optBoolean("manualSeedRolesV26", false);
            if (emps != null) {
                for (int i = 0; i < emps.length(); i++) {
                    JSONObject e = emps.optJSONObject(i);
                    if (e == null) continue;
                    if (e.optString("mode").isEmpty())
                        e.put("mode", e.optBoolean("active", true) ? "standby" : "off");
                    boolean seed = Logic.isSeedEmployee(e.optString("id"),
                            e.optString("name"), e.optString("role"),
                            e.optString("linkedProfileId"), e.optBoolean("seed", false));
                    if (seed) {
                        e.put("seed", true);
                        if (!e.has("userAdded")) e.put("userAdded", false);
                        // Sekali saja: peran tim seed kembali manual dulu.
                        // Sesudah ini Bran bebas Aktifkan Balasan API lagi.
                        if (!manualSeedRolesV26
                                && Logic.isManualDefaultRole(e.optString("role"))
                                && !"Muse".equals(e.optString("name"))) {
                            e.put("provider", "manual");
                            e.put("model", "");
                            e.remove("lastApiError");
                            e.remove("lastApiErrorAt");
                        }
                    }
                    // Migrasi model usang (mis. Groq Llama lama HTTP 404)
                    // ke default tersedia. apiKeys tidak disentuh.
                    String prov = Logic.normalizeProvider(e.optString("provider", "manual"));
                    String migrated = Logic.migrateModel(prov, e.optString("model"));
                    if (!prov.equals(e.optString("provider"))
                            || !migrated.equals(e.optString("model"))) {
                        e.put("provider", prov);
                        e.put("model", migrated);
                        e.remove("lastApiError");
                        e.remove("lastApiErrorAt");
                    }
                }
            }
            d.put("manualSeedRolesV26", true);
            return d;
        } catch (Exception e) {
            // Database rusak/tidak terbaca: jangan crash. File lama dipindah
            // jadi cadangan .corrupt agar tidak tertimpa save berikutnya.
            try {
                File f = new File(ctx.getFilesDir(), FILE_NAME);
                if (f.exists())
                    f.renameTo(new File(ctx.getFilesDir(),
                            FILE_NAME + ".corrupt-" + System.currentTimeMillis()));
            } catch (Exception ignored) {}
            return defaults();
        }
    }

    public synchronized void save() {
        try {
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key());
            byte[] iv = c.getIV();
            byte[] cipher = c.doFinal(db.toString().getBytes(StandardCharsets.UTF_8));
            File tmp = new File(ctx.getFilesDir(), FILE_NAME + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(iv.length);
                out.write(iv);
                out.write(cipher);
            }
            File dest = new File(ctx.getFilesDir(), FILE_NAME);
            if (!tmp.renameTo(dest)) {
                try (FileOutputStream out = new FileOutputStream(dest)) {
                    out.write(iv.length);
                    out.write(iv);
                    out.write(cipher);
                }
                tmp.delete();
            }
        } catch (Exception ignored) {
        }
    }

    /** Ganti database dari backup yang sudah tervalidasi. Salinan file lama
     *  disimpan sebagai bran-db.preimport.enc sebelum ditimpa. */
    public synchronized boolean replaceDb(JSONObject newDb) {
        try {
            File cur = new File(ctx.getFilesDir(), FILE_NAME);
            if (cur.exists()) {
                File snap = new File(ctx.getFilesDir(), "bran-db.preimport.enc");
                try (FileInputStream in = new FileInputStream(cur);
                     FileOutputStream out = new FileOutputStream(snap)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
            }
            JSONObject def = defaults();
            java.util.Iterator<String> keys = def.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!newDb.has(k)) newDb.put(k, def.get(k));
            }
            this.db = newDb;
            save();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- Media grup terenkripsi ----------
    private File mediaDir() {
        File dir = new File(ctx.getFilesDir(), "media");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }
    private byte[] cryptMedia(byte[] data, boolean encrypt) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        if (encrypt) {
            c.init(Cipher.ENCRYPT_MODE, key());
            byte[] iv = c.getIV();
            byte[] cipher = c.doFinal(data);
            byte[] out = new byte[1 + iv.length + cipher.length];
            out[0] = (byte) iv.length;
            System.arraycopy(iv, 0, out, 1, iv.length);
            System.arraycopy(cipher, 0, out, 1 + iv.length, cipher.length);
            return out;
        }
        int ivLen = data[0] & 0xff;
        byte[] iv = new byte[ivLen];
        System.arraycopy(data, 1, iv, 0, ivLen);
        c.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, iv));
        return c.doFinal(data, 1 + ivLen, data.length - 1 - ivLen);
    }
    public synchronized String writeMedia(byte[] plain) throws Exception {
        String id = "media_" + System.currentTimeMillis() + "_" + Math.abs(new SecureRandom().nextInt());
        File f = new File(mediaDir(), id + ".enc");
        try (FileOutputStream out = new FileOutputStream(f)) { out.write(cryptMedia(plain, true)); }
        return id;
    }
    public synchronized byte[] readMedia(String id) throws Exception {
        if (id == null || id.contains("/") || id.contains("..")) throw new Exception("Media tidak valid.");
        File f = new File(mediaDir(), id + ".enc");
        try (FileInputStream in = new FileInputStream(f); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return cryptMedia(out.toByteArray(), false);
        }
    }
    public synchronized void deleteMedia(String id) {
        if (id == null || id.contains("/") || id.contains("..")) return;
        new File(mediaDir(), id + ".enc").delete();
    }
    /** Media untuk backup: id -> base64 isi asli, nanti seluruh file backup dienkripsi kata sandi. */
    public synchronized JSONObject exportMedia() {
        JSONObject media = new JSONObject();
        try {
            JSONArray chat = db.optJSONArray("chat");
            if (chat != null) for (int i = 0; i < chat.length(); i++) {
                JSONObject m = chat.optJSONObject(i);
                JSONObject att = m == null ? null : m.optJSONObject("attachment");
                String id = att == null ? "" : att.optString("mediaId");
                if (!id.isEmpty() && !media.has(id)) {
                    try { media.put(id, Base64.encodeToString(readMedia(id), Base64.NO_WRAP)); }
                    catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}
        return media;
    }
    /** Tulis media hasil impor. File lama tidak dihapus sebelum database diganti. */
    public synchronized boolean importMedia(JSONObject media) {
        if (media == null) return true;
        try {
            java.util.Iterator<String> keys = media.keys();
            while (keys.hasNext()) {
                String id = keys.next();
                if (id.contains("/") || id.contains("..")) return false;
                byte[] plain = Base64.decode(media.optString(id), Base64.NO_WRAP);
                File f = new File(mediaDir(), id + ".enc");
                try (FileOutputStream out = new FileOutputStream(f)) { out.write(cryptMedia(plain, true)); }
            }
            return true;
        } catch (Exception e) { return false; }
    }

    public JSONArray arr(String name) {
        JSONArray a = db.optJSONArray(name);
        if (a == null) {
            a = new JSONArray();
            try { db.put(name, a); } catch (Exception ignored) {}
        }
        return a;
    }

    public String str(String name) {
        return db.optString(name, "");
    }

    public void put(String name, Object value) {
        try { db.put(name, value); } catch (Exception ignored) {}
        save();
    }

    public boolean checkPin(String pin) {
        String hash = str("pinHash");
        if (hash.isEmpty()) return false;
        if ("pbkdf2".equals(str("pinAlgo")))
            return hash.equals(hashPinPbkdf2(pin, str("pinSalt")));
        // Hash lama SHA-256: terima sekali, lalu naikkan ke PBKDF2.
        if (hash.equals(hashPin(pin, str("pinSalt")))) {
            setPin(pin);
            return true;
        }
        return false;
    }

    /** Migrasi brankas ke autentikasi HP: hapus PIN aplikasi lama saja,
     *  isi brankas tidak disentuh. */
    public void migrateVaultToDeviceAuth() {
        try {
            db.put("pinHash", "");
            db.put("pinSalt", "");
            db.put("pinAlgo", "");
            db.put("vaultAuthMode", "device");
        } catch (Exception ignored) {}
        save();
    }

    public void setPin(String pin) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String s = Base64.encodeToString(salt, Base64.NO_WRAP);
        try {
            db.put("pinSalt", s);
            db.put("pinAlgo", "pbkdf2");
            db.put("pinHash", hashPinPbkdf2(pin, s));
        } catch (Exception ignored) {}
        save();
    }

    private String hashPinPbkdf2(String pin, String salt) {
        try {
            byte[] saltBytes = Base64.decode(salt, Base64.NO_WRAP);
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), saltBytes, 120000, 256);
            byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.encodeToString(h, Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private String hashPin(String pin, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((salt + ":" + pin).getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(h, Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }
}
