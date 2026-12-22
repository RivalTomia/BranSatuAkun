package id.rifal.bransatuakun;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.app.KeyguardManager;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.os.CancellationSignal;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.TypefaceSpan;
import android.graphics.Outline;
import android.view.ViewOutlineProvider;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.VideoView;

import com.wireguard.android.backend.GoBackend;
import com.wireguard.android.backend.Tunnel;
import com.wireguard.config.Config;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {
    // Palet v2.9: malam ungu gelap premium seperti gambar acuan Bran,
    // terang pasangan langit pagi biru-ungu lembut (bukan invert).
    static int BLUE = Color.rgb(91, 63, 232);
    static int DARK = Color.rgb(31, 27, 78);
    static int MUTED = Color.rgb(105, 101, 145);
    static int BG = Color.rgb(238, 240, 255);
    static int CARD = Color.WHITE;
    static int GREEN = Color.rgb(18, 150, 84);
    static int RED = Color.rgb(220, 38, 38);
    static int PURPLE = Color.rgb(124, 58, 237);
    static int AMBER_TEXT = Color.rgb(146, 64, 14);
    static int SURFACE_SOFT = Color.rgb(228, 231, 255);
    static int BORDER_SOFT = Color.rgb(199, 196, 255);
    static int PILL_GREEN_BG = Color.rgb(209, 250, 229);
    static int PILL_AMBER_BG = Color.rgb(254, 243, 199);
    static int PILL_RED_BG = Color.rgb(254, 226, 226);
    static int PILL_BLUE_BG = Color.rgb(224, 231, 255);
    static int PILL_PURPLE_BG = Color.rgb(237, 233, 254);
    boolean darkTheme = false;

    void applyThemePalette(boolean dark) {
        darkTheme = dark;
        if (dark) {
            BLUE = Color.rgb(96, 165, 250); // biru neon acuan
            DARK = Color.rgb(248, 247, 255);
            MUTED = Color.rgb(178, 175, 214);
            BG = Color.rgb(5, 8, 31); // ungu gelap acuan
            CARD = Color.rgb(17, 20, 54);
            GREEN = Color.rgb(74, 222, 128);
            RED = Color.rgb(248, 113, 113);
            PURPLE = Color.rgb(167, 139, 250); // violet acuan
            AMBER_TEXT = Color.rgb(251, 191, 36); // emas acuan
            SURFACE_SOFT = Color.rgb(30, 27, 82);
            BORDER_SOFT = Color.rgb(109, 72, 214);
            PILL_GREEN_BG = Color.rgb(15, 66, 48);
            PILL_AMBER_BG = Color.rgb(92, 58, 16);
            PILL_RED_BG = Color.rgb(96, 26, 42);
            PILL_BLUE_BG = Color.rgb(38, 42, 110);
            PILL_PURPLE_BG = Color.rgb(62, 32, 128);
        } else {
            BLUE = Color.rgb(91, 63, 232);
            DARK = Color.rgb(31, 27, 78);
            MUTED = Color.rgb(105, 101, 145);
            BG = Color.rgb(238, 240, 255);
            CARD = Color.WHITE;
            GREEN = Color.rgb(18, 150, 84);
            RED = Color.rgb(220, 38, 38);
            PURPLE = Color.rgb(124, 58, 237);
            AMBER_TEXT = Color.rgb(146, 64, 14);
            SURFACE_SOFT = Color.rgb(228, 231, 255);
            BORDER_SOFT = Color.rgb(199, 196, 255);
            PILL_GREEN_BG = Color.rgb(209, 250, 229);
            PILL_AMBER_BG = Color.rgb(254, 243, 199);
            PILL_RED_BG = Color.rgb(254, 226, 226);
            PILL_BLUE_BG = Color.rgb(224, 231, 255);
            PILL_PURPLE_BG = Color.rgb(237, 233, 254);
        }
    }

    boolean systemDark() {
        int mask = getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return mask == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    static final String[][] SERVICES = {
            {"Muse", Logic.MUSE_URL, Logic.MUSE_URL},
            {"Claude", Logic.CLAUDE_URL, Logic.CLAUDE_SIGNUP_URL},
            {"ChatGPT", "https://chatgpt.com/auth/login", "https://chatgpt.com"},
            {"Gemini", "https://gemini.google.com", "https://accounts.google.com/signup"},
            {"Gmail", "https://mail.google.com", "https://accounts.google.com/signup"},
            {"Facebook", "https://www.facebook.com", "https://www.facebook.com/reg/"},
            {"Instagram", "https://www.instagram.com", "https://www.instagram.com/accounts/emailsignup/"},
            {"TikTok", "https://www.tiktok.com", "https://www.tiktok.com/signup"},
            {"X", "https://x.com", "https://x.com/i/flow/signup"},
            {"LinkedIn", "https://www.linkedin.com", "https://www.linkedin.com/signup"},
            {"YouTube", "https://www.youtube.com", "https://accounts.google.com/signup"},
            {"Telegram", "https://web.telegram.org/a/", "https://telegram.org/apps"},
            {"MAX", "https://web.max.ru", "https://web.max.ru"},
            {"PR.SOCIAL", "https://pr.social", "https://pr.social"},
    };

    static final String[] SERVICE_ICONS = {
            "🤖", "🧠", "💬", "✨", "✉️", "📘", "📸",
            "🎵", "𝕏", "💼", "▶️", "✈️", "💙", "⭐"
    };

    Store store;
    LinearLayout content;
    LinearLayout bottomNav;
    LinearLayout chatComposerBar;
    ScrollView contentScroll;
    String playingVoiceId = "";
    Button headerBack;
    TextView headerTitle;
    TextView headerSubtitle;
    Button headerDots;
    Button headerVpn;
    Button headerMode;
    LinearLayout headerRoot;
    LinearLayout headerTitles;
    LinearLayout headerAvatarBox;
    final Logic.NavigationHistory navigation = new Logic.NavigationHistory();
    String tab = "Beranda";
    final List<Button> navButtons = new ArrayList<>();
    boolean vaultUnlocked = false;
    final AtomicBoolean stopRun = new AtomicBoolean(false);
    final ExecutorService exec = Executors.newSingleThreadExecutor();
    final ExecutorService ioExec = Executors.newCachedThreadPool();
    final AtomicBoolean teamRunning = new AtomicBoolean(false);
    final java.util.concurrent.atomic.AtomicReference<String> pendingTeamGroupId =
            new java.util.concurrent.atomic.AtomicReference<>("");
    GoBackend backend;
    Tunnel tunnel;
    String vpnStatus = "VPN Off";
    JSONObject pendingAttachment;
    final java.util.List<JSONObject> pendingMediaDraft = new ArrayList<>();
    String pendingMediaGroupId = "";
    String pendingComposerText = "";
    volatile String typingName = "";
    JSONObject pendingReply;
    String pendingReplyGroupId = "";
    String currentGroupId = "kantor-ai";
    String pendingMediaKind = "file";
    String employeeReturnTab = "Pegawai";
    String profileReturnTab = "Akun";
    String[] pendingAvatarPhotoHolder;
    String pendingWallpaperGroupId = "";
    LinearLayout pendingAvatarPreviewBox;
    Runnable pendingAvatarPreviewRefresh;
    MediaRecorder voiceRecorder;
    File voiceTempFile;
    long voiceStartedAt;
    MediaPlayer voicePlayer;
    final java.util.List<Animator> runningAnimators = new ArrayList<>();
    boolean vpnConnecting = false;
    TextView headerRobot;
    String pendingBackupPassword;
    final AtomicBoolean ipChecking = new AtomicBoolean(false);
    long lastIpAttemptAt = 0;
    long lastIpCheckedAt = 0;
    String lastIpText = "";
    String pendingVpnId = "";
    String pendingRelayName = "";
    String pendingRelayPrompt = "";
    // Draft Impor Memori Akun: dipertahankan saat Bran membuka akun
    // tertaut / pemilih file, lalu dialog dibuka lagi dengan isi sama.
    String pendingMemoryImportEmployeeId = "";
    String pendingMemoryImportDraft = "";
    String pendingMemoryImportSource = "";
    int pendingMemoryImportMode = 0;
    EditText pendingMemoryImportInput;
    TextView pendingMemoryImportStatus;
    String[] pendingMemoryImportSourceHolder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            store = new Store(this);
            migrateMuseProfiles();
            ensureGroups();
            ensureVpnConfigs();
            boolean dark = Logic.themeIsDark(store.str("themePref"), systemDark());
            applyThemePalette(dark);
            setTheme(dark ? R.style.AppThemeDark : R.style.AppTheme);
            getWindow().setStatusBarColor(BG);
            getWindow().setNavigationBarColor(BG);
            currentGroupId = store.str("lastGroupId");
            if (currentGroup() == null) currentGroupId = firstGroupId();
            if (savedInstanceState != null) {
                navigation.restore(
                        savedInstanceState.getString("navCurrent", "Beranda"),
                        savedInstanceState.getString("navTambahOrigin", "Akun"));
            }
            buildUi();
            renderTab(navigation.current());
            View decor = getWindow().getDecorView();
            decor.setAlpha(0.35f);
            decor.animate().alpha(1f).setDuration(320).start();
        } catch (Exception e) {
            TextView t = new TextView(this);
            t.setText("Bran SatuAkun\n\nAplikasi gagal membuka data lokal, tapi data tuan tidak dihapus.\n"
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
            t.setPadding(48, 48, 48, 48);
            setContentView(t);
        }
    }

    /** Perbaiki profil Muse lama yang salah membuka Claude, tanpa menghapus profil/sesi. */
    void migrateMuseProfiles() {
        try {
            JSONArray profiles = store.arr("profiles");
            boolean changed = false;
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject p = profiles.optJSONObject(i);
                if (p == null) continue;
                String fixed = Logic.migratedProfileUrl(p.optString("name"), p.optString("service"), p.optString("url"));
                if (!fixed.equals(p.optString("url"))) {
                    p.put("url", fixed);
                    p.put("signupUrl", Logic.MUSE_URL);
                    String last = p.optString("lastUrl").toLowerCase(java.util.Locale.ROOT);
                    if (last.contains("claude.ai")) p.put("lastUrl", "");
                    changed = true;
                }
            }
            if (changed) store.save();
        } catch (Exception ignored) {}
    }

    // ---------- UI helpers ----------
    int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    GradientDrawable softRound(int color, int radiusDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(Math.max(1, dp(1)), strokeColor);
        return g;
    }

    /** Gradasi utama ungu-biru seperti tombol gambar acuan. */
    GradientDrawable blueGradient(int radiusDp) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(147, 51, 234), Color.rgb(124, 58, 237),
                        Color.rgb(37, 99, 235)});
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    /** Kartu kaca: gradasi lembut + garis ungu tipis + sudut besar. */
    GradientDrawable glassCard(int radiusDp) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                darkTheme
                        ? new int[]{Color.rgb(30, 27, 82), Color.rgb(13, 16, 52),
                                Color.rgb(46, 16, 101)}
                        : new int[]{Color.WHITE, Color.rgb(243, 244, 255),
                                Color.rgb(233, 232, 255)});
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(Math.max(1, dp(1)), BORDER_SOFT);
        return g;
    }

    /** Latar layar: langit malam ungu / pagi biru-ungu. */
    GradientDrawable screenBackground() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                darkTheme
                        ? new int[]{Color.rgb(10, 10, 46), Color.rgb(5, 8, 31),
                                Color.rgb(30, 10, 66)}
                        : new int[]{Color.rgb(219, 234, 254),
                                Color.rgb(238, 240, 255),
                                Color.rgb(245, 240, 255)});
    }

    TextView tv(String text, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(2), 0, dp(2));
        t.setLineSpacing(0, 1.08f);
        return t;
    }

    TextView screenTitle(String text) {
        TextView t = tv(text, 24, DARK, true);
        t.setPadding(dp(2), dp(2), dp(2), dp(10));
        return t;
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(glassCard(28));
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(12));
        c.setLayoutParams(lp);
        c.setElevation(dp(6));
        return c;
    }

    Button btn(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        // Lebar minimum bawaan Button bisa menyempitkan teks tetangganya
        // di baris horizontal sampai terpotong vertikal; matikan.
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setTextSize(14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(primary ? Color.WHITE : BLUE);
        b.setBackground(primary ? blueGradient(16)
                : glassCard(16));
        b.setElevation(primary ? dp(2) : 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), dp(8), dp(4));
        b.setLayoutParams(lp);
        b.setPadding(dp(18), dp(10), dp(18), dp(10));
        return b;
    }

    Button dangerBtn(String text) {
        Button b = btn(text, false);
        b.setTextColor(RED);
        b.setBackground(softRound(PILL_RED_BG, 16, BORDER_SOFT));
        return b;
    }

    Button bigBtn(String text) {
        Button b = btn(text, true);
        b.setTextSize(17);
        b.setPadding(dp(20), dp(14), dp(20), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(5), 0, dp(10));
        b.setLayoutParams(lp);
        return b;
    }

    TextView pill(String text, int bg, int fg) {
        TextView t = tv(text, 11, fg, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(softRound(bg, 999, BORDER_SOFT));
        t.setPadding(dp(11), dp(5), dp(11), dp(5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(3), dp(6), dp(3));
        t.setLayoutParams(lp);
        return t;
    }

    TextView avatar(String name, int bg) {
        String init = name == null || name.isEmpty() ? "?"
                : name.codePointAt(0) > 127 ? name
                : name.substring(0, 1).toUpperCase();
        TextView t = tv(init, 18, Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(softRound(bg, 999, BORDER_SOFT));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
        lp.setMargins(0, dp(2), dp(12), dp(2));
        t.setLayoutParams(lp);
        return t;
    }

    TextView smallAvatar(String name, int bg) {
        TextView t = avatar(name, bg);
        t.setTextSize(14);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(36));
        lp.setMargins(0, dp(2), dp(8), dp(2));
        t.setLayoutParams(lp);
        return t;
    }
    /** Avatar dari data akun/grup: foto pilihan Bran, atau emoji + warna. */
    View avatarForObject(JSONObject p, String fallbackEmoji, int sizeDp) {
        if (p != null && !p.optString("avatarPhotoB64").isEmpty()) {
            try {
                byte[] bytes = android.util.Base64.decode(
                        p.optString("avatarPhotoB64"), android.util.Base64.NO_WRAP);
                Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bmp != null) return photoAvatar(bmp, sizeDp);
            } catch (Throwable ignored) {}
        }
        String emoji = Logic.normalizeAvatarEmoji(
                p == null ? "" : p.optString("avatarEmoji"), fallbackEmoji);
        int color = p == null ? BLUE
                : Logic.avatarColorAt(Logic.avatarColorIndex(
                        (int) p.optLong("avatarColor", Logic.AVATAR_COLORS[0])));
        TextView t = avatar(emoji, color);
        t.setTextSize(sizeDp >= 48 ? 22 : 17);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(sizeDp), dp(sizeDp));
        lp.setMargins(0, dp(2), dp(10), dp(2));
        t.setLayoutParams(lp);
        return t;
    }

    View avatarForProfile(JSONObject p, boolean small) {
        return avatarForObject(p,
                p == null ? "🤖" : serviceIcon(p.optString("service")),
                small ? 36 : 48);
    }

    View avatarForGroup(JSONObject g, boolean small) {
        return avatarForObject(g, "👥", small ? 36 : 48);
    }

    ImageView photoAvatar(Bitmap bmp, int sizeDp) {
        ImageView image = new ImageView(this);
        image.setImageBitmap(bmp);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(softRound(PILL_BLUE_BG, 999, 0));
        image.setClipToOutline(true);
        image.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(sizeDp), dp(sizeDp));
        lp.setMargins(0, dp(2), dp(10), dp(2));
        image.setLayoutParams(lp);
        image.setContentDescription("Foto profil akun");
        return image;
    }

    View avatarForEmployee(JSONObject e, boolean small) {
        JSONObject linked = e == null ? null
                : profileById(e.optString("linkedProfileId"));
        if (linked != null) return avatarForProfile(linked, small);
        if (e != null && !e.optString("avatarPhotoB64").isEmpty())
            return avatarForProfile(e, small);
        String label = e == null ? "🤖"
                : Logic.normalizeAvatarEmoji(e.optString("avatarEmoji"),
                        e.optString("name"));
        int color = e != null && e.optBoolean("admin", false)
                ? PURPLE : BLUE;
        if (e != null && e.has("avatarColor"))
            color = Logic.avatarColorAt(Logic.avatarColorIndex(
                    (int) e.optLong("avatarColor", color)));
        return small ? smallAvatar(label, color) : avatar(label, color);
    }

    View avatarForMember(String key, boolean small) {
        String id = Logic.memberId(key);
        JSONObject e = key.startsWith("emp:") ? employeeById(id) : null;
        if (e != null) return avatarForEmployee(e, small);
        JSONObject p = key.startsWith("profile:") ? profileById(id) : null;
        if (p != null) return avatarForProfile(p, small);
        return small ? smallAvatar("👤", BLUE) : avatar("👤", BLUE);
    }

    View avatarBySender(String senderId, String name, boolean small) {
        if (senderId != null && !senderId.isEmpty()) {
            JSONObject e = employeeById(senderId);
            if (e != null) return avatarForEmployee(e, small);
            JSONObject profile = profileById(senderId);
            if (profile != null) return avatarForProfile(profile, small);
            JSONObject linked = employeeForProfile(senderId);
            if (linked != null) return avatarForEmployee(linked, small);
        }
        return avatarByName(name, small);
    }

    View avatarByName(String name, boolean small) {
        JSONArray emps = store.arr("employees");
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e != null && e.optString("name").equals(name))
                return avatarForEmployee(e, small);
        }
        JSONArray profiles = store.arr("profiles");
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject p = profiles.optJSONObject(i);
            if (p != null && p.optString("name").equals(name))
                return avatarForProfile(p, small);
        }
        return small ? smallAvatar(name, PURPLE)
                : avatar(name, PURPLE);
    }

    /** Menu titik tiga berwarna: ikon + tulisan, tidak kaku. */
    void showStyledMenu(String title, String[][] items,
                        java.util.function.IntConsumer onPick) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(10), dp(18), dp(14));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title).setView(box).create();
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            LinearLayout rowItem = new LinearLayout(this);
            rowItem.setOrientation(LinearLayout.HORIZONTAL);
            rowItem.setGravity(Gravity.CENTER_VERTICAL);
            rowItem.setPadding(dp(14), dp(13), dp(14), dp(13));
            rowItem.setBackground(softRound(darkTheme ? SURFACE_SOFT
                    : Color.parseColor(items[i][3]), 18, BORDER_SOFT));
            rowItem.setClickable(true);
            rowItem.setFocusable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(4), 0, dp(4));
            rowItem.setLayoutParams(lp);
            int itemColor = Color.parseColor(items[i][2]);
            if (darkTheme) {
                if (items[i][2].equals("#7C3AED")) itemColor = PURPLE;
                else if (items[i][2].equals("#1677E8")) itemColor = BLUE;
                else if (items[i][2].equals("#16A34A")) itemColor = GREEN;
                else if (items[i][2].equals("#DC2626")) itemColor = RED;
            }
            TextView icon = tv(items[i][0], 19, itemColor, false);
            icon.setGravity(Gravity.CENTER);
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(38),
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            rowItem.addView(icon);
            rowItem.addView(tv(items[i][1], 17, itemColor, true));
            rowItem.setOnClickListener(v -> {
                dialog.dismiss();
                onPick.accept(idx);
            });
            box.addView(rowItem);
        }
        dialog.show();
    }

    /**
     * Bagian edit profil/avatar: pratinjau, pilihan emoji ketuk, pilihan
     * warna ketuk, dan foto dari HP (tanpa izin baru). Pilihan disimpan
     * ke holder; pemanggil yang menulisnya saat Simpan ditekan.
     */
    LinearLayout avatarEditor(JSONObject obj, String fallbackEmoji,
                              String[] emojiSel, int[] colorSel,
                              String[] photoSel) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(fieldLabel("Foto / Avatar — ketuk pilihan"));
        LinearLayout previewBox = new LinearLayout(this);
        previewBox.setOrientation(LinearLayout.HORIZONTAL);
        previewBox.setGravity(Gravity.CENTER_VERTICAL);
        box.addView(previewBox);
        Runnable refresh = () -> {
            previewBox.removeAllViews();
            JSONObject preview = new JSONObject();
            try {
                preview.put("avatarEmoji", emojiSel[0]);
                preview.put("avatarColor", Logic.avatarColorAt(colorSel[0]));
                preview.put("avatarPhotoB64", photoSel[0]);
            } catch (Exception ignored) {}
            previewBox.addView(avatarForObject(preview, fallbackEmoji, 56));
            previewBox.addView(tv(photoSel[0].isEmpty()
                    ? "Avatar emoji + warna" : "Foto profil dari HP",
                    13, MUTED, false));
        };
        pendingAvatarPreviewBox = previewBox;
        pendingAvatarPreviewRefresh = refresh;
        pendingAvatarPhotoHolder = photoSel;
        refresh.run();
        box.addView(chipChoice(Logic.AVATAR_EMOJIS,
                new int[]{java.util.Arrays.asList(Logic.AVATAR_EMOJIS)
                        .indexOf(emojiSel[0])}, 8, i -> {
                    emojiSel[0] = Logic.AVATAR_EMOJIS[i];
                    photoSel[0] = "";
                    refresh.run();
                }));
        String[] colorDots = new String[Logic.AVATAR_COLOR_LABELS.length];
        for (int i = 0; i < colorDots.length; i++)
            colorDots[i] = "● " + Logic.AVATAR_COLOR_LABELS[i];
        box.addView(chipChoice(colorDots, colorSel, 4, i -> refresh.run()));
        Button pickPhoto = btn("🖼 Pilih Foto dari HP", false);
        pickPhoto.setOnClickListener(v -> {
            pendingAvatarPhotoHolder = photoSel;
            pendingAvatarPreviewRefresh = refresh;
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                startActivityForResult(intent, 56);
            } catch (Exception e) {
                toast("Pemilih foto tidak tersedia: " + e.getMessage());
            }
        });
        Button removePhoto = btn("Hapus Foto", false);
        removePhoto.setOnClickListener(v -> {
            photoSel[0] = "";
            refresh.run();
        });
        box.addView(row(pickPhoto, removePhoto));
        return box;
    }

    Button iconBtn(String text, String desc) {
        Button b = btn(text, false);
        b.setContentDescription(desc);
        b.setTextSize(18);
        b.setPadding(dp(10), dp(7), dp(10), dp(7));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46), dp(46));
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        b.setLayoutParams(lp);
        return b;
    }
    /** Bar Budget: isian putih terang di atas track ungu kontras. */
    LinearLayout progress(long used, long limit) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(softRound(
                Logic.budgetBarTrackColor(darkTheme), 999,
                Logic.budgetBarOutlineColor(darkTheme)));
        bar.setPadding(dp(2), dp(2), dp(2), dp(2));
        int pct = Logic.percentUsed(used, limit);
        bar.setContentDescription("Token terpakai " + pct + " persen");
        View fill = new View(this);
        fill.setBackground(softRound(Logic.BUDGET_BAR_FILL_COLOR, 999, 0));
        bar.addView(fill, new LinearLayout.LayoutParams(0, dp(12), pct));
        View rest = new View(this);
        bar.addView(rest, new LinearLayout.LayoutParams(0, dp(12), 100 - pct));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        bar.setLayoutParams(lp);
        return bar;
    }

    EditText input(String hint, String value, boolean password, boolean multi) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value == null ? "" : value);
        e.setTextSize(15);
        e.setTextColor(DARK);
        e.setHintTextColor(MUTED);
        e.setBackground(glassCard(18));
        e.setPadding(dp(15), dp(12), dp(15), dp(12));
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        if (multi) {
            e.setSingleLine(false);
            e.setMinLines(3);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(4));
        e.setLayoutParams(lp);
        return e;
    }

    LinearLayout row(View... views) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        for (View v : views) r.addView(v);
        return r;
    }

    /**
     * Chip membungkus ke baris baru bila tidak muat. Ini mencegah chip
     * panjang (mis. Pegawai: ...) terjepit jadi kolom vertikal sempit
     * dan mencegah kartu Budget membengkak setinggi chip terjepit itu.
     */
    static class FlowLayout extends ViewGroup {
        private final int gap;
        FlowLayout(android.content.Context context, int gapPx) {
            super(context);
            gap = gapPx;
        }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int available = Math.max(0, MeasureSpec.getSize(widthSpec)
                    - getPaddingLeft() - getPaddingRight());
            int x = 0, y = 0, rowHeight = 0, maxX = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                measureChild(child,
                        MeasureSpec.makeMeasureSpec(available, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int w = child.getMeasuredWidth();
                int h = child.getMeasuredHeight();
                if (x > 0 && x + gap + w > available) {
                    y += rowHeight + gap;
                    x = 0;
                    rowHeight = 0;
                }
                x += (x > 0 ? gap : 0) + w;
                maxX = Math.max(maxX, x);
                rowHeight = Math.max(rowHeight, h);
            }
            int height = y + rowHeight + getPaddingTop() + getPaddingBottom();
            setMeasuredDimension(
                    resolveSize(maxX + getPaddingLeft() + getPaddingRight(), widthSpec),
                    resolveSize(height, heightSpec));
        }
        @Override protected void onLayout(boolean changed, int l, int t,
                int r, int b) {
            int available = Math.max(0, r - l - getPaddingLeft() - getPaddingRight());
            int x = getPaddingLeft(), y = getPaddingTop(), rowHeight = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                int w = child.getMeasuredWidth();
                int h = child.getMeasuredHeight();
                if (x > getPaddingLeft()
                        && x - getPaddingLeft() + gap + w > available) {
                    y += rowHeight + gap;
                    x = getPaddingLeft();
                    rowHeight = 0;
                }
                if (x > getPaddingLeft()) x += gap;
                child.layout(x, y, x + w, y + h);
                x += w;
                rowHeight = Math.max(rowHeight, h);
            }
        }
    }

    FlowLayout pillFlow(View... views) {
        FlowLayout flow = new FlowLayout(this, dp(6));
        flow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        for (View v : views) {
            if (v.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp =
                        (LinearLayout.LayoutParams) v.getLayoutParams();
                lp.setMargins(0, dp(3), 0, dp(3));
                v.setLayoutParams(lp);
            }
            flow.addView(v);
        }
        return flow;
    }

    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    void copy(String label, String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText(label, text));
        toast(label + " disalin");
    }

    void confirm(String title, String msg, Runnable yes) {
        new AlertDialog.Builder(this)
                .setTitle(title).setMessage(msg)
                .setPositiveButton("Ya", (d, w) -> yes.run())
                .setNegativeButton("Batal", null)
                .show();
    }

    void errorDialog(String module, Exception e) {
        String report = "Bran SatuAkun v3.7 (versionCode 28)\nAndroid " + Build.VERSION.RELEASE
                + " • " + Build.MODEL + "\nModul: " + module + "\n"
                + e.getClass().getSimpleName() + ": " + e.getMessage()
                + "\nLaporan ini tidak memuat kata sandi/API key/config.";
        new AlertDialog.Builder(this)
                .setTitle("Ada yang gagal di " + module)
                .setMessage(report)
                .setPositiveButton("Salin laporan error", (d, w) -> copy("Laporan error", report))
                .setNegativeButton("Tutup", null)
                .show();
    }

    boolean animationsEnabled() {
        try {
            return Settings.Global.getFloat(getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f;
        } catch (Exception e) { return true; }
    }
    void stopAnimations() {
        for (Animator a : runningAnimators) a.cancel();
        runningAnimators.clear();
    }
    void trackAnimator(Animator a) {
        runningAnimators.add(a);
        a.start();
    }
    void pulse(View view, float scale, long duration) {
        if (!animationsEnabled() || view == null) return;
        ObjectAnimator x = ObjectAnimator.ofFloat(view, "scaleX", 1f, scale);
        ObjectAnimator y = ObjectAnimator.ofFloat(view, "scaleY", 1f, scale);
        for (ObjectAnimator a : new ObjectAnimator[]{x, y}) {
            a.setDuration(duration);
            a.setRepeatCount(ValueAnimator.INFINITE);
            a.setRepeatMode(ValueAnimator.REVERSE);
            trackAnimator(a);
        }
    }
    void gentleRobot() {
        if (!animationsEnabled() || headerRobot == null) return;
        ObjectAnimator bob = ObjectAnimator.ofFloat(headerRobot, "translationY", 0f, -dp(3));
        bob.setDuration(1600);
        bob.setRepeatCount(ValueAnimator.INFINITE);
        bob.setRepeatMode(ValueAnimator.REVERSE);
        trackAnimator(bob);
        ObjectAnimator tilt = ObjectAnimator.ofFloat(headerRobot, "rotation", -3f, 3f);
        tilt.setDuration(2200);
        tilt.setRepeatCount(ValueAnimator.INFINITE);
        tilt.setRepeatMode(ValueAnimator.REVERSE);
        trackAnimator(tilt);
    }
    void animateContentIn() {
        if (!animationsEnabled() || content == null) return;
        int count = Math.min(content.getChildCount(), 14);
        for (int i = 0; i < count; i++) {
            View child = content.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(dp(14));
            child.animate().alpha(1f).translationY(0f)
                    .setStartDelay(i * 35L).setDuration(260).start();
        }
    }
    @Override protected void onPause() {
        stopAnimations();
        if (content != null) for (int i = 0; i < content.getChildCount(); i++)
            content.getChildAt(i).animate().cancel();
        super.onPause();
    }
    @Override protected void onResume() {
        super.onResume();
        if (store != null && content != null) renderTab(tab);
    }

    @Override
    public void onConfigurationChanged(
            android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (store != null
                && Logic.normalizeThemePref(store.str("themePref")).equals("system")
                && Logic.themeIsDark("system", systemDark()) != darkTheme) {
            recreate();
        }
    }


    /**
     * Hero Beranda seperti gambar acuan: langit, bulan/matahari, bintang,
     * awan, gunung, dan pohon pinus digambar ringan dengan Canvas.
     * Mode terang jadi langit pagi, bukan sekadar invert.
     */
    class HeroView extends LinearLayout {
        HeroView() {
            super(MainActivity.this);
            setOrientation(LinearLayout.VERTICAL);
            setWillNotDraw(false);
            setClipToOutline(true);
            setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View v, Outline o) {
                    o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(28));
                }
            });
            setElevation(dp(8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(14));
            setLayoutParams(lp);
            setPadding(dp(20), dp(18), dp(20), dp(20));
        }
        @Override protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            // Langit
            paint.setShader(new android.graphics.LinearGradient(0, 0, w, h,
                    darkTheme ? new int[]{Color.rgb(24, 27, 84),
                            Color.rgb(37, 32, 110), Color.rgb(14, 16, 56)}
                            : new int[]{Color.rgb(125, 211, 252),
                            Color.rgb(196, 181, 253), Color.rgb(254, 243, 199)},
                    null, android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
            // Bintang (malam) / titik cahaya (pagi)
            paint.setColor(darkTheme ? Color.argb(200, 255, 255, 255)
                    : Color.argb(120, 255, 255, 255));
            float[][] stars = {{.42f,.16f},{.55f,.30f},{.63f,.12f},{.72f,.34f},
                    {.36f,.38f},{.86f,.10f},{.50f,.48f},{.94f,.42f}};
            for (float[] st : stars)
                canvas.drawCircle(w * st[0], h * st[1], dp(1) + 1, paint);
            // Bulan / matahari kanan atas dengan glow
            float cx = w * .86f, cy = h * .34f, r = Math.min(w, h) * .17f;
            paint.setColor(darkTheme ? Color.argb(60, 167, 139, 250)
                    : Color.argb(80, 253, 224, 71));
            canvas.drawCircle(cx, cy, r * 1.7f, paint);
            if (!darkTheme) {
                // Sinar matahari mode Light, posisi sama dengan bulan.
                paint.setColor(Color.argb(190, 251, 191, 36));
                paint.setStrokeWidth(dp(3));
                paint.setStrokeCap(Paint.Cap.ROUND);
                for (int i = 0; i < 12; i++) {
                    double a = Math.PI * i / 6.0;
                    canvas.drawLine(cx + (float) Math.cos(a) * r * 1.18f,
                            cy + (float) Math.sin(a) * r * 1.18f,
                            cx + (float) Math.cos(a) * r * 1.48f,
                            cy + (float) Math.sin(a) * r * 1.48f, paint);
                }
            }
            paint.setColor(darkTheme ? Color.rgb(226, 232, 255)
                    : Color.rgb(253, 224, 71));
            canvas.drawCircle(cx, cy, r, paint);
            if (!darkTheme) {
                paint.setColor(Color.argb(120, 255, 255, 255));
                canvas.drawCircle(cx - r * .3f, cy - r * .3f, r * .35f, paint);
            }
            if (darkTheme) {
                paint.setColor(Color.argb(70, 148, 163, 220));
                canvas.drawCircle(cx - r * .35f, cy - r * .2f, r * .18f, paint);
                canvas.drawCircle(cx + r * .3f, cy + r * .35f, r * .13f, paint);
                canvas.drawCircle(cx + r * .05f, cy - r * .45f, r * .10f, paint);
            }
            // Awan lembut
            paint.setColor(darkTheme ? Color.argb(90, 99, 102, 241)
                    : Color.argb(215, 255, 255, 255));
            for (float[] cl : new float[][]{{.66f,.52f},{.94f,.58f},{.08f,.86f}}) {
                canvas.drawOval(w * cl[0] - dp(46), h * cl[1] - dp(11),
                        w * cl[0] + dp(46), h * cl[1] + dp(11), paint);
                canvas.drawOval(w * cl[0] - dp(26), h * cl[1] - dp(20),
                        w * cl[0] + dp(26), h * cl[1] + dp(8), paint);
            }
            // Gunung berlapis
            Path far = new Path();
            far.moveTo(0, h); far.lineTo(w * .34f, h * .58f);
            far.lineTo(w * .55f, h * .78f); far.lineTo(w * .74f, h * .55f);
            far.lineTo(w, h * .80f); far.lineTo(w, h); far.close();
            paint.setColor(darkTheme ? Color.argb(150, 49, 46, 129)
                    : Color.argb(165, 147, 197, 253));
            canvas.drawPath(far, paint);
            Path near = new Path();
            near.moveTo(0, h); near.lineTo(w * .22f, h * .74f);
            near.lineTo(w * .48f, h * .90f); near.lineTo(w * .78f, h * .70f);
            near.lineTo(w, h * .88f); near.lineTo(w, h); near.close();
            paint.setColor(darkTheme ? Color.argb(210, 23, 20, 66)
                    : Color.argb(195, 129, 140, 248));
            canvas.drawPath(near, paint);
            // Pinus siluet kanan bawah
            paint.setColor(darkTheme ? Color.rgb(8, 10, 36)
                    : Color.rgb(67, 56, 202));
            for (float[] tr : new float[][]{{.90f,.98f,34},{.96f,.98f,44},{.84f,.98f,26}}) {
                float tx = w * tr[0], base = h * tr[1], th = dp((int) tr[2]);
                Path tree = new Path();
                tree.moveTo(tx, base - th);
                tree.lineTo(tx - th * .32f, base - th * .35f);
                tree.lineTo(tx - th * .12f, base - th * .35f);
                tree.lineTo(tx - th * .12f, base);
                tree.lineTo(tx + th * .12f, base);
                tree.lineTo(tx + th * .12f, base - th * .35f);
                tree.lineTo(tx + th * .32f, base - th * .35f);
                tree.close();
                canvas.drawPath(tree, paint);
            }
            super.onDraw(canvas);
        }
    }

    /** Hero sambutan Beranda (tanpa kartu contoh/pegawai seed). */
    LinearLayout heroCard() {
        HeroView hero = new HeroView();
        int fg = darkTheme ? Color.WHITE : Color.rgb(30, 27, 75);
        int sub = darkTheme ? Color.rgb(199, 210, 254)
                : Color.rgb(67, 56, 140);
        hero.addView(tv("Selamat datang di", 15, sub, false));
        hero.addView(tv("Bran SatuAkun 👋", 27, fg, true));
        hero.addView(tv("Satu akun, banyak fitur AI dalam satu tempat ⚡",
                13, sub, false));
        View line = new View(this);
        line.setBackground(blueGradient(999));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(56), dp(4));
        lp.setMargins(0, dp(10), 0, 0);
        line.setLayoutParams(lp);
        hero.addView(line);
        return hero;
    }

    /** Empty state estetik: ikon besar, teks ramah, tombol jelas. */
    LinearLayout emptyCard(String emoji, String title, String msg) {
        LinearLayout c = card();
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView icon = tv(emoji, 34, BLUE, false);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(softRound(PILL_PURPLE_BG, 999, BORDER_SOFT));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(76), dp(76)));
        c.addView(icon);
        TextView t = tv(title, 18, DARK, true);
        t.setGravity(Gravity.CENTER);
        c.addView(t);
        TextView m = tv(msg, 13, MUTED, false);
        m.setGravity(Gravity.CENTER);
        c.addView(m);
        return c;
    }

    void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(screenBackground());

        // Header terang seperti gambar acuan: robot, nama aplikasi, dan
        // tombol kembali yang hanya muncul bila ada layar sebelumnya.
        LinearLayout header = new LinearLayout(this);
        headerRoot = header;
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), dp(10), dp(10), dp(8));
        header.setBackgroundColor(Color.TRANSPARENT);

        headerBack = new Button(this);
        headerBack.setText("‹");
        headerBack.setContentDescription("Kembali ke layar sebelumnya");
        headerBack.setAllCaps(false);
        headerBack.setMinWidth(0);
        headerBack.setMinimumWidth(0);
        headerBack.setMinHeight(0);
        headerBack.setMinimumHeight(0);
        headerBack.setPadding(0, 0, 0, 0);
        headerBack.setTextSize(30);
        headerBack.setTextColor(BLUE);
        headerBack.setBackground(softRound(SURFACE_SOFT, 999, 0));
        headerBack.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        headerBack.setOnClickListener(v -> handleBack());
        header.addView(headerBack);

        headerRobot = tv("🤖", 27, BLUE, false);
        TextView robot = headerRobot;
        robot.setGravity(Gravity.CENTER);
        GradientDrawable robotRing = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(76, 29, 149), Color.rgb(37, 42, 110)});
        robotRing.setShape(GradientDrawable.OVAL);
        robotRing.setStroke(Math.max(2, dp(2)), Color.rgb(139, 92, 246));
        robot.setBackground(robotRing);
        robot.setLayoutParams(new LinearLayout.LayoutParams(dp(50), dp(50)));
        headerAvatarBox = new LinearLayout(this);
        headerAvatarBox.setOrientation(LinearLayout.HORIZONTAL);
        headerAvatarBox.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams avatarBoxLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        avatarBoxLp.setMargins(0, 0, dp(11), 0);
        headerAvatarBox.setLayoutParams(avatarBoxLp);
        headerAvatarBox.addView(robot);
        header.addView(headerAvatarBox);

        LinearLayout titles = new LinearLayout(this);
        headerTitles = titles;
        titles.setOrientation(LinearLayout.VERTICAL);
        headerTitle = tv("Bran SatuAkun ✔", 20, DARK, true);
        headerTitle.setMaxLines(1);
        headerTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        headerSubtitle = tv("🏛 Kantor AI Bran", 12, MUTED, true);
        headerSubtitle.setBackground(softRound(SURFACE_SOFT, 999, BORDER_SOFT));
        headerSubtitle.setPadding(dp(10), dp(3), dp(10), dp(3));
        headerSubtitle.setMaxLines(1);
        headerSubtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titles.addView(headerTitle);
        titles.addView(headerSubtitle);
        header.addView(titles, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        // Kanan atas: ikon VPN/globe, ikon mode Terang/Malam, dan di
        // ruang grup titik tiga. Kamera hanya di composer bawah.
        headerVpn = iconBtn("🌐", "VPN");
        headerVpn.setOnClickListener(v -> showTab("VPN"));
        header.addView(headerVpn);
        headerMode = iconBtn("🌓", "Mode tampilan");
        headerMode.setOnClickListener(v -> themeMenu());
        header.addView(headerMode);
        headerDots = iconBtn("⋮", "Menu grup");
        headerDots.setVisibility(View.GONE);
        header.addView(headerDots);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        contentScroll = scroll;
        scroll.setFillViewport(true);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(20));
        scroll.addView(content);
        root.addView(scroll);

        chatComposerBar = new LinearLayout(this);
        chatComposerBar.setOrientation(LinearLayout.VERTICAL);
        chatComposerBar.setBackground(glassCard(24));
        chatComposerBar.setPadding(dp(8), dp(6), dp(8), dp(6));
        chatComposerBar.setVisibility(View.GONE);
        root.addView(chatComposerBar);

        LinearLayout nav = new LinearLayout(this);
        bottomNav = nav;
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackground(glassCard(30));
        nav.setElevation(dp(10));
        nav.setPadding(dp(8), dp(7), dp(8), dp(9));
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        navLp.setMargins(dp(12), dp(4), dp(12), dp(12));
        nav.setLayoutParams(navLp);
        String[] tabs = {"Beranda", "Akun", "Chat", "Budget", "Menu"};
        String[] icons = {"🏠", "👤", "💬", "💰", "☰"};
        for (int i = 0; i < tabs.length; i++) {
            final String t = tabs[i];
            Button b = new Button(this);
            b.setText(icons[i] + "\n" + t);
            b.setAllCaps(false);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(0, dp(5), 0, dp(5));
            b.setTextSize(11);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setTag("nav_" + t);
            b.setBackgroundColor(Color.TRANSPARENT);
            b.setTextColor(t.equals(tab) ? BLUE : MUTED);
            b.setOnClickListener(v -> showTab(t));
            navButtons.add(b);
            nav.addView(b, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        root.addView(nav);
        // Menu bar bawah sembunyi saat keyboard terbuka (seperti WhatsApp),
        // muncul lagi saat keyboard ditutup.
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            android.graphics.Rect visible = new android.graphics.Rect();
            root.getWindowVisibleDisplayFrame(visible);
            int hidden = root.getRootView().getHeight() - visible.height();
            boolean keyboardOpen = hidden > dp(140);
            if (bottomNav != null) bottomNav.setVisibility(
                    keyboardOpen ? View.GONE : View.VISIBLE);
        });
        setContentView(root);
    }

    /** Header dinamis: di ruang grup tampil nama grup + anggota, bukan nama aplikasi. */
    void themeMenu() {
        String current = Logic.normalizeThemePref(store.str("themePref"));
        String[][] items = {
                {"☀️", "Terang" + (current.equals("light") ? "  ✓" : ""),
                        "#CA8A04", "#FEF3C7"},
                {"🌙", "Malam" + (current.equals("dark") ? "  ✓" : ""),
                        "#7C3AED", "#EDE9FE"},
                {"📱", "Ikuti HP / Otomatis" + (current.equals("system") ? "  ✓" : ""),
                        "#1677E8", "#EFF6FF"}
        };
        showStyledMenu("🎨 Mode Tampilan", items, which -> {
            store.put("themePref", Logic.THEME_PREFS[which]);
            toast("Tampilan: " + Logic.THEME_LABELS[which]);
            recreateWithFade();
        });
    }

    /** Transisi halus ganti Light/Dark/Otomatis: memudar lalu gambar ulang. */
    void recreateWithFade() {
        View rootView = getWindow().getDecorView();
        if (!animationsEnabled()) { recreate(); return; }
        rootView.animate().alpha(0.25f).scaleX(0.99f).scaleY(0.99f)
                .setDuration(180)
                .withEndAction(() -> {
                    recreate();
                    overridePendingTransition(
                            android.R.anim.fade_in, android.R.anim.fade_out);
                }).start();
    }

    void updateHeader() {
        if (headerTitle == null) return;
        JSONObject g = "Grup".equals(tab) ? currentGroup() : null;
        boolean compact = g != null;
        if (headerRoot != null) headerRoot.setPadding(
                dp(compact ? 8 : 12), dp(compact ? 8 : 10),
                dp(compact ? 8 : 10), dp(compact ? 8 : 8));
        if (headerBack != null) {
            int backSize = 36;
            headerBack.setTextSize(26);
            LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                    dp(backSize), dp(backSize));
            backLp.setMargins(0, 0, dp(6), 0);
            headerBack.setLayoutParams(backLp);
        }
        if (headerAvatarBox != null) {
            LinearLayout.LayoutParams avatarBoxLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            avatarBoxLp.setMargins(0, 0, dp(8), 0);
            headerAvatarBox.setLayoutParams(avatarBoxLp);
            headerAvatarBox.removeAllViews();
            int avatarSize = compact ? 38 : 44;
            if (g != null) {
                View groupAvatar = avatarForObject(g, "👥", avatarSize);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        dp(avatarSize), dp(avatarSize));
                lp.setMargins(0, 0, 0, 0);
                groupAvatar.setLayoutParams(lp);
                headerAvatarBox.addView(groupAvatar);
            } else if (headerRobot != null) {
                headerRobot.setText("🤖");
                headerRobot.setTextSize(23);
                headerRobot.setLayoutParams(
                        new LinearLayout.LayoutParams(dp(44), dp(44)));
                headerAvatarBox.addView(headerRobot);
            }
        }
        headerTitle.setTextSize(compact ? 16 : 18);
        headerSubtitle.setTextSize(compact ? 11 : 12);
        if (compact) {
            headerSubtitle.setBackgroundColor(Color.TRANSPARENT);
            headerSubtitle.setPadding(0, dp(1), 0, 0);
        } else {
            headerSubtitle.setBackground(softRound(SURFACE_SOFT, 999, BORDER_SOFT));
            headerSubtitle.setPadding(dp(10), dp(3), dp(10), dp(3));
        }
        if (headerMode != null && store != null) {
            String pref = Logic.normalizeThemePref(store.str("themePref"));
            // Di grup cukup satu ikon kecil agar nama grup tidak terpotong;
            // ketuk tetap membuka pilihan Terang/Malam/Otomatis.
            headerMode.setText(compact
                    ? (pref.equals("light") ? "☀️"
                        : pref.equals("dark") ? "🌙" : "🌓")
                    : "☀️ 🌙");
            headerMode.setTextSize(compact ? 15 : 13);
            headerMode.setPadding(0, 0, 0, 0);
            headerMode.setBackground(darkTheme ? blueGradient(999)
                    : softRound(Color.WHITE, 999, BORDER_SOFT));
            headerMode.setTextColor(darkTheme ? Color.WHITE : BLUE);
            LinearLayout.LayoutParams modeLp = new LinearLayout.LayoutParams(
                    dp(compact ? 34 : 58), dp(compact ? 34 : 38));
            modeLp.setMargins(dp(2), dp(2), dp(2), dp(2));
            headerMode.setLayoutParams(modeLp);
            headerMode.setContentDescription("Mode tampilan: "
                    + Logic.THEME_LABELS[Logic.themePrefIndex(pref)]
                    + ". Ketuk untuk memilih Terang, Malam, atau Ikuti HP.");
        }
        if (headerVpn != null) {
            boolean connected = vpnStatus.contains("tersambung");
            boolean connecting = vpnStatus.contains("Menghubungkan");
            headerVpn.setText(connecting ? "⏳" : "🌐");
            headerVpn.setTextSize(compact ? 15 : 16);
            headerVpn.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams vpnLp = new LinearLayout.LayoutParams(
                    dp(compact ? 34 : 38), dp(compact ? 34 : 38));
            vpnLp.setMargins(dp(2), dp(2), dp(2), dp(2));
            headerVpn.setLayoutParams(vpnLp);
            headerVpn.setBackground(softRound(
                    connected ? PILL_GREEN_BG : SURFACE_SOFT, 999,
                    connected ? GREEN : BORDER_SOFT));
            headerVpn.setContentDescription("VPN: " + vpnStatus
                    + ". Ketuk untuk membuka halaman VPN.");
        }
        if (headerDots != null) {
            headerDots.setTextSize(compact ? 17 : 18);
            headerDots.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(
                    dp(34), dp(34));
            dotsLp.setMargins(dp(2), dp(2), 0, dp(2));
            headerDots.setLayoutParams(dotsLp);
        }
        if (g != null) {
            headerTitle.setText(g.optString("name", "Grup"));
            headerSubtitle.setText(groupStatusText(g));
            headerDots.setVisibility(View.VISIBLE);
            headerDots.setOnClickListener(v -> groupMenu(g));
        } else {
            headerTitle.setText("Bran SatuAkun");
            headerSubtitle.setText("🏛 Kantor AI Bran");
            headerDots.setVisibility(View.GONE);
        }
    }

    /** Baris chip pilihan ketuk satu-pilih (provider/peran/mode/token). */
    LinearLayout chipChoice(String[] labels, int[] selected, int perRow,
                            java.util.function.IntConsumer onPick) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        java.util.List<Button> chips = new ArrayList<>();
        LinearLayout row = null;
        for (int i = 0; i < labels.length; i++) {
            if (i % perRow == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                wrap.addView(row);
            }
            final int idx = i;
            Button chip = btn(labels[i], false);
            chip.setTextSize(13);
            chip.setPadding(dp(12), dp(8), dp(12), dp(8));
            chips.add(chip);
            chip.setOnClickListener(v -> {
                selected[0] = idx;
                for (int j = 0; j < chips.size(); j++) styleChip(chips.get(j), j == idx);
                if (onPick != null) onPick.accept(idx);
            });
            row.addView(chip, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        for (int j = 0; j < chips.size(); j++) styleChip(chips.get(j), j == selected[0]);
        return wrap;
    }
    /** Chip pilihan banyak (skill): ketuk untuk nyala/mati. */
    LinearLayout chipMultiChoice(String[] labels, boolean[] selected,
                                 int perRow) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = null;
        for (int i = 0; i < labels.length; i++) {
            if (i % perRow == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                wrap.addView(row);
            }
            final int idx = i;
            Button chip = btn(labels[i], false);
            chip.setTextSize(13);
            chip.setPadding(dp(10), dp(8), dp(10), dp(8));
            styleChip(chip, selected[idx]);
            chip.setOnClickListener(v -> {
                selected[idx] = !selected[idx];
                styleChip(chip, selected[idx]);
            });
            row.addView(chip, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        return wrap;
    }
    java.util.List<String> employeeSkills(JSONObject e) {
        java.util.List<String> out = new ArrayList<>();
        JSONArray arr = e == null ? null : e.optJSONArray("skills");
        if (arr != null) for (int i = 0; i < arr.length(); i++) {
            String id = arr.optString(i);
            if (!id.isEmpty() && !out.contains(id)) out.add(id);
        }
        if (out.isEmpty() && e != null)
            out.addAll(Logic.defaultSkillsForRole(e.optString("role")));
        return out;
    }
    String employeeSkillsLabel(JSONObject e) {
        java.util.List<String> labels = new ArrayList<>();
        for (String id : employeeSkills(e)) labels.add(Logic.skillLabel(id));
        return String.join(" • ", labels);
    }
    /** Kartu ringkas: skill maks 3 + sisanya, kartu tidak kepanjangan. */
    String employeeSkillsCompactLabel(JSONObject e) {
        java.util.List<String> labels = new ArrayList<>();
        for (String id : employeeSkills(e)) labels.add(Logic.skillLabel(id));
        return Logic.compactSkillsLabel(labels, 3);
    }
    void styleChip(Button chip, boolean active) {
        chip.setTextColor(active ? Color.WHITE : BLUE);
        chip.setBackground(active ? blueGradient(999)
                : softRound(SURFACE_SOFT, 999, BORDER_SOFT));
    }
    TextView fieldLabel(String text) {
        TextView t = tv(text, 13, DARK, true);
        t.setPadding(0, dp(10), 0, dp(2));
        return t;
    }

    String modelHintText(String provider, String model) {
        if (provider.equals("manual"))
            return "👋 Manual: akun WebView, balas lewat Relay Manual.";
        if (provider.equals("gabungan"))
            return "🧩 Mode Otomatis Gabungan dalam satu pegawai: chat teks cepat "
                    + "Groq, gambar/video/audio/file Gemini, tugas berat/cadangan "
                    + "OpenRouter. Bila satu provider error/kosong, otomatis "
                    + "fallback provider lain. Token tercatat per provider.";
        return "Model terpilih: " + model
                + "\nKalau model ini HTTP 404, aplikasi otomatis coba model cadangan "
                + provider + " sebelum menampilkan error.";
    }

    /** Pilihan model ketuk; dibangun ulang saat provider berubah. */
    void rebuildModelChoice(LinearLayout box, int[] providerSel, int[] modelSel,
                            TextView hint) {
        box.removeAllViews();
        String prov = Logic.providerAt(providerSel[0]);
        if (prov.equals("manual") || prov.equals("gabungan")) {
            box.setVisibility(View.GONE);
            hint.setText(modelHintText(prov, ""));
            return;
        }
        box.setVisibility(View.VISIBLE);
        modelSel[0] = Math.max(0, Math.min(modelSel[0],
                Logic.modelValues(prov).length - 1));
        box.addView(chipChoice(Logic.modelLabels(prov), modelSel, 1,
                i -> hint.setText(modelHintText(prov, Logic.modelAt(prov, i)))));
        hint.setText(modelHintText(prov, Logic.modelAt(prov, modelSel[0])));
    }

    /** Migrasi model usang pegawai lama; API key tidak disentuh/dihapus. */
    void migrateEmployeeModels() {
        JSONArray emps = store.arr("employees");
        boolean changed = false;
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e == null) continue;
            String prov = Logic.normalizeProvider(e.optString("provider", "manual"));
            String migrated = Logic.migrateModel(prov, e.optString("model"));
            if (!prov.equals(e.optString("provider"))
                    || !migrated.equals(e.optString("model"))) {
                try {
                    e.put("provider", prov);
                    e.put("model", migrated);
                    e.remove("lastApiError");
                    e.remove("lastApiErrorAt");
                } catch (Exception ignored) {}
                changed = true;
            }
        }
        if (changed) store.save();
    }

    void recordApiError(JSONObject e, Exception ex) {
        if (e == null || ex == null) return;
        try {
            e.put("lastApiError", ex.getMessage() == null
                    ? ex.getClass().getSimpleName() : ex.getMessage());
            e.put("lastApiErrorAt", System.currentTimeMillis());
        } catch (Exception ignored) {}
        store.save();
    }

    void clearApiError(JSONObject e, String modelUsed) {
        if (e == null) return;
        try {
            if (modelUsed != null && !modelUsed.isEmpty()
                    && !e.optString("provider").equals("gabungan"))
                e.put("model", modelUsed);
            e.remove("lastApiError");
            e.remove("lastApiErrorAt");
        } catch (Exception ignored) {}
        store.save();
    }

    void screenMenu() {
        content.addView(screenTitle("☰ Menu"));
        // v3.4: Tampilan dan Tambah Pegawai tidak ada di Menu.
        // Tema tetap bisa diganti dari ikon matahari/bulan kanan atas;
        // pegawai dikelola dari kartu Kelola Pegawai di Beranda.
        String[] items = {"👥 Pegawai", "🔐 Brankas", "🛡️ VPN",
                "💾 Backup", "⭐ Hasil Akhir"};
        String[] dest = {"Pegawai", "Brankas", "VPN", "Backup", "Hasil"};
        for (int i = 0; i < items.length; i++) {
            final String target = dest[i];
            Button item = btn(items[i] + "   ➜", false);
            item.setTextSize(16);
            item.setTextColor(DARK);
            item.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            item.setPadding(dp(20), dp(15), dp(20), dp(15));
            LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            itemLp.setMargins(0, dp(4), 0, dp(4));
            item.setLayoutParams(itemLp);
            item.setOnClickListener(v -> showTab(target));
            content.addView(item);
        }
    }

    /** Pindah layar tanpa menumpuk riwayat tab/menu lama. */
    void showTab(String t) {
        navigation.navigate(t);
        renderTab(navigation.current());
    }

    /** Gambar ulang layar tanpa mengubah riwayat kembali. */
    void renderTab(String t) {
        tab = Logic.NavigationHistory.normalizeScreen(t);
        String active = tab.equals("Tambah") ? "Akun"
                : (tab.equals("Grup") || tab.equals("GrupInfo")) ? "Chat"
                : (tab.equals("Beranda") || tab.equals("Akun")
                        || tab.equals("Chat") || tab.equals("Budget")
                        || tab.equals("Menu")) ? tab : "Menu";
        for (Button b : navButtons) {
            String name = String.valueOf(b.getTag()).replace("nav_", "");
            boolean selected = name.equals(active);
            b.setTextColor(selected ? Color.WHITE
                    : (darkTheme ? Color.rgb(196, 193, 232) : MUTED));
            b.setBackground(selected ? blueGradient(22)
                    : softRound(Color.TRANSPARENT, 22, 0));
        }
        if (headerBack != null) {
            boolean canGoBack = navigation.canGoBack();
            // GONE (bukan INVISIBLE): di Beranda tidak ada sisa ruang kosong
            // bekas tombol kembali, logo rapat ke kiri.
            headerBack.setVisibility(canGoBack ? View.VISIBLE : View.GONE);
            if (headerAvatarBox != null && headerAvatarBox.getLayoutParams()
                    instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams avatarLp =
                        (LinearLayout.LayoutParams) headerAvatarBox.getLayoutParams();
                avatarLp.leftMargin = canGoBack ? dp(10) : 0;
                headerAvatarBox.setLayoutParams(avatarLp);
            }
        }
        updateHeader();
        stopAnimations();
        content.setBackgroundColor(Color.TRANSPARENT);
        content.removeAllViews();
        if (chatComposerBar != null) {
            chatComposerBar.removeAllViews();
            chatComposerBar.setVisibility(View.GONE);
        }
        try {
            switch (tab) {
                case "Beranda": screenStruktur(); break;
                case "Pegawai": screenPegawai(); break;
                case "Chat": screenGroupList(); break;
                case "Grup": screenChat(); break;
                case "GrupInfo": screenGroupInfo(); break;
                case "Budget": screenBudget(); break;
                case "Akun": screenAkun(); break;
                case "Tambah": screenTambahAkun(); break;
                case "Brankas": screenBrankas(); break;
                case "VPN": screenVpn(); break;
                case "Backup": screenBackup(); break;
                case "Hasil": screenHasil(); break;
                case "Menu": screenMenu(); break;
            }
        } catch (Exception e) {
            errorDialog(tab, e);
        }
        gentleRobot();
        animateContentIn();
    }

    /**
     * Kembali sederhana seperti WhatsApp: ruang grup -> daftar grup ->
     * Beranda; submenu -> Menu; tab -> Beranda. Tidak menelusuri menu lama.
     * Hanya Beranda yang meminta konfirmasi keluar.
     */
    void handleBack() {
        String parent = navigation.back();
        if (parent != null) {
            renderTab(parent);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Keluar aplikasi?")
                .setMessage("Bran SatuAkun akan ditutup. Sesi login akun tetap tersimpan.")
                .setPositiveButton("Keluar", (d, w) -> finish())
                .setNegativeButton("Tetap di sini", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("navCurrent", navigation.current());
        outState.putString("navTambahOrigin", navigation.tambahOrigin());
    }

    String modeOf(JSONObject e) {
        String m = e.optString("mode");
        if (m.isEmpty()) m = e.optBoolean("active", true) ? "standby" : "off";
        return m;
    }

    String modeLabel(JSONObject e) {
        switch (modeOf(e)) {
            case "off": return "⏸ Nonaktif";
            case "standby": return "🌙 Siaga";
            default: return "▶ Aktif";
        }
    }

    void chooseMode(JSONObject e, Runnable after) {
        String[] labels = {"⏸ Nonaktif", "🌙 Siaga hemat", "▶ Aktif"};
        String[] values = {"off", "standby", "active"};
        new AlertDialog.Builder(this)
                .setTitle("Mode " + e.optString("name"))
                .setItems(labels, (d, which) -> {
                    try {
                        e.put("mode", values[which]);
                        e.put("active", !values[which].equals("off"));
                    } catch (Exception ignored) {}
                    store.save();
                    toast(e.optString("name") + ": " + labels[which]);
                    after.run();
                })
                .show();
    }

    long empTokens(JSONObject e) {
        return e.optLong("tokIn", 0) + e.optLong("tokOut", 0);
    }

    long totalTokens() {
        long total = 0;
        JSONArray emps = store.arr("employees");
        for (int i = 0; i < emps.length(); i++) total += empTokens(emps.optJSONObject(i));
        return total;
    }

    // ---------- Beranda ----------
    String homeStatus(JSONObject e) {
        if (modeOf(e).equals("off")) return "⏸ Nonaktif";
        String status = apiStatusFor(e);
        if (status.equals("missing_key")) return "🔑 Perlu API Key";
        if (status.equals("missing_model")) return "🔑 Perlu Model API";
        if (status.equals("manual")) return "👋 Relay Manual";
        if (!status.equals("ready")) return "⚠️ Perlu Diatur";
        return modeOf(e).equals("active") ? "▶ Kerja" : "🌙 Siaga";
    }
    /** Kartu pintasan Beranda berikon (ketuk langsung ke tujuan). */
    LinearLayout homeShortcutCard(String icon, String title, String sub,
                                  Runnable action) {
        LinearLayout c = card();
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setClickable(true);
        c.setFocusable(true);
        TextView iconView = tv(icon, 26, BLUE, false);
        iconView.setGravity(Gravity.CENTER);
        iconView.setIncludeFontPadding(false);
        iconView.setPadding(0, 0, 0, 0);
        iconView.setBackground(softRound(PILL_PURPLE_BG, 999, BORDER_SOFT));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dp(64), dp(64));
        iconLp.setMargins(0, dp(4), 0, dp(6));
        iconLp.gravity = Gravity.CENTER_HORIZONTAL;
        iconView.setLayoutParams(iconLp);
        c.addView(iconView);
        TextView t = tv(title, 16, DARK, true);
        t.setGravity(Gravity.CENTER);
        c.addView(t);
        TextView d = tv(sub, 12, MUTED, false);
        d.setGravity(Gravity.CENTER);
        c.addView(d);
        c.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        c.setLayoutParams(lp);
        return c;
    }

    void screenStruktur() {
        content.addView(heroCard());
        // v3.6 Beranda: empat kartu ikon, tanpa kartu Chat.
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(homeShortcutCard("➕", "Tambah Akun",
                "Akun AI baru", this::chooseService));
        row1.addView(homeShortcutCard("👥", "Kelola Pegawai",
                "Langsung ke Pegawai", () -> showTab("Pegawai")));
        content.addView(row1);
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.addView(homeShortcutCard("🛡️", "VPN",
                "Server & koneksi", () -> showTab("VPN")));
        row2.addView(homeShortcutCard("🔐", "Brankas",
                "Rahasia aman", () -> showTab("Brankas")));
        content.addView(row2);

        content.addView(screenTitle("👥 Pegawai Bran"));
        content.addView(tv("Geser ke bawah untuk lihat keterangan tiap pegawai.",
                13, MUTED, false));
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.VERTICAL);
        strip.setPadding(dp(2), dp(6), dp(2), dp(6));

        JSONArray emps = store.arr("employees");
        JSONArray profiles = store.arr("profiles");
        java.util.Set<String> linkedProfileIds = new java.util.HashSet<>();
        int shown = 0;
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e == null || !visibleEmployee(e)) continue;
            if (!e.optString("linkedProfileId").isEmpty())
                linkedProfileIds.add(e.optString("linkedProfileId"));
            // Info saja: tanpa tombol Edit, tanpa tombol Buka.
            LinearLayout c = card();
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), dp(4), dp(4), dp(8));
            c.setLayoutParams(lp);
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.addView(avatarForEmployee(e, false));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(tv(e.optString("name"), 18, DARK, true));
            texts.addView(tv(e.optString("role") + " • " + providerLabel(e),
                    13, MUTED, false));
            head.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            c.addView(head);
            String status = homeStatus(e);
            c.addView(pillFlow(
                    pill(status, status.startsWith("🔑")
                            || status.startsWith("⚠️")
                            ? PILL_AMBER_BG : PILL_GREEN_BG,
                            status.startsWith("🔑")
                                    || status.startsWith("⚠️")
                                    ? AMBER_TEXT : GREEN),
                    pill("⚡ " + Logic.formatTokenCount(empTokens(e))
                            + " token", PILL_PURPLE_BG, PURPLE)));
            c.addView(tv("🧠 " + employeeSkillsCompactLabel(e), 13, MUTED, false));
            c.addView(linkedPill(linkedAccountLabel(e)));
            strip.addView(c);
            shown++;
        }
        // Akun yang belum tertaut pegawai tetap terlihat sebagai info,
        // supaya akun baru tidak hilang dari Beranda.
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject profile = profiles.optJSONObject(i);
            if (profile == null
                    || linkedProfileIds.contains(profile.optString("id"))
                    || employeeForProfile(profile.optString("id")) != null)
                continue;
            LinearLayout c = card();
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), dp(4), dp(4), dp(8));
            c.setLayoutParams(lp);
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.addView(avatarForProfile(profile, false));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(tv(profile.optString("name"), 18, DARK, true));
            texts.addView(tv(serviceIcon(profile.optString("service"))
                    + " " + profile.optString("service"), 13, MUTED, false));
            head.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            c.addView(head);
            c.addView(pillFlow(
                    pill(modeLabel(profile), PILL_GREEN_BG, GREEN),
                    pill("🔐 Sesi tersimpan", PILL_BLUE_BG, BLUE)));
            c.addView(tv("Akun AI • belum tertaut pegawai", 13, MUTED, false));
            strip.addView(c);
            shown++;
        }
        if (shown == 0) {
            LinearLayout empty = emptyCard("🤖", "Belum ada pegawai",
                    "Tambah akun atau kelola pegawai dari kartu di atas, "
                            + "nanti keterangannya muncul di sini.");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            empty.setLayoutParams(lp);
            strip.addView(empty);
        }
        content.addView(strip);
    }

    void editHomeAi(int idx) {
        JSONArray emps = store.arr("employees");
        JSONObject e = emps.optJSONObject(idx);
        if (e == null) return;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 24, 48, 24);
        EditText name = input("Nama AI", e.optString("name"), false, false);
        EditText role = input("Peran", e.optString("role"), false, false);
        Spinner mode = new Spinner(this);
        String[] modeLabels = {"⏸ Nonaktif", "🌙 Siaga hemat", "▶ Aktif"};
        String[] modeValues = {"off", "standby", "active"};
        mode.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, modeLabels));
        mode.setSelection("off".equals(modeOf(e)) ? 0
                : "active".equals(modeOf(e)) ? 2 : 1);
        JSONArray profiles = store.arr("profiles");
        List<String> profileLabels = new ArrayList<>();
        List<String> profileIds = new ArrayList<>();
        profileLabels.add("Tidak terhubung");
        profileIds.add("");
        int selectedProfile = 0;
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject p = profiles.optJSONObject(i);
            if (p == null) continue;
            profileLabels.add(serviceIcon(p.optString("service")) + " "
                    + p.optString("name") + " • " + p.optString("service"));
            profileIds.add(p.optString("id"));
            if (p.optString("id").equals(e.optString("linkedProfileId"))) {
                selectedProfile = profileIds.size() - 1;
            }
        }
        Spinner linked = new Spinner(this);
        linked.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, profileLabels));
        linked.setSelection(selectedProfile);
        form.addView(tv("Nama", 13, DARK, true));
        form.addView(name);
        form.addView(tv("Peran", 13, DARK, true));
        form.addView(role);
        form.addView(tv("Mode", 13, DARK, true));
        form.addView(mode);
        form.addView(tv("Profil akun terkait", 13, DARK, true));
        form.addView(linked);
        ScrollView sv = new ScrollView(this);
        sv.addView(form);
        new AlertDialog.Builder(this)
                .setTitle("✏️ Edit AI")
                .setView(sv)
                .setPositiveButton("Simpan", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) {
                        toast("Nama AI wajib diisi");
                        return;
                    }
                    try {
                        e.put("name", name.getText().toString().trim());
                        e.put("role", role.getText().toString().trim());
                        String md = modeValues[mode.getSelectedItemPosition()];
                        e.put("mode", md);
                        e.put("active", !md.equals("off"));
                        e.put("linkedProfileId",
                                profileIds.get(linked.getSelectedItemPosition()));
                    } catch (Exception ignored) {}
                    store.save();
                    showTab("Beranda");
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    void showHelp() {
        new AlertDialog.Builder(this)
                .setTitle("Bantuan")
                .setMessage("Grup: Chat > + Buat Grup. Buka grup > Info > + Anggota.\n\n"
                        + "Tambah akun: + Tambah Akun > pilih layanan > Buka / Login. "
                        + "Jumlah akun tidak dibatasi aplikasi dan sesi login tersimpan terpisah di HP ini.\n\n"
                        + "Mode anggota:\n🌙 Siaga hemat: kerja hanya saat Bran atau Admin memanggil.\n"
                        + "⏸ Nonaktif: diam, token 0.\n▶ Aktif: ikut kerja grup.\n\n"
                        + "Chat bisa kirim foto, video, file, dan voice note. "
                        + "Pegawai API membaca teks serta nama/jenis lampiran; video dan voice tidak otomatis dilihat/didengar AI.\n\n"
                        + "Backup terenkripsi mencakup data aplikasi, akun, grup, chat, dan media grup. "
                        + "Cookie sesi login WebView tidak ikut file backup karena Android tidak menyediakan cara resmi mengekspornya utuh; "
                        + "di HP baru login manual sekali, setelah itu sesi tersimpan lagi.\n\n"
                        + "Beranda berisi kartu Tambah Akun, Kelola Pegawai, VPN, Brankas, Chat, lalu deretan info pegawai yang bisa digeser. Pegawai baru Manual dulu.\n\n"
                        + "Format chat seperti WhatsApp: *tebal*, _miring_, ~coret~, `monospace`.\n\n"
                        + "Budget per akun: API otomatis dari usage provider; akun Muse/WebView diperbarui manual lewat Perbarui Token (tidak dibaca otomatis, sesi/cookie tidak diambil). Batas persen default aman 90%.\n\n"
                        + "Brankas dibuka dengan sidik jari atau kunci layar HP, tanpa PIN aplikasi baru.\n\n"
                        + "Impor Memori Akun: di kartu Pegawai/Akun atau Edit Pegawai, salin prompt, tempel sendiri di akun Muse asli, lalu tempel rangkumannya atau impor file .md/.txt. Memori tersimpan terenkripsi per pegawai dan dipakai saat membalas grup. Sesi/cookie/memori akun tidak di-scraping.\n\n"
                        + "Tombol kembali: grup ke daftar grup, daftar grup ke Beranda.")
                .setPositiveButton("Mengerti", null).show();
    }

    String providerLabel(JSONObject e) {
        String p = Logic.normalizeProvider(e.optString("provider", "manual"));
        if (p.equals("manual")) return "Akun biasa (manual)";
        if (p.equals("gabungan")) {
            java.util.List<String> ready = new ArrayList<>();
            for (String prov : Logic.API_PROVIDERS)
                if (!apiKeyFor(e, prov).isEmpty())
                    ready.add(Logic.providerDisplayName(prov));
            return "🧩 Gabungan Semua"
                    + (ready.isEmpty() ? " • belum ada API key"
                            : " • " + String.join(" + ", ready));
        }
        return p + " • " + e.optString("model");
    }

    void removeMembership(String key) {
        JSONArray groups = store.arr("groups");
        for (int i = 0; i < groups.length(); i++) {
            JSONObject g = groups.optJSONObject(i);
            JSONArray members = g == null ? null : g.optJSONArray("members");
            if (members != null) for (int j = members.length() - 1; j >= 0; j--)
                if (key.equals(members.optString(j))) members.remove(j);
            if (g != null) {
                JSONObject sources = g.optJSONObject("memberSources");
                if (sources != null) sources.remove(key);
                JSONObject modes = g.optJSONObject("memberModes");
                if (modes != null) modes.remove(key);
            }
        }
    }

    // ---------- Pegawai ----------
    JSONObject linkedProfileOf(JSONObject e) {
        return e == null ? null : profileById(e.optString("linkedProfileId"));
    }
    String linkedAccountLabel(JSONObject e) {
        JSONObject profile = linkedProfileOf(e);
        return profile == null ? "🚫 Tidak terhubung ke akun AI"
                : "🔗 Tertaut: " + serviceIcon(profile.optString("service"))
                    + " " + profile.optString("name") + " • "
                    + profile.optString("service");
    }
    String linkedEmployeeLabel(JSONObject profile) {
        JSONObject linked = profile == null ? null
                : employeeForProfile(profile.optString("id"));
        return linked == null ? "🚫 Belum tertaut ke pegawai"
                : "🔗 Pegawai: " + linked.optString("name")
                    + " • " + linked.optString("role");
    }
    TextView linkedPill(String label) {
        boolean linked = label.startsWith("🔗");
        return pill(label, linked ? PILL_GREEN_BG : PILL_AMBER_BG,
                linked ? GREEN : AMBER_TEXT);
    }


    String importedMemoryStatus(JSONObject e) {
        if (e == null || e.optString("importedMemory").trim().isEmpty())
            return "🧠 Memori akun asli: belum diimpor";
        String source = e.optString("importedMemorySource");
        long at = e.optLong("importedMemoryAt", 0);
        String date = at > 0 ? new java.text.SimpleDateFormat(
                "d MMM yyyy HH:mm", new java.util.Locale("id", "ID"))
                .format(new java.util.Date(at)) : "tanggal tidak tercatat";
        return "🧠 Memori impor: " + e.optString("importedMemory").trim().length()
                + " karakter • " + date
                + (source.isEmpty() ? "" : " • sumber: " + source);
    }

    void clearPendingMemoryImport() {
        pendingMemoryImportEmployeeId = "";
        pendingMemoryImportDraft = "";
        pendingMemoryImportSource = "";
        pendingMemoryImportMode = 0;
        pendingMemoryImportInput = null;
        pendingMemoryImportStatus = null;
        pendingMemoryImportSourceHolder = null;
    }

    void refreshAfterMemoryImport() {
        if (tab.equals("Pegawai") || tab.equals("Akun")
                || tab.equals("Beranda") || tab.equals("Budget"))
            showTab(tab);
    }

    /**
     * Impor Memori Akun per pegawai/akun tertaut, manual 3 langkah.
     * Tidak ada scraping sesi/cookie/memori akun: Bran menyalin prompt,
     * menempelnya sendiri di akun asli, lalu menempel hasilnya di sini.
     * Hasil tersimpan di database terenkripsi yang sama (Store).
     */
    void importMemoryDialog(JSONObject e) {
        if (e == null) return;
        JSONObject profile = linkedProfileOf(e);
        String employeeId = e.optString("id");
        boolean resumeDraft = employeeId.equals(pendingMemoryImportEmployeeId);
        String[] sourceHolder = {resumeDraft
                && !pendingMemoryImportSource.isEmpty()
                ? pendingMemoryImportSource
                : profile == null ? "Tempel manual"
                : profile.optString("name") + " • "
                        + profile.optString("service")};
        int[] modeSel = {resumeDraft ? pendingMemoryImportMode : 0};
        String prompt = Logic.memoryImportPrompt(e.optString("name"),
                profile == null ? e.optString("name")
                        : profile.optString("name"),
                profile == null ? "Muse" : profile.optString("service"));

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);
        form.addView(tv("Untuk pegawai " + e.optString("name")
                + (profile == null
                        ? " (belum tertaut ke akun AI)"
                        : " • akun tertaut " + profile.optString("name")
                                + " • " + profile.optString("service"))
                + ".\nMemori akun asli tidak diambil otomatis dan sesi/"
                + "cookie tidak di-scraping. Bran sendiri yang menyalin "
                + "prompt, menempelnya di akun asli, lalu menempel "
                + "rangkumannya di sini.", 13, MUTED, false));
        form.addView(tv(importedMemoryStatus(e), 13,
                e.optString("importedMemory").trim().isEmpty()
                        ? MUTED : GREEN, true));

        AlertDialog[] dialogHolder = new AlertDialog[1];
        EditText result = input("Tempel rangkuman memori dari akun asli di sini…",
                resumeDraft ? pendingMemoryImportDraft : "", false, true);
        result.setMinLines(7);
        TextView previewStatus = tv("", 12, MUTED, false);
        Runnable refreshPreview = () -> {
            String clean = Logic.cleanImportedMemory(
                    result.getText().toString());
            previewStatus.setText(clean.isEmpty()
                    ? "Pratinjau: belum ada rangkuman."
                    : "Pratinjau: " + clean.length() + " karakter • sumber: "
                            + sourceHolder[0] + " • "
                            + (modeSel[0] == 1
                                    ? "Ganti memori impor lama"
                                    : "Gabung ke memori impor lama")
                            + ". Memori pribadi tetap.");
            previewStatus.setTextColor(clean.isEmpty() ? MUTED : GREEN);
        };
        result.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a,
                    int b, int d) {}
            @Override public void onTextChanged(CharSequence c, int a,
                    int b, int d) {}
            @Override public void afterTextChanged(Editable c) {
                refreshPreview.run();
            }
        });

        Button step1 = bigBtn("1️⃣ Salin Prompt Memori");
        step1.setOnClickListener(v -> copy(
                "Prompt memori " + e.optString("name"), prompt));
        form.addView(step1);
        form.addView(tv("Prompt meminta rangkuman terstruktur: identitas "
                + "Bran, preferensi, proyek, akun tanpa rahasia, keputusan, "
                + "komitmen, dan gaya. Tanpa password/token/API key/cookie/kode.",
                12, MUTED, false));

        Button step2 = bigBtn(profile == null
                ? "2️⃣ Buka Akun Tertaut (belum terhubung)"
                : "2️⃣ Buka Akun " + profile.optString("name"));
        step2.setEnabled(profile != null);
        step2.setOnClickListener(v -> {
            pendingMemoryImportEmployeeId = employeeId;
            pendingMemoryImportDraft = result.getText().toString();
            pendingMemoryImportSource = sourceHolder[0];
            pendingMemoryImportMode = modeSel[0];
            copy("Prompt memori " + e.optString("name"), prompt);
            toast("Prompt tersalin. Tempel di akun "
                    + profile.optString("name")
                    + ", kirim, salin rangkumannya, lalu kembali ke sini.");
            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
            openProfile(profile, profile.optString("url"));
        });
        form.addView(step2);
        if (profile == null)
            form.addView(tv("Hubungkan pegawai ini ke akun AI dulu lewat "
                    + "Edit Pegawai, atau tempel rangkuman manual di bawah.",
                    12, RED, false));

        form.addView(fieldLabel("3️⃣ Tempel Hasil / Impor File .md atau .txt"));
        form.addView(result);
        Button pickFile = btn("📂 Impor File .md / .txt", false);
        pickFile.setOnClickListener(v -> {
            pendingMemoryImportEmployeeId = employeeId;
            pendingMemoryImportDraft = result.getText().toString();
            pendingMemoryImportSource = sourceHolder[0];
            pendingMemoryImportMode = modeSel[0];
            pendingMemoryImportInput = result;
            pendingMemoryImportStatus = previewStatus;
            pendingMemoryImportSourceHolder = sourceHolder;
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                        "text/plain", "text/markdown", "text/x-markdown"});
                startActivityForResult(intent, 59);
            } catch (Exception ex) {
                toast("Pemilih file tidak tersedia: " + ex.getMessage());
            }
        });
        form.addView(pickFile);
        form.addView(previewStatus);

        form.addView(fieldLabel("Cara simpan — ketuk pilihan"));
        form.addView(chipChoice(new String[]{
                "➕ Gabung", "♻️ Ganti"}, modeSel, 2,
                i -> refreshPreview.run()));
        form.addView(tv("Gabung menambah ke memori impor lama. Ganti "
                + "mengganti memori impor lama. Memori pribadi pegawai "
                + "tidak dihapus di kedua pilihan.", 12, MUTED, false));
        refreshPreview.run();

        if (!e.optString("importedMemory").trim().isEmpty()) {
            Button editImported = btn("✏️ Edit Memori Impor", false);
            editImported.setOnClickListener(v -> {
                result.setText(e.optString("importedMemory"));
                result.setSelection(result.getText().length());
                modeSel[0] = 1;
                sourceHolder[0] = e.optString("importedMemorySource")
                        .isEmpty() ? "Edit manual"
                        : e.optString("importedMemorySource") + " (diedit)";
                refreshPreview.run();
                toast("Memori impor dimuat. Ubah lalu ketuk Simpan Memori.");
            });
            Button deleteImported = dangerBtn("🗑 Hapus Memori Impor");
            deleteImported.setOnClickListener(v -> confirm(
                    "Hapus memori impor?",
                    "Memori impor " + e.optString("name")
                            + " dihapus. Memori pribadi dan akun aslinya "
                            + "tidak ikut terhapus.",
                    () -> {
                        try {
                            e.put("importedMemory", "");
                            e.put("importedMemoryAt", 0);
                            e.put("importedMemorySource", "");
                            e.put("importedMemoryAccountId", "");
                        } catch (Exception ignored) {}
                        store.save();
                        clearPendingMemoryImport();
                        if (dialogHolder[0] != null)
                            dialogHolder[0].dismiss();
                        toast("🗑 Memori impor " + e.optString("name")
                                + " dihapus");
                        refreshAfterMemoryImport();
                    }));
            form.addView(row(editImported, deleteImported));
        }

        Button save = bigBtn("💾 Simpan Memori");
        save.setOnClickListener(v -> {
            String incoming = Logic.cleanImportedMemory(
                    result.getText().toString());
            String error = Logic.importedMemoryError(incoming);
            if (error != null) { toast(error); return; }
            String merged = Logic.mergeImportedMemory(
                    e.optString("importedMemory"), incoming,
                    modeSel[0] == 1);
            if (merged.length() > Logic.MAX_IMPORTED_MEMORY_CHARS) {
                toast("Hasil gabungan terlalu panjang (" + merged.length()
                        + " karakter). Pilih Ganti atau ringkas dulu.");
                return;
            }
            Runnable doSave = () -> {
                try {
                    e.put("importedMemory", merged);
                    e.put("importedMemoryAt", System.currentTimeMillis());
                    e.put("importedMemorySource", sourceHolder[0]);
                    e.put("importedMemoryAccountId",
                            profile == null ? "" : profile.optString("id"));
                } catch (Exception ignored) {}
                store.save();
                clearPendingMemoryImport();
                if (dialogHolder[0] != null) dialogHolder[0].dismiss();
                toast("✅ Memori akun " + e.optString("name")
                        + " tersimpan terenkripsi dan dipakai saat membalas grup");
                refreshAfterMemoryImport();
            };
            if (Logic.likelySecretInMemory(incoming))
                confirm("Kelihatan ada rahasia",
                        "Rangkuman ini kelihatan memuat password/token/API "
                        + "key/cookie/kode. Sebaiknya hapus bagian itu dulu. "
                        + "Tetap simpan apa adanya?", doSave);
            else doSave.run();
        });
        form.addView(save);

        ScrollView sv = new ScrollView(this);
        sv.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("🧠 Impor Memori Akun — " + e.optString("name"))
                .setView(sv)
                .setNegativeButton("Batal", (d, w) ->
                        clearPendingMemoryImport())
                .create();
        dialog.setOnCancelListener(d -> clearPendingMemoryImport());
        dialogHolder[0] = dialog;
        dialog.show();
    }

    void screenPegawai() {
        content.addView(screenTitle("👥 Pegawai"));
        JSONArray emps = store.arr("employees");
        int visibleCount = 0;
        for (int i = 0; i < emps.length(); i++)
            if (visibleEmployee(emps.optJSONObject(i))) visibleCount++;
        if (visibleCount == 0) {
            LinearLayout empty = emptyCard("👥", "Belum ada pegawai",
                    "Daftar pegawai kosong. Tambahkan pegawai buatanmu sendiri "
                            + "lewat tombol di bawah; pegawai baru mulai Manual dulu.");
            content.addView(empty);
        }
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e == null || !visibleEmployee(e)) continue;
            final int idx = i;
            LinearLayout c = card();
            c.addView(row(avatarForEmployee(e, false),
                    tv(e.optString("name") + "\n" + e.optString("role"), 17, DARK, true)));
            c.addView(tv(providerLabel(e) + "  •  ⚡ " + empTokens(e) + " token", 13, MUTED, false));
            c.addView(tv("🧠 " + employeeSkillsCompactLabel(e), 12, MUTED, false));
            c.addView(tv(importedMemoryStatus(e), 12,
                    e.optString("importedMemory").trim().isEmpty()
                            ? MUTED : GREEN, false));
            Button importMemory = btn("🧠 Impor Memori Akun", false);
            importMemory.setOnClickListener(v -> importMemoryDialog(e));
            c.addView(importMemory);
            c.addView(pillFlow(pill(modeLabel(e),
                    modeOf(e).equals("off") ? PILL_RED_BG : PILL_GREEN_BG,
                    modeOf(e).equals("off") ? RED : GREEN),
                    linkedPill(linkedAccountLabel(e))));
            Button modeBtn = btn("Mode", false);
            modeBtn.setOnClickListener(v -> chooseMode(e, () -> showTab("Pegawai")));
            c.addView(modeBtn);
            if (!apiStatusFor(e).equals("ready")) {
                Button activate = bigBtn("⚡ Aktifkan Balasan");
                activate.setOnClickListener(v -> activateApiDialog(e));
                c.addView(activate);
                c.addView(tv(apiStatusFor(e).equals("manual")
                        ? "Masih manual/WebView. Ketuk Aktifkan Balasan, pilih provider, isi API key, Simpan & Tes."
                        : "Perlu API key/model. Ketuk Aktifkan Balasan untuk mengatur dan mengetes.",
                        12, MUTED, false));
            }
            Button edit = btn("Edit", false);
            edit.setOnClickListener(v -> {
                employeeReturnTab = "Pegawai";
                editEmployee(idx);
            });
            Button del = dangerBtn("Hapus");
            del.setOnClickListener(v -> confirm("Hapus pegawai?",
                    e.optString("name") + " dihapus dari daftar pegawai. Riwayat chat tetap tersimpan.",
                    () -> {
                        removeMembership(Logic.memberKey("emp", e.optString("id")));
                        emps.remove(idx);
                        store.save();
                        showTab("Pegawai");
                    }));
            c.addView(row(edit, del));
            content.addView(c);
        }

        Button add = bigBtn("➕ Tambah Pegawai");
        add.setOnClickListener(v -> {
            employeeReturnTab = "Pegawai";
            editEmployee(-1);
        });
        content.addView(add);

        // Memori Bersama: catatan tim, bukan kolom chat. Tertutup secara bawaan.
        LinearLayout shared = card();
        shared.addView(tv("🧠 Memori Bersama Tim", 16, DARK, true));
        shared.addView(tv("Catatan penting untuk semua AI, misalnya nama proyek, aturan, "
                + "atau fakta yang harus selalu diingat. Ini bukan chat: isinya tidak "
                + "dibalas siapa pun, tetapi dibaca pegawai API setiap kali bekerja "
                + "agar jawaban mereka nyambung.", 13, MUTED, false));
        String sharedNow = store.str("sharedMemory");
        TextView sharedStatus = tv(sharedNow.trim().isEmpty()
                ? "○ Belum ada catatan tersimpan."
                : "✅ Tersimpan (" + sharedNow.trim().length() + " karakter) • dibaca pegawai API saat bekerja.",
                13, sharedNow.trim().isEmpty() ? MUTED : GREEN, true);
        shared.addView(sharedStatus);
        LinearLayout sharedForm = new LinearLayout(this);
        sharedForm.setOrientation(LinearLayout.VERTICAL);
        sharedForm.setVisibility(View.GONE);
        EditText sharedMem = input("Tulis catatan untuk semua AI…", sharedNow, false, true);
        sharedForm.addView(sharedMem);
        Button saveShared = btn("💾 Simpan Memori", true);
        saveShared.setOnClickListener(v -> {
            store.put("sharedMemory", sharedMem.getText().toString());
            String saved = sharedMem.getText().toString().trim();
            sharedStatus.setText(saved.isEmpty()
                    ? "○ Belum ada catatan tersimpan."
                    : "✅ Tersimpan (" + saved.length() + " karakter) • dibaca pegawai API saat bekerja.");
            sharedStatus.setTextColor(saved.isEmpty() ? MUTED : GREEN);
            toast("✅ Memori bersama tersimpan. Pegawai API akan membacanya saat bekerja.");
        });
        sharedForm.addView(saveShared);
        Button toggleShared = btn("✏️ Lihat / Ubah Catatan", false);
        toggleShared.setOnClickListener(v -> {
            boolean show = sharedForm.getVisibility() != View.VISIBLE;
            sharedForm.setVisibility(show ? View.VISIBLE : View.GONE);
            toggleShared.setText(show ? "▲ Tutup Catatan" : "✏️ Lihat / Ubah Catatan");
        });
        shared.addView(toggleShared);
        shared.addView(sharedForm);
        content.addView(shared);

        LinearLayout keys = card();
        keys.addView(tv("🔑 API Key", 16, DARK, true));
        JSONObject apiKeys = store.db.optJSONObject("apiKeys");
        if (apiKeys == null) apiKeys = new JSONObject();
        final JSONObject keysObj = apiKeys;
        for (String p : new String[]{"groq", "openrouter", "gemini"}) {
            EditText k = input("API key " + p,
                    keysObj.optString(p, ""), true, false);
            keys.addView(tv(p, 13, DARK, true));
            keys.addView(k);
            Button save = btn("Simpan", false);
            save.setOnClickListener(v -> {
                try {
                    keysObj.put(p, k.getText().toString().trim());
                    store.db.put("apiKeys", keysObj);
                } catch (Exception ignored) {}
                store.save();
                toast("Key " + p + " disimpan terenkripsi");
            });
            keys.addView(save);
        }
        CheckBox freeOnly = new CheckBox(this);
        freeOnly.setText("Hanya gratis");
        freeOnly.setChecked(store.db.optBoolean("freeOnly", true));
        freeOnly.setOnCheckedChangeListener((v, checked) -> store.put("freeOnly", checked));
        keys.addView(freeOnly);
        content.addView(keys);
    }

    void editEmployee(int idx) {
        JSONArray emps = store.arr("employees");
        JSONObject e = idx >= 0 ? emps.optJSONObject(idx) : new JSONObject();
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);

        EditText name = input("Nama AI, mis. Muse / Peneliti", e.optString("name"), false, false);
        form.addView(fieldLabel("Nama"));
        form.addView(name);

        int[] roleSel = {Logic.roleIndex(e.optString("role"))};
        EditText customRole = input("Peran lain…",
                roleSel[0] == Logic.ROLE_OPTIONS.length - 1 ? e.optString("role") : "", false, false);
        customRole.setVisibility(roleSel[0] == Logic.ROLE_OPTIONS.length - 1
                ? View.VISIBLE : View.GONE);
        form.addView(fieldLabel("Peran — ketuk pilihan"));
        form.addView(chipChoice(Logic.ROLE_OPTIONS, roleSel, 3,
                i -> customRole.setVisibility(
                        i == Logic.ROLE_OPTIONS.length - 1 ? View.VISIBLE : View.GONE)));
        form.addView(customRole);

        boolean[] skillSel = new boolean[Logic.SKILL_IDS.length];
        java.util.List<String> currentSkills = employeeSkills(e);
        for (int i = 0; i < Logic.SKILL_IDS.length; i++)
            skillSel[i] = currentSkills.contains(Logic.SKILL_IDS[i]);
        form.addView(fieldLabel("🧠 Skill bawaan Muse — ketuk pilihan"));
        form.addView(tv("Semua pegawai bisa memakai skill ini. Admin membagi "
                + "tugas sesuai skill: narasi, visual/video, pemeriksa, "
                + "lalu Admin menggabungkan hasil. Hanya yang ditugaskan bangun.",
                12, MUTED, false));
        form.addView(chipMultiChoice(Logic.SKILL_LABELS, skillSel, 2));

        // Hubungkan ke akun AI buatan Bran: tinggal ketuk, termasuk
        // pilihan tidak terhubung. Mengganti/memutus tautan hanya
        // mengubah linkedProfileId, tidak menghapus akun/sesi/pegawai.
        JSONArray accountProfiles = store.arr("profiles");
        java.util.List<String> linkIds = new ArrayList<>();
        java.util.List<String> linkLabels = new ArrayList<>();
        linkIds.add("");
        linkLabels.add("🚫 Tidak Terhubung");
        int[] linkSel = {0};
        for (int i = 0; i < accountProfiles.length(); i++) {
            JSONObject profile = accountProfiles.optJSONObject(i);
            if (profile == null) continue;
            JSONObject other = employeeForProfile(profile.optString("id"));
            String suffix = other != null && other != e
                    ? " (tertaut ke " + other.optString("name") + ")" : "";
            linkIds.add(profile.optString("id"));
            linkLabels.add(serviceIcon(profile.optString("service")) + " "
                    + profile.optString("name") + " • "
                    + profile.optString("service") + suffix);
            if (profile.optString("id").equals(e.optString("linkedProfileId")))
                linkSel[0] = linkIds.size() - 1;
        }
        form.addView(fieldLabel("🔗 Hubungkan ke Akun AI — ketuk pilihan"));
        if (accountProfiles.length() == 0)
            form.addView(tv("Belum ada akun AI. Tambahkan dulu lewat tab Akun, "
                    + "atau pilih Tidak Terhubung.", 13, MUTED, false));
        form.addView(chipChoice(
                linkLabels.toArray(new String[0]), linkSel, 2, null));
        form.addView(tv("Mengganti atau memutus tautan tidak menghapus "
                + "akun, sesi login, atau pegawai.", 12, MUTED, false));
        form.addView(fieldLabel("🧠 Memori Akun Asli"));
        form.addView(tv(importedMemoryStatus(e), 12,
                e.optString("importedMemory").trim().isEmpty()
                        ? MUTED : GREEN, false));
        Button importMemory = btn("🧠 Impor Memori Akun", false);
        importMemory.setOnClickListener(v -> {
            if (idx < 0) {
                toast("Simpan pegawai dulu, lalu impor memorinya.");
                return;
            }
            String chosenLink = linkIds.get(
                    Math.min(linkSel[0], linkIds.size() - 1));
            if (!chosenLink.equals(e.optString("linkedProfileId"))) {
                toast("Simpan perubahan tautan akun dulu, lalu impor memori.");
                return;
            }
            importMemoryDialog(e);
        });
        form.addView(importMemory);

        boolean isNewEmployee = idx < 0;
        int[] providerSel = {Logic.providerIndex(isNewEmployee
                ? Logic.defaultProviderForNewEmployee()
                : e.optString("provider", "manual"))};
        int[] modelSel = {Logic.modelIndex(Logic.providerAt(providerSel[0]),
                e.optString("model"))};
        LinearLayout modelBox = new LinearLayout(this);
        modelBox.setOrientation(LinearLayout.VERTICAL);
        TextView modelHint = tv("", 12, MUTED, false);
        // Satu pegawai bisa menyimpan key Groq+Gemini+OpenRouter
        // sekaligus (mode Gabungan Semua). Kosong = pakai tersimpan.
        java.util.Map<String, EditText> keyFields = new java.util.HashMap<>();
        LinearLayout apiBox = new LinearLayout(this);
        apiBox.setOrientation(LinearLayout.VERTICAL);
        apiBox.addView(fieldLabel("API Key — kosongkan bila sudah tersimpan"));
        for (String prov : Logic.API_PROVIDERS) {
            boolean saved = !apiKeyFor(e, prov).isEmpty();
            apiBox.addView(tv(Logic.providerDisplayName(prov)
                    + (saved ? " • ✅ key tersimpan" : " • belum ada key"),
                    12, saved ? GREEN : MUTED, true));
            EditText field = input("API key " + prov
                    + (saved ? " (kosong = tetap tersimpan)" : " (opsional)"),
                    "", true, false);
            keyFields.put(prov, field);
            apiBox.addView(field);
        }
        apiBox.addView(tv("Key tersimpan terenkripsi per pegawai di HP ini. "
                + "Mode Gabungan memakai ketiganya otomatis; provider "
                + "tunggal memakai key provider itu saja.",
                12, MUTED, false));
        Runnable refreshProvider = () -> {
            String prov = Logic.providerAt(providerSel[0]);
            apiBox.setVisibility(prov.equals("manual") ? View.GONE : View.VISIBLE);
            for (java.util.Map.Entry<String, EditText> entry
                    : keyFields.entrySet()) {
                boolean show = prov.equals("gabungan")
                        || prov.equals(entry.getKey());
                entry.getValue().setVisibility(
                        show ? View.VISIBLE : View.GONE);
            }
            rebuildModelChoice(modelBox, providerSel, modelSel, modelHint);
        };
        if (isNewEmployee) {
            form.addView(fieldLabel("Cara membalas"));
            form.addView(tv("👋 Manual dulu. API hanya diatur nanti lewat ⚡ Aktifkan Balasan.",
                    13, MUTED, false));
        } else {
            form.addView(fieldLabel("Cara membalas — ketuk pilihan"));
            form.addView(chipChoice(Logic.PROVIDER_LABELS, providerSel, 2, i -> {
                modelSel[0] = 0;
                refreshProvider.run();
            }));
            form.addView(fieldLabel("Model — ketuk pilihan"));
            form.addView(modelBox);
            form.addView(modelHint);
            form.addView(apiBox);
            refreshProvider.run();
        }

        int[] modeSel = {Logic.modeIndex(modeOf(e))};
        form.addView(fieldLabel("Mode — ketuk pilihan"));
        form.addView(chipChoice(Logic.MODE_LABELS, modeSel, 3, null));

        long currentLimit = e.optLong("limit", 20000);
        int limitIdx = Logic.tokenLimitIndex(currentLimit);
        int[] limitSel = {limitIdx >= 0 ? limitIdx : 1};
        form.addView(fieldLabel("Batas token — ketuk pilihan"));
        form.addView(chipChoice(Logic.TOKEN_LIMIT_LABELS, limitSel, 3, null));

        Switch admin = new Switch(this);
        admin.setText("👑 Admin/Koordinator");
        admin.setTextSize(15);
        admin.setChecked(e.optBoolean("admin", false));
        admin.setPadding(0, dp(12), 0, dp(4));
        form.addView(admin);

        // Lanjutan tertutup: instruksi, memori, token custom.
        LinearLayout advanced = new LinearLayout(this);
        advanced.setOrientation(LinearLayout.VERTICAL);
        advanced.setVisibility(View.GONE);
        EditText instruction = input("Instruksi kerja pegawai ini",
                e.optString("instruction"), false, true);
        EditText memory = input("Memori pribadi pegawai ini", e.optString("memory"), false, true);
        EditText customLimit = input("Batas token custom (kosong = pakai pilihan di atas)",
                limitIdx >= 0 ? "" : String.valueOf(currentLimit), false, false);
        customLimit.setInputType(InputType.TYPE_CLASS_NUMBER);
        advanced.addView(fieldLabel("Instruksi kerja"));
        advanced.addView(instruction);
        advanced.addView(fieldLabel("Memori pribadi"));
        advanced.addView(memory);
        advanced.addView(fieldLabel("Batas token custom"));
        advanced.addView(customLimit);
        Button toggleAdv = btn("⚙️ Lanjutan ▾", false);
        toggleAdv.setOnClickListener(v -> {
            boolean show = advanced.getVisibility() != View.VISIBLE;
            advanced.setVisibility(show ? View.VISIBLE : View.GONE);
            toggleAdv.setText(show ? "⚙️ Lanjutan ▴" : "⚙️ Lanjutan ▾");
        });
        form.addView(toggleAdv);
        form.addView(advanced);

        ScrollView sv = new ScrollView(this);
        sv.addView(form);
        new AlertDialog.Builder(this)
                .setTitle(idx >= 0 ? "✏️ Edit Pegawai" : "➕ Tambah Pegawai")
                .setView(sv)
                .setPositiveButton("Simpan", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) {
                        toast("Nama pegawai wajib diisi"); return;
                    }
                    try {
                        String prov = Logic.providerForEmployeeSave(isNewEmployee,
                                Logic.providerAt(providerSel[0]));
                        String md = Logic.modeAt(modeSel[0]);
                        long lim = Logic.tokenLimitAt(limitSel[0], currentLimit);
                        String custom = customLimit.getText().toString().trim();
                        if (!custom.isEmpty()) {
                            try { lim = Long.parseLong(custom); } catch (Exception ignored) {}
                        }
                        e.put("id", e.optString("id", "emp_" + System.nanoTime()));
                        if (e.optString("id").isEmpty()) e.put("id", "emp_" + System.nanoTime());
                        e.put("name", name.getText().toString().trim());
                        e.put("role", Logic.roleAt(roleSel[0], customRole.getText().toString()));
                        JSONArray skills = new JSONArray();
                        for (int i = 0; i < Logic.SKILL_IDS.length; i++)
                            if (skillSel[i]) skills.put(Logic.SKILL_IDS[i]);
                        e.put("skills", skills);
                        e.put("provider", prov);
                        e.put("model", prov.equals("gabungan")
                                ? "otomatis"
                                : Logic.modelAt(prov, modelSel[0]));
                        e.remove("lastApiError");
                        e.remove("lastApiErrorAt");
                        e.put("instruction", instruction.getText().toString());
                        e.put("memory", memory.getText().toString());
                        e.put("limit", lim);
                        e.put("admin", admin.isChecked());
                        e.put("mode", md);
                        e.put("active", !md.equals("off"));
                        String chosenLink = linkIds.get(
                                Math.min(linkSel[0], linkIds.size() - 1));
                        e.put("linkedProfileId", chosenLink);
                        if (!chosenLink.isEmpty()) {
                            // Satu akun tertaut ke satu pegawai: pegawai
                            // lain hanya diputus tautannya, tidak dihapus.
                            for (int i = 0; i < emps.length(); i++) {
                                JSONObject other = emps.optJSONObject(i);
                                if (other != null && other != e
                                        && chosenLink.equals(
                                                other.optString("linkedProfileId")))
                                    other.put("linkedProfileId", "");
                            }
                        }
                        if (isNewEmployee || !chosenLink.isEmpty()) {
                            e.put("seed", false);
                            e.put("userAdded", true);
                        }
                        if (!prov.equals("manual")) {
                            for (String keyProv : Logic.API_PROVIDERS) {
                                if (!prov.equals("gabungan")
                                        && !prov.equals(keyProv)) continue;
                                EditText field = keyFields.get(keyProv);
                                if (field != null)
                                    saveEmployeeApiKey(e, keyProv,
                                            field.getText().toString());
                            }
                        }
                        if (idx < 0) emps.put(e);
                    } catch (Exception ignored) {}
                    store.save();
                    toast("✅ " + e.optString("name") + " tersimpan");
                    showTab(employeeReturnTab);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // ---------- Grup Chat ----------
    JSONObject employeeForProfile(String profileId) {
        JSONArray emps = store.arr("employees");
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e != null && profileId.equals(e.optString("linkedProfileId"))) return e;
        }
        return null;
    }
    JSONObject ensureLinkedEmployee(JSONObject profile) {
        if (profile == null) return null;
        JSONObject existing = employeeForProfile(profile.optString("id"));
        if (existing != null) return existing;
        try {
            JSONObject e = new JSONObject();
            e.put("id", "emp_" + java.util.UUID.randomUUID().toString());
            e.put("name", profile.optString("name", "AI"));
            e.put("role", profile.optString("service", "Pegawai AI"));
            e.put("provider", "manual");
            e.put("model", "");
            e.put("instruction", "Kamu pegawai AI Bran. Balas singkat, jelas, dan ramah. " + Logic.chatFormatInstruction());
            e.put("memory", "");
            e.put("limit", 20000);
            e.put("admin", false);
            e.put("mode", Logic.normalizeMode(profile.optString("mode", "standby"), true));
            e.put("active", !modeOf(e).equals("off"));
            e.put("linkedProfileId", profile.optString("id"));
            e.put("seed", false);
            e.put("userAdded", true);
            JSONArray skills = new JSONArray();
            for (String id : Logic.defaultSkillsForRole(e.optString("role")))
                skills.put(id);
            e.put("skills", skills);
            store.arr("employees").put(e);
            return e;
        } catch (Exception ex) { return null; }
    }
    JSONObject employeeForMemberKey(String key) {
        if (key == null) return null;
        if (key.startsWith("emp:")) return employeeById(Logic.memberId(key));
        if (key.startsWith("profile:")) {
            JSONObject profile = profileById(Logic.memberId(key));
            return profile == null ? null : ensureLinkedEmployee(profile);
        }
        return null;
    }
    void activateApiDialog(JSONObject e) {
        if (e == null) return;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);
        form.addView(tv("Aktifkan balasan otomatis untuk " + e.optString("name")
                + ". Akun WebView tetap tersimpan; API dipakai agar AI bisa membalas di grup. "
                + "🧩 Gabungan Semua menyimpan key Groq+Gemini+OpenRouter dalam "
                + "satu pegawai dan memilih otomatis: teks Groq, media Gemini, "
                + "tugas berat/cadangan OpenRouter.",
                13, MUTED, false));
        int[] providerSel = {Logic.providerIndex(
                e.optString("provider", "manual").equals("manual")
                        ? "gabungan" : e.optString("provider"))};
        int[] modelSel = {Logic.modelIndex(Logic.providerAt(providerSel[0]),
                e.optString("model"))};
        LinearLayout modelBox = new LinearLayout(this);
        modelBox.setOrientation(LinearLayout.VERTICAL);
        TextView modelHint = tv("", 12, MUTED, false);
        java.util.Map<String, EditText> keyFields = new java.util.HashMap<>();
        LinearLayout keyBox = new LinearLayout(this);
        keyBox.setOrientation(LinearLayout.VERTICAL);
        for (String prov : Logic.API_PROVIDERS) {
            boolean saved = !apiKeyFor(e, prov).isEmpty();
            keyBox.addView(tv(Logic.providerDisplayName(prov)
                    + (saved ? " • ✅ key tersimpan" : " • belum ada key"),
                    12, saved ? GREEN : MUTED, true));
            EditText field = input("API key " + prov
                    + (saved ? " (kosong = tetap tersimpan)" : " (opsional)"),
                    "", true, false);
            keyFields.put(prov, field);
            keyBox.addView(field);
        }
        Runnable refreshKeys = () -> {
            String prov = Logic.providerAt(providerSel[0]);
            keyBox.setVisibility(prov.equals("manual")
                    ? View.GONE : View.VISIBLE);
            for (java.util.Map.Entry<String, EditText> entry
                    : keyFields.entrySet()) {
                entry.getValue().setVisibility(
                        prov.equals("gabungan")
                                || prov.equals(entry.getKey())
                                ? View.VISIBLE : View.GONE);
            }
        };
        form.addView(fieldLabel("Provider — ketuk pilihan"));
        form.addView(chipChoice(Logic.PROVIDER_LABELS, providerSel, 2, i -> {
            modelSel[0] = 0;
            rebuildModelChoice(modelBox, providerSel, modelSel, modelHint);
            refreshKeys.run();
        }));
        form.addView(fieldLabel("Model — ketuk pilihan"));
        form.addView(modelBox);
        form.addView(modelHint);
        rebuildModelChoice(modelBox, providerSel, modelSel, modelHint);
        form.addView(fieldLabel("API Key — kosongkan bila sudah tersimpan"));
        form.addView(keyBox);
        refreshKeys.run();
        ScrollView sv = new ScrollView(this); sv.addView(form);
        new AlertDialog.Builder(this).setTitle("⚡ Aktifkan Balasan").setView(sv)
                .setPositiveButton("Simpan & Tes", (d, w) -> {
                    String prov = Logic.providerAt(providerSel[0]);
                    try {
                        e.put("provider", prov);
                        e.put("model", prov.equals("gabungan")
                                ? "otomatis"
                                : Logic.modelAt(prov, modelSel[0]));
                        if (modeOf(e).equals("off")) { e.put("mode", "standby"); e.put("active", true); }
                        if (!prov.equals("manual")) {
                            for (String keyProv : Logic.API_PROVIDERS) {
                                if (!prov.equals("gabungan")
                                        && !prov.equals(keyProv)) continue;
                                EditText field = keyFields.get(keyProv);
                                if (field != null)
                                    saveEmployeeApiKey(e, keyProv,
                                            field.getText().toString());
                            }
                        }
                    } catch (Exception ignored) {}
                    store.save();
                    if (prov.equals("manual")) {
                        clearApiError(e, "");
                        toast("Mode Relay Manual aktif"); renderTab(tab); return;
                    }
                    String status = apiStatusFor(e);
                    if (!status.equals("ready")) {
                        toast(apiStatusText(e)); renderTab(tab); return;
                    }
                    toast("Menguji koneksi API…");
                    exec.execute(() -> {
                        // Tes tiap provider yang punya key (gabungan:
                        // semua; tunggal: provider itu saja).
                        java.util.List<String> report = new ArrayList<>();
                        Exception lastError = null;
                        String[] toTest = prov.equals("gabungan")
                                ? Logic.API_PROVIDERS
                                : new String[]{prov};
                        for (String testProv : toTest) {
                            String key = apiKeyFor(e, testProv);
                            if (key.isEmpty()) {
                                report.add(Logic.providerDisplayName(testProv)
                                        + ": — belum ada key");
                                continue;
                            }
                            try {
                                String model = prov.equals("gabungan")
                                        ? Logic.defaultModel(testProv)
                                        : e.optString("model");
                                AiClient.Result r = AiClient.call(testProv,
                                        model, key, "Balas satu kata saja.",
                                        "Balas: siap",
                                        store.db.optBoolean("freeOnly", true),
                                        null, 96);
                                report.add(Logic.providerDisplayName(testProv)
                                        + ": ✅ " + r.modelUsed);
                            } catch (Exception ex) {
                                lastError = ex;
                                report.add(Logic.providerDisplayName(testProv)
                                        + ": ⚠️ " + ex.getMessage());
                            }
                        }
                        boolean anyOk = false;
                        for (String line : report)
                            if (line.contains("✅")) anyOk = true;
                        if (anyOk) clearApiError(e, prov.equals("gabungan")
                                ? "" : e.optString("model"));
                        else if (lastError != null) recordApiError(e, lastError);
                        final String message = String.join("\n", report);
                        runOnUiThread(() -> {
                            new AlertDialog.Builder(this)
                                    .setTitle("⚡ Tes API "
                                            + e.optString("name"))
                                    .setMessage(message)
                                    .setPositiveButton("Mengerti", null)
                                    .show();
                            renderTab(tab);
                        });
                    });
                })
                .setNegativeButton("Batal", null).show();
    }

    boolean isSeedEmployee(JSONObject e) {
        return e != null && Logic.isSeedEmployee(e.optString("id"),
                e.optString("name"), e.optString("role"),
                e.optString("linkedProfileId"), e.optBoolean("seed", false));
    }

    /** v2.9: seed bawaan tidak tampil di Beranda/Pegawai/Budget/pilihan
     *  anggota. Datanya tidak dihapus: konfigurasi API Muse Admin dan
     *  keanggotaan grup yang sudah Bran atur tetap bekerja. */
    boolean visibleEmployee(JSONObject e) {
        return e != null && Logic.employeeVisibleInLists(
                isSeedEmployee(e), e.optBoolean("userAdded", false));
    }
    void markMemberAddedByBran(JSONObject g, String key) throws Exception {
        JSONObject sources = g.optJSONObject("memberSources");
        if (sources == null) {
            sources = new JSONObject();
            g.put("memberSources", sources);
        }
        sources.put(key, "bran");
    }
    java.util.List<String> actualMemberKeys(JSONObject g) {
        java.util.List<String> out = new ArrayList<>();
        JSONArray members = g == null ? null : g.optJSONArray("members");
        if (members == null) return out;
        for (int i = 0; i < members.length(); i++) {
            String key = members.optString(i);
            if (out.contains(key)) continue;
            boolean exists = key.startsWith("emp:")
                    ? employeeById(Logic.memberId(key)) != null
                    : key.startsWith("profile:")
                    && profileById(Logic.memberId(key)) != null;
            if (exists) out.add(key);
        }
        return out;
    }

    void ensureGroups() {
        migrateEmployeeModels();
        try {
            JSONArray emps = store.arr("employees");
            for (int i = 0; i < emps.length(); i++) {
                JSONObject e = emps.optJSONObject(i);
                if (e != null && e.optString("id").isEmpty()) e.put("id", "emp_" + System.nanoTime() + "_" + i);
            }
            JSONArray profiles = store.arr("profiles");
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject pr = profiles.optJSONObject(i);
                if (pr != null && pr.optString("id").isEmpty()) pr.put("id", "profile_" + System.nanoTime() + "_" + i);
            }
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject pr = profiles.optJSONObject(i);
                if (pr != null) ensureLinkedEmployee(pr);
            }
            // Backup lama yang diimpor juga sekali dimigrasi: peran tim
            // seed manual dulu, kecuali Muse Admin yang sudah diatur Bran.
            if (!store.db.optBoolean("manualSeedRolesV26", false)) {
                for (int i = 0; i < emps.length(); i++) {
                    JSONObject e = emps.optJSONObject(i);
                    if (e == null || !isSeedEmployee(e)) continue;
                    e.put("seed", true);
                    if (!e.has("userAdded")) e.put("userAdded", false);
                    if (Logic.isManualDefaultRole(e.optString("role"))
                            && !"Muse".equals(e.optString("name"))) {
                        e.put("provider", "manual");
                        e.put("model", "");
                        e.remove("lastApiError");
                        e.remove("lastApiErrorAt");
                    }
                }
                store.db.put("manualSeedRolesV26", true);
            }
            JSONArray groups = store.arr("groups");
            if (groups.length() == 0) {
                JSONObject g = new JSONObject();
                g.put("id", "kantor-ai");
                String oldName = store.str("groupName");
                g.put("name", oldName.isEmpty() || oldName.equals("Kantor AI Bran") ? "Grup Kantor AI" : oldName);
                g.put("builtin", true);
                g.put("createdAt", System.currentTimeMillis());
                g.put("lastAt", System.currentTimeMillis());
                // Grup bawaan mulai kosong selain Bran pemilik. Anggota
                // hanya masuk lewat + Anggota pilihan Bran.
                g.put("members", new JSONArray());
                g.put("memberModes", new JSONObject());
                g.put("memberSources", new JSONObject());
                groups.put(g);
            }
            // Sekali saja bersihkan anggota seed dari Grup Kantor AI lama.
            // Data pegawai/akun tidak dihapus; bran Koordinator, pegawai
            // buatan Bran, akun tertaut, dan anggota berpenanda Bran tetap.
            if (!store.db.optBoolean("groupMembershipCleanupV26", false)) {
                for (int i = 0; i < groups.length(); i++) {
                    JSONObject g = groups.optJSONObject(i);
                    if (g == null || !(g.optBoolean("builtin", false)
                            || "kantor-ai".equals(g.optString("id")))) continue;
                    JSONArray oldMembers = g.optJSONArray("members");
                    JSONArray kept = new JSONArray();
                    JSONObject sources = g.optJSONObject("memberSources");
                    JSONObject modes = g.optJSONObject("memberModes");
                    if (oldMembers != null) {
                        for (int j = 0; j < oldMembers.length(); j++) {
                            String key = oldMembers.optString(j);
                            JSONObject emp = key.startsWith("emp:")
                                    ? employeeById(Logic.memberId(key)) : null;
                            boolean exists = emp != null
                                    || (key.startsWith("profile:")
                                    && profileById(Logic.memberId(key)) != null);
                            String source = sources == null ? "" : sources.optString(key);
                            if (Logic.shouldKeepBuiltinGroupMember(key, source, exists,
                                    isSeedEmployee(emp))) {
                                boolean duplicate = false;
                                for (int k = 0; k < kept.length(); k++)
                                    if (key.equals(kept.optString(k))) duplicate = true;
                                if (!duplicate) kept.put(key);
                            } else {
                                if (sources != null) sources.remove(key);
                                if (modes != null) modes.remove(key);
                            }
                        }
                    }
                    g.put("members", kept);
                    if (sources == null) g.put("memberSources", new JSONObject());
                    if (modes == null) g.put("memberModes", new JSONObject());
                }
                store.db.put("groupMembershipCleanupV26", true);
            }
            String fallback = groups.optJSONObject(0) == null ? "kantor-ai" : groups.optJSONObject(0).optString("id", "kantor-ai");
            JSONArray chat = store.arr("chat");
            for (int i = 0; i < chat.length(); i++) {
                JSONObject m = chat.optJSONObject(i);
                if (m != null && (m.optString("groupId").isEmpty() || groupById(m.optString("groupId")) == null))
                    m.put("groupId", fallback);
            }
            if (store.str("lastGroupId").isEmpty()) store.db.put("lastGroupId", fallback);
            store.save();
        } catch (Exception ignored) {}
    }

    JSONObject groupById(String id) {
        JSONArray groups = store.arr("groups");
        for (int i = 0; i < groups.length(); i++) {
            JSONObject g = groups.optJSONObject(i);
            if (g != null && g.optString("id").equals(id)) return g;
        }
        return null;
    }
    String firstGroupId() {
        JSONArray g = store.arr("groups");
        return g.length() > 0 && g.optJSONObject(0) != null ? g.optJSONObject(0).optString("id", "kantor-ai") : "kantor-ai";
    }
    JSONObject currentGroup() { return groupById(currentGroupId); }
    JSONArray sortedGroups() {
        JSONArray groups = store.arr("groups");
        java.util.List<JSONObject> list = new ArrayList<>();
        for (int i = 0; i < groups.length(); i++) if (groups.optJSONObject(i) != null) list.add(groups.optJSONObject(i));
        list.sort((a, b) -> Long.compare(b.optLong("lastAt", 0), a.optLong("lastAt", 0)));
        JSONArray out = new JSONArray();
        for (JSONObject g : list) out.put(g);
        return out;
    }
    boolean isMember(JSONObject g, String key) {
        JSONArray members = g.optJSONArray("members");
        if (members == null) return false;
        for (int i = 0; i < members.length(); i++) if (key.equals(members.optString(i))) return true;
        return false;
    }
    JSONObject employeeById(String id) {
        JSONArray emps = store.arr("employees");
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e != null && e.optString("id").equals(id)) return e;
        }
        return null;
    }
    JSONObject profileById(String id) {
        JSONArray profiles = store.arr("profiles");
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject p = profiles.optJSONObject(i);
            if (p != null && p.optString("id").equals(id)) return p;
        }
        return null;
    }
    String memberName(String key) {
        String id = Logic.memberId(key);
        JSONObject e = key.startsWith("emp:") ? employeeById(id) : null;
        if (e != null) return e.optString("name");
        JSONObject p = key.startsWith("profile:") ? profileById(id) : null;
        return p == null ? "Anggota" : p.optString("name");
    }
    String memberRole(String key) {
        String id = Logic.memberId(key);
        JSONObject e = key.startsWith("emp:") ? employeeById(id) : null;
        if (e != null) return e.optString("role");
        JSONObject p = key.startsWith("profile:") ? profileById(id) : null;
        return p == null ? "" : p.optString("service");
    }
    String memberMode(JSONObject g, String key) {
        JSONObject modes = g == null ? null : g.optJSONObject("memberModes");
        if (modes != null && !modes.optString(key).isEmpty())
            return Logic.normalizeMode(modes.optString(key), true);
        String id = Logic.memberId(key);
        JSONObject e = key.startsWith("emp:") ? employeeById(id) : null;
        if (e != null) return modeOf(e);
        JSONObject p = key.startsWith("profile:") ? profileById(id) : null;
        return p == null ? "standby" : modeOf(p);
    }
    String modeLabelValue(String mode) {
        if ("off".equals(mode)) return "⏸ Nonaktif";
        if ("active".equals(mode)) return "▶ Aktif";
        return "🌙 Siaga";
    }
    String groupPreview(JSONObject g) {
        JSONArray chat = store.arr("chat");
        for (int i = chat.length() - 1; i >= 0; i--) {
            JSONObject m = chat.optJSONObject(i);
            if (m != null && g.optString("id").equals(m.optString("groupId"))) {
                String text = Logic.parseChatFormat(
                        Logic.formatChatText(m.optString("text"))).text
                        .replace("\n", " ");
                if (text.length() > 70) text = text.substring(0, 70) + "…";
                return m.optString("who") + ": " + text;
            }
        }
        return "Belum ada pesan";
    }
    LinearLayout groupCard(JSONObject g) {
        LinearLayout c = card();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(avatarForGroup(g, true));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = tv(g.optString("name"), 18, DARK, true);
        name.setMaxLines(1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(name);
        TextView preview = tv(groupPreview(g), 13, MUTED, false);
        preview.setMaxLines(1);
        preview.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(preview);
        texts.addView(tv("👑 Bran  •  " + actualMemberKeys(g).size() + " anggota", 12, MUTED, false));
        head.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        c.addView(head);
        Button addMember = btn("+ Anggota", true);
        addMember.setOnClickListener(v -> {
            currentGroupId = g.optString("id");
            store.put("lastGroupId", currentGroupId);
            addMembersDialog(g);
        });
        c.addView(addMember);
        c.setOnClickListener(v -> openGroup(g.optString("id")));
        return c;
    }
    void openGroup(String id) {
        currentGroupId = id;
        store.put("lastGroupId", id);
        showTab("Grup");
    }
    void screenGroupList() {
        content.addView(screenTitle("💬 Chat"));
        Button create = bigBtn("+ Buat Grup");
        create.setOnClickListener(v -> createGroupDialog());
        content.addView(create);
        JSONArray groups = sortedGroups();
        for (int i = 0; i < groups.length(); i++) {
            JSONObject g = groups.optJSONObject(i);
            if (g != null) content.addView(groupCard(g));
        }
    }
    java.util.List<String[]> memberOptions(boolean onlyNotInGroup, JSONObject group) {
        java.util.List<String[]> out = new ArrayList<>();
        JSONArray emps = store.arr("employees");
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e == null || !visibleEmployee(e)) continue;
            String key = Logic.memberKey("emp", e.optString("id"));
            if (onlyNotInGroup && group != null && isMember(group, key)) continue;
            out.add(new String[]{key, "🤖 " + e.optString("name") + " • " + e.optString("role")});
        }
        JSONArray profiles = store.arr("profiles");
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject p = profiles.optJSONObject(i);
            if (p == null || employeeForProfile(p.optString("id")) != null) continue;
            String key = Logic.memberKey("profile", p.optString("id"));
            if (onlyNotInGroup && group != null && isMember(group, key)) continue;
            out.add(new String[]{key, serviceIcon(p.optString("service")) + " " + p.optString("name") + " • " + p.optString("service")});
        }
        return out;
    }
    void createGroupDialog() {
        EditText name = input("Nama grup", "", false, false);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 24, 48, 24);
        form.addView(name);
        new AlertDialog.Builder(this).setTitle("+ Buat Grup").setView(form)
                .setPositiveButton("Pilih Anggota", (d, w) -> {
                    String groupName = name.getText().toString().trim();
                    if (groupName.isEmpty()) { toast("Nama grup wajib diisi"); return; }
                    java.util.List<String[]> options = memberOptions(false, null);
                    String[] labels = new String[options.size()];
                    boolean[] checked = new boolean[options.size()];
                    for (int i = 0; i < options.size(); i++) {
                        labels[i] = options.get(i)[1];
                        checked[i] = Logic.initialGroupMemberChecked();
                    }
                    new AlertDialog.Builder(this).setTitle("Anggota Grup")
                            .setMultiChoiceItems(labels, checked, (dd, which, isChecked) -> checked[which] = isChecked)
                            .setPositiveButton("Buat Grup", (dd, ww) -> {
                                try {
                                    JSONObject g = new JSONObject();
                                    String id = "group_" + System.currentTimeMillis();
                                    g.put("id", id);
                                    g.put("name", groupName);
                                    g.put("builtin", false);
                                    g.put("createdAt", System.currentTimeMillis());
                                    g.put("lastAt", System.currentTimeMillis());
                                    JSONArray members = new JSONArray();
                                    for (int i = 0; i < options.size(); i++) if (checked[i]) members.put(options.get(i)[0]);
                                    g.put("members", members);
                                    g.put("memberModes", new JSONObject());
                                    g.put("memberSources", new JSONObject());
                                    for (int i = 0; i < members.length(); i++)
                                        markMemberAddedByBran(g, members.optString(i));
                                    store.arr("groups").put(g);
                                    store.save();
                                    openGroup(id);
                                    java.util.List<String> joined = new ArrayList<>();
                                    for (int i = 0; i < members.length(); i++) joined.add(members.optString(i));
                                    greetMembers(g, joined);
                                } catch (Exception e) { errorDialog("Buat grup", e); }
                            }).setNegativeButton("Batal", null).show();
                }).setNegativeButton("Batal", null).show();
    }
    void screenGroupInfo() {
        JSONObject g = currentGroup();
        if (g == null) { showTab("Chat"); return; }
        content.addView(screenTitle("👥 Info Grup"));
        LinearLayout head = card();
        head.addView(row(avatarForGroup(g, false), tv(g.optString("name") + "\n👑 Bran • Atasan/Pemilik", 19, DARK, true)));
        Button rename = btn("✏️ Edit Grup", false);
        rename.setOnClickListener(v -> editGroupDialog(g));
        Button add = btn("+ Anggota", true);
        add.setOnClickListener(v -> addMembersDialog(g));
        head.addView(row(rename, add));
        Button wallpaper = btn("🖼 Wallpaper Chat", false);
        wallpaper.setOnClickListener(v -> wallpaperDialog(g));
        head.addView(wallpaper);
        content.addView(head);

        java.util.List<String> members = actualMemberKeys(g);
        for (String key : members) {
            LinearLayout c = card();
            c.addView(row(avatarForMember(key, true),
                    tv(memberName(key) + "\n" + memberRole(key), 17, DARK, true)));
            JSONObject emp = employeeForMemberKey(key);
            if (emp != null)
                c.addView(tv("🧠 " + employeeSkillsCompactLabel(emp), 12, MUTED, false));
            String status = emp == null ? modeLabelValue(memberMode(g, key)) : homeStatus(emp);
            c.addView(pillFlow(pill(modeLabelValue(memberMode(g, key)) + " • " + status,
                    status.startsWith("🔑") ? PILL_AMBER_BG : PILL_GREEN_BG,
                    status.startsWith("🔑") ? AMBER_TEXT : GREEN),
                    linkedPill(emp != null ? linkedAccountLabel(emp)
                            : "🔗 Akun: " + memberName(key)
                                + " • " + memberRole(key))));
            if (emp != null && !apiStatusFor(emp).equals("ready")) {
                Button setup = btn(apiStatusFor(emp).equals("manual")
                        ? "⚡ Aktifkan Balasan API" : "🔑 Atur API", true);
                setup.setOnClickListener(v -> activateApiDialog(emp));
                c.addView(setup);
            }
            Button mode = btn("Mode", false);
            mode.setOnClickListener(v -> chooseMemberMode(g, key));
            Button remove = dangerBtn("Keluarkan");
            remove.setOnClickListener(v -> confirm("Keluarkan anggota?",
                    memberName(key) + " keluar dari grup ini. Data pegawai/akunnya tidak dihapus.", () -> {
                        JSONArray arr = g.optJSONArray("members");
                        if (arr != null) {
                            for (int i = arr.length() - 1; i >= 0; i--)
                                if (key.equals(arr.optString(i))) arr.remove(i);
                        }
                        JSONObject sources = g.optJSONObject("memberSources");
                        if (sources != null) sources.remove(key);
                        JSONObject modes = g.optJSONObject("memberModes");
                        if (modes != null) modes.remove(key);
                        store.save(); showTab("GrupInfo");
                    }));
            c.addView(row(mode, remove));
            content.addView(c);
        }
        Button delete = dangerBtn("🗑 Hapus Grup");
        delete.setOnClickListener(v -> confirm("Hapus grup ini?",
                "Grup, riwayat chat, dan media grup ini dihapus dari aplikasi.", () -> {
                    deleteGroup(g);
                    showTab("Chat");
                }));
        content.addView(delete);
    }
    /** Latar chat grup: warna/gradasi/pola/foto, teks tetap terbaca. */
    android.graphics.drawable.Drawable wallpaperDrawable(JSONObject g) {
        String id = Logic.normalizeWallpaper(
                g == null ? "default" : g.optString("wallpaper"));
        if (id.equals("foto") && g != null
                && !g.optString("wallpaperPhotoB64").isEmpty()) {
            try {
                byte[] bytes = android.util.Base64.decode(
                        g.optString("wallpaperPhotoB64"),
                        android.util.Base64.NO_WRAP);
                Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bmp != null) {
                    android.graphics.drawable.BitmapDrawable photo =
                            new android.graphics.drawable.BitmapDrawable(
                                    getResources(), bmp);
                    photo.setGravity(Gravity.FILL);
                    // Lapisan putih tembus pandang agar gelembung/teks terbaca.
                    android.graphics.drawable.ColorDrawable veil =
                            new android.graphics.drawable.ColorDrawable(darkTheme
                                    ? Color.argb(165, 11, 18, 32)
                                    : Color.argb(140, 255, 255, 255));
                    return new android.graphics.drawable.LayerDrawable(
                            new android.graphics.drawable.Drawable[]{photo, veil});
                }
            } catch (Throwable ignored) {}
        }
        int base = darkTheme && id.equals("default") ? BG
                : Logic.wallpaperColor(id);
        if (id.startsWith("gradasi")) {
            int end = id.equals("gradasi_biru") ? PILL_BLUE_BG
                    : id.equals("gradasi_ungu") ? PILL_PURPLE_BG
                    : Color.rgb(255, 237, 213);
            int start = id.equals("gradasi_biru") ? Color.rgb(147, 197, 253)
                    : id.equals("gradasi_ungu") ? Color.rgb(196, 181, 253)
                    : Color.rgb(253, 186, 116);
            return new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{start, end});
        }
        if (id.startsWith("pola")) {
            int tile = dp(36);
            Bitmap bmp = Bitmap.createBitmap(tile, tile, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(bmp);
            canvas.drawColor(base);
            android.graphics.Paint paint = new android.graphics.Paint(
                    android.graphics.Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.argb(70, 22, 119, 232));
            if (id.equals("pola_titik")) {
                canvas.drawCircle(tile / 4f, tile / 4f, dp(3), paint);
                canvas.drawCircle(3 * tile / 4f, 3 * tile / 4f, dp(3), paint);
            } else {
                paint.setStrokeWidth(dp(2));
                canvas.drawLine(0, tile, tile, 0, paint);
            }
            android.graphics.drawable.BitmapDrawable pattern =
                    new android.graphics.drawable.BitmapDrawable(getResources(), bmp);
            pattern.setTileModeXY(android.graphics.Shader.TileMode.REPEAT,
                    android.graphics.Shader.TileMode.REPEAT);
            return pattern;
        }
        return new android.graphics.drawable.ColorDrawable(base);
    }

    void applyGroupWallpaper(JSONObject g) {
        if (content != null) content.setBackground(wallpaperDrawable(g));
    }

    /** Pilihan wallpaper ketuk + foto galeri + reset bawaan. */
    void wallpaperDialog(JSONObject g) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);
        form.addView(tv("Wallpaper hanya untuk grup " + g.optString("name")
                + ". Gelembung chat tetap terang agar teks terbaca.",
                13, MUTED, false));
        int[] sel = {Logic.wallpaperIndex(g.optString("wallpaper"))};
        AlertDialog[] dialogHolder = new AlertDialog[1];
        form.addView(chipChoice(Logic.WALLPAPER_LABELS, sel, 3, i -> {
            String id = Logic.WALLPAPER_IDS[i];
            if (id.equals("foto")) {
                pendingWallpaperGroupId = g.optString("id");
                try {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("image/*");
                    startActivityForResult(intent, 58);
                } catch (Exception e) {
                    toast("Pemilih foto tidak tersedia: " + e.getMessage());
                }
                return;
            }
            try { g.put("wallpaper", id); } catch (Exception ignored) {}
            store.save();
            toast("🖼 Wallpaper: " + Logic.WALLPAPER_LABELS[i]);
            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
            showTab("GrupInfo");
        }));
        Button reset = btn("↩️ Reset Bawaan", false);
        reset.setOnClickListener(v -> {
            try {
                g.put("wallpaper", "default");
                g.put("wallpaperPhotoB64", "");
            } catch (Exception ignored) {}
            store.save();
            toast("Wallpaper kembali bawaan");
            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
            showTab("GrupInfo");
        });
        form.addView(reset);
        ScrollView sv = new ScrollView(this);
        sv.addView(form);
        dialogHolder[0] = new AlertDialog.Builder(this)
                .setTitle("🖼 Wallpaper Chat")
                .setView(sv)
                .setNegativeButton("Tutup", null)
                .show();
    }

    /** Edit nama + foto/avatar grup; tersimpan dan tampil di header/daftar. */
    void editGroupDialog(JSONObject g) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);
        EditText name = input("Nama grup", g.optString("name"), false, false);
        form.addView(fieldLabel("Nama grup"));
        form.addView(name);
        String[] emojiSel = {Logic.normalizeAvatarEmoji(
                g.optString("avatarEmoji"), "👥")};
        int[] colorSel = {Logic.avatarColorIndex(
                (int) g.optLong("avatarColor", Logic.AVATAR_COLORS[0]))};
        String[] photoSel = {g.optString("avatarPhotoB64")};
        form.addView(avatarEditor(g, "👥", emojiSel, colorSel, photoSel));
        ScrollView sv = new ScrollView(this);
        sv.addView(form);
        new AlertDialog.Builder(this)
                .setTitle("✏️ Edit Grup")
                .setView(sv)
                .setPositiveButton("Simpan", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) {
                        toast("Nama grup wajib diisi");
                        return;
                    }
                    try {
                        g.put("name", name.getText().toString().trim());
                        g.put("avatarEmoji", emojiSel[0]);
                        g.put("avatarColor", Logic.avatarColorAt(colorSel[0]));
                        g.put("avatarPhotoB64", photoSel[0]);
                    } catch (Exception ignored) {}
                    store.save();
                    toast("✅ Grup tersimpan");
                    showTab("GrupInfo");
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    void deleteGroup(JSONObject g) {
        String id = g.optString("id");
        JSONArray chat = store.arr("chat");
        for (int i = chat.length() - 1; i >= 0; i--) {
            JSONObject m = chat.optJSONObject(i);
            if (m != null && id.equals(m.optString("groupId"))) {
                for (JSONObject att : messageAttachments(m))
                    if (!att.optString("mediaId").isEmpty())
                        store.deleteMedia(att.optString("mediaId"));
                chat.remove(i);
            }
        }
        JSONArray groups = store.arr("groups");
        for (int i = groups.length() - 1; i >= 0; i--) {
            JSONObject x = groups.optJSONObject(i);
            if (x != null && id.equals(x.optString("id"))) groups.remove(i);
        }
        if (groups.length() == 0) ensureGroups();
        currentGroupId = firstGroupId();
        store.put("lastGroupId", currentGroupId);
        store.save();
    }
    void addMembersDialog(JSONObject g) {
        java.util.List<String[]> options = memberOptions(true, g);
        if (options.isEmpty()) { toast("Semua akun/pegawai sudah jadi anggota"); return; }
        String[] labels = new String[options.size()];
        boolean[] checked = new boolean[options.size()];
        for (int i = 0; i < options.size(); i++) labels[i] = options.get(i)[1];
        new AlertDialog.Builder(this).setTitle("+ Anggota")
                .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("Tambahkan", (d, w) -> {
                    java.util.List<String> joined = new ArrayList<>();
                    try {
                        JSONArray members = g.optJSONArray("members");
                        if (members == null) { members = new JSONArray(); g.put("members", members); }
                        for (int i = 0; i < options.size(); i++)
                            if (checked[i] && !isMember(g, options.get(i)[0])) {
                                members.put(options.get(i)[0]);
                                markMemberAddedByBran(g, options.get(i)[0]);
                                joined.add(options.get(i)[0]);
                            }
                        g.put("lastAt", System.currentTimeMillis());
                    } catch (Exception ignored) {}
                    store.save();
                    currentGroupId = g.optString("id");
                    store.put("lastGroupId", currentGroupId);
                    showTab("Grup");
                    if (joined.isEmpty()) toast("Pilih anggota dulu");
                    else greetMembers(g, joined);
                }).setNegativeButton("Batal", null).show();
    }
    void chooseMemberMode(JSONObject g, String key) {
        String[] labels = {"⏸ Nonaktif", "🌙 Siaga hemat", "▶ Aktif"};
        String[] values = {"off", "standby", "active"};
        new AlertDialog.Builder(this).setTitle("Mode " + memberName(key))
                .setItems(labels, (d, which) -> {
                    try {
                        JSONObject modes = g.optJSONObject("memberModes");
                        if (modes == null) { modes = new JSONObject(); g.put("memberModes", modes); }
                        modes.put(key, values[which]);
                    } catch (Exception ignored) {}
                    store.save(); toast(memberName(key) + ": " + labels[which]); showTab("GrupInfo");
                }).show();
    }
    String timeLabel(long at) {
        return new java.text.SimpleDateFormat("HH.mm", java.util.Locale.getDefault())
                .format(new java.util.Date(at));
    }
    String apiKeyFor(String provider) {
        JSONObject apiKeys = store.db.optJSONObject("apiKeys");
        return apiKeys == null ? "" : apiKeys.optString(provider, "");
    }
    /**
     * API key per pegawai (tersimpan di database terenkripsi yang sama),
     * fallback key global lama agar konfigurasi v3.5 tetap jalan.
     * Satu pegawai gabungan bisa menyimpan Groq+Gemini+OpenRouter sekaligus.
     */
    String apiKeyFor(JSONObject e, String provider) {
        if (e != null) {
            JSONObject own = e.optJSONObject("apiKeys");
            if (own != null && !own.optString(provider, "").trim().isEmpty())
                return own.optString(provider, "").trim();
        }
        return apiKeyFor(provider);
    }
    void saveEmployeeApiKey(JSONObject e, String provider, String key) {
        if (e == null || key == null || key.trim().isEmpty()) return;
        try {
            JSONObject own = e.optJSONObject("apiKeys");
            if (own == null) own = new JSONObject();
            own.put(provider, key.trim());
            e.put("apiKeys", own);
        } catch (Exception ignored) {}
    }
    boolean hasAnyApiKey(JSONObject e) {
        for (String prov : Logic.API_PROVIDERS)
            if (!apiKeyFor(e, prov).isEmpty()) return true;
        return false;
    }
    String apiStatusFor(JSONObject e) {
        String provider = Logic.normalizeProvider(
                e.optString("provider", "manual"));
        if (provider.equals("gabungan"))
            return Logic.apiStatus(provider, "otomatis",
                    hasAnyApiKey(e) ? "ada" : "",
                    store.db.optBoolean("freeOnly", true));
        return Logic.apiStatus(provider, e.optString("model"),
                apiKeyFor(e, provider),
                store.db.optBoolean("freeOnly", true));
    }
    /** Token tercatat per provider agar Budget jelas siapa memakai apa. */
    void recordProviderTokens(JSONObject e, String provider,
                              long tokIn, long tokOut) {
        if (e == null || provider == null || provider.isEmpty()) return;
        try {
            JSONObject all = e.optJSONObject("providerTokens");
            if (all == null) all = new JSONObject();
            JSONObject one = all.optJSONObject(provider);
            if (one == null) one = new JSONObject();
            one.put("tokIn", one.optLong("tokIn", 0) + tokIn);
            one.put("tokOut", one.optLong("tokOut", 0) + tokOut);
            one.put("calls", one.optLong("calls", 0) + 1);
            all.put(provider, one);
            e.put("providerTokens", all);
            e.put("lastProviderUsed", provider);
        } catch (Exception ignored) {}
    }
    String providerTokensLabel(JSONObject e) {
        if (e == null) return "";
        JSONObject all = e.optJSONObject("providerTokens");
        if (all == null) return "";
        java.util.List<String> parts = new ArrayList<>();
        for (String prov : Logic.API_PROVIDERS) {
            JSONObject one = all.optJSONObject(prov);
            if (one == null) continue;
            long total = one.optLong("tokIn", 0) + one.optLong("tokOut", 0);
            if (total > 0) parts.add(Logic.providerDisplayName(prov) + " "
                    + Logic.formatTokenCount(total) + " token");
        }
        return parts.isEmpty() ? ""
                : "Token per provider: " + String.join(" • ", parts);
    }
    /**
     * Panggil AI pegawai: mode gabungan routing otomatis + fallback
     * provider lain bila error/kosong, tanpa spam. Provider tunggal
     * tetap seperti sebelumnya. Media nyata hanya dikirim ke provider
     * multimodal; Groq teks diberi tahu jujur hanya label.
     */
    AiClient.Result callEmployeeAi(JSONObject e, String system, String prompt,
                                  java.util.List<AiClient.MediaPart> media,
                                  boolean heavyTask, int maxTokens)
            throws Exception {
        String provider = Logic.normalizeProvider(
                e.optString("provider", "manual"));
        boolean freeOnly = store.db.optBoolean("freeOnly", true);
        boolean hasMedia = media != null && !media.isEmpty();
        if (!provider.equals("gabungan")) {
            String note = hasMedia && provider.equals("groq")
                    ? "\nLampiran hanya label untukmu (model teks): jangan "
                            + "mengarang isi gambar/video/audio/file."
                    : hasMedia
                    ? "\nLampiran dikirim nyata kepadamu: lihat/dengar/baca "
                            + "isinya dan jawab berdasarkan isi itu."
                    : "";
            return AiClient.call(provider, e.optString("model"),
                    apiKeyFor(e, provider), system + note, prompt,
                    freeOnly, media, maxTokens);
        }
        java.util.List<String> order = Logic.combinedProviderOrder(
                hasMedia, heavyTask,
                !apiKeyFor(e, "groq").isEmpty(),
                !apiKeyFor(e, "gemini").isEmpty(),
                !apiKeyFor(e, "openrouter").isEmpty());
        if (order.isEmpty())
            throw new Exception("API key gabungan belum diisi. Isi minimal "
                    + "satu key Groq/Gemini/OpenRouter di Edit Pegawai.");
        Exception last = null;
        for (String prov : order) {
            boolean vision = hasMedia && !prov.equals("groq");
            String note = hasMedia && prov.equals("groq")
                    ? "\nLampiran hanya label untukmu (model teks): jangan "
                            + "mengarang isi gambar/video/audio/file. Jujur "
                            + "bilang belum bisa melihatnya."
                    : vision
                    ? "\nLampiran dikirim nyata kepadamu: lihat/dengar/baca "
                            + "isinya dan jawab berdasarkan isi itu, sebut "
                            + "labelnya (Foto 1, Video 1, dst) bila perlu."
                    : "";
            try {
                return AiClient.call(prov, Logic.defaultModel(prov),
                        apiKeyFor(e, prov), system + note, prompt,
                        freeOnly, vision ? media : null, maxTokens);
            } catch (Exception ex) {
                last = ex;
                // Fallback provider lain; error terakhir saja yang tampil.
            }
        }
        throw last == null ? new Exception("Semua provider gabungan gagal.")
                : last;
    }
    String apiStatusText(JSONObject e) {
        switch (apiStatusFor(e)) {
            case "missing_key": return "⚠️ " + e.optString("name") + " belum bisa menyapa otomatis: API key "
                    + e.optString("provider") + " belum diisi.";
            case "missing_model": return "⚠️ " + e.optString("name") + " belum bisa menyapa otomatis: model belum diisi.";
            case "paid_model": return "⚠️ " + e.optString("name") + " memakai model berbayar, mode Hanya gratis menolaknya.";
            case "invalid_provider": return "⚠️ Provider " + e.optString("name") + " tidak dikenal.";
            default: return "";
        }
    }
    boolean groupNeedsApiSetup(JSONObject g) {
        JSONArray keys = g == null ? null : g.optJSONArray("members");
        if (keys == null) return false;
        for (int i = 0; i < keys.length(); i++) {
            String key = keys.optString(i);
            if (!key.startsWith("emp:") || memberMode(g, key).equals("off")) continue;
            JSONObject e = employeeById(Logic.memberId(key));
            if (e != null) {
                String status = apiStatusFor(e);
                if (!status.equals("ready") && !status.equals("manual")) return true;
            }
        }
        return false;
    }
    void greetMembers(JSONObject g, java.util.List<String> joined) {
        if (g == null || joined == null || joined.isEmpty()) return;
        currentGroupId = g.optString("id");
        java.util.Set<String> greeted = new java.util.HashSet<>();
        for (String key : joined) {
            if (key == null || !greeted.add(key)) continue;
            String name = memberName(key);
            addChat("Sistem", "GRUP", Logic.joinMessage(name), 0, 0, false);
            if (memberMode(g, key).equals("off")) continue;
            // Sapaan emoji/stiker otomatis dari anggota itu sendiri,
            // tepat sekali per masuk grup dan tanpa memakai token API.
            // Tes Sapa manual hanya ada di titik tiga kanan atas.
            JSONObject e = key.startsWith("emp:")
                    ? employeeById(Logic.memberId(key)) : null;
            if (e != null) {
                addChatAi(e, Logic.joinGreetingText(name), 0, 0, false);
            } else {
                addChat(name, memberRole(key), Logic.joinGreetingText(name),
                        0, 0, false, "ai", Logic.memberId(key));
            }
        }
        showTab("Grup");
    }
    void testGreeting(JSONObject g) {
        if (g == null) return;
        currentGroupId = g.optString("id");
        java.util.List<JSONObject> ready = new ArrayList<>();
        JSONArray keys = g.optJSONArray("members");
        if (keys != null) for (int i = 0; i < keys.length(); i++) {
            String key = keys.optString(i);
            JSONObject e = employeeForMemberKey(key);
            if (e == null) continue;
            if (memberMode(g, key).equals("off")) continue;
            if (apiStatusFor(e).equals("ready") && !ready.contains(e)) ready.add(e);
            // Manual/perlu API: tanpa gelembung spam, kartu tindakan di grup yang menangani.
        }
        showTab("Grup");
        if (!ready.isEmpty()) runGreetings(g, ready);
        else toast("Belum ada AI yang bisa menyapa otomatis. Pakai kartu Aktifkan Balasan / Relay Manual di grup.");
    }
    void runGreetings(JSONObject g, java.util.List<JSONObject> ready) {
        String groupId = g.optString("id");
        if (!teamRunning.compareAndSet(false, true)) {
            toast("🤖 AI mengetik… Tes Sapa menunggu putaran selesai.");
            showTab("Grup");
            return;
        }
        stopRun.set(false);
        showTab("Grup");
        exec.execute(() -> {
            try {
                for (JSONObject e : ready) {
                    if (stopRun.get()) break;
                    if (Logic.apiHeldByPercent(empTokens(e),
                            e.optLong("limit", 20000), usagePercentOf(e))) {
                        currentGroupId = groupId;
                        addChat("Sistem", "BUDGET", e.optString("name")
                                + " ditahan di batas " + usagePercentOf(e)
                                + "% agar cadangan token tidak habis.", 0, 0, false);
                        continue;
                    }
                    String prompt = Logic.greetingPrompt(e.optString("name"), g.optString("name"));
                    try {
                        AiClient.Result r = callEmployeeAi(e,
                                "Kamu " + e.optString("name") + " ("
                                        + e.optString("role")
                                        + "). Balas singkat maksimal 2 kalimat, natural.",
                                prompt, null, false, 160);
                        long tokIn = r.usageExact ? r.tokIn : AiClient.estimateTokens(prompt);
                        long tokOut = r.usageExact ? r.tokOut : AiClient.estimateTokens(r.text);
                        e.put("tokIn", e.optLong("tokIn", 0) + tokIn);
                        e.put("tokOut", e.optLong("tokOut", 0) + tokOut);
                        e.put("usageExact", r.usageExact);
                        e.put("tokenUpdatedAt", System.currentTimeMillis());
                        e.put("usageExact", r.usageExact);
                    e.put("tokenUpdatedAt", System.currentTimeMillis());
                    if (!r.usageExact) e.put("estimated", true);
                        recordProviderTokens(e, r.providerUsed, tokIn, tokOut);
                        clearApiError(e, r.modelUsed);
                        currentGroupId = groupId;
                        JSONObject greetMsg = addChatAi(e, r.text, tokIn,
                                tokOut, !r.usageExact);
                        if (greetMsg != null && !r.providerUsed.isEmpty()) {
                            greetMsg.put("providerUsed", r.providerUsed);
                            store.save();
                        }
                    } catch (Exception ex) {
                        // Satu kartu status di grup, bukan gelembung error berulang.
                        recordApiError(e, ex);
                        runOnUiThread(() -> toast("⚠️ Sapaan " + e.optString("name")
                                + " gagal. Lihat kartu error di grup."));
                        if (ex.getMessage() != null && ex.getMessage().contains("429")) break;
                    }
                    runOnUiThread(() -> { if (tab.equals("Grup") && groupId.equals(currentGroupId)) showTab("Grup"); });
                }
            } finally {
                teamRunning.set(false);
                String pending = pendingTeamGroupId.getAndSet("");
                runOnUiThread(() -> {
                    if (tab.equals("Grup") && groupId.equals(currentGroupId)) showTab("Grup");
                    if (pending != null && !pending.isEmpty() && !stopRun.get())
                        runTeamForGroup(pending);
                });
            }
        });
    }
    void groupMenu(JSONObject g) {
        // Tambah Anggota dan Tes Sapa hanya di titik tiga kanan atas,
        // tidak lagi sebagai tombol di badan chat.
        String[][] items = {
                {"👥", "Info Grup", "#1677E8", "#EFF6FF"},
                {"➕", "Tambah Anggota", "#16A34A", "#F0FDF4"},
                {"👋", "Tes Sapa", "#7C3AED", "#F5F3FF"},
                {"🗑️", "Hapus Grup", "#DC2626", "#FEF2F2"}
        };
        showStyledMenu(g.optString("name"), items, which -> {
            if (which == 0) showTab("GrupInfo");
            else if (which == 1) addMembersDialog(g);
            else if (which == 2) testGreeting(g);
            else confirm("Hapus grup ini?",
                    "Grup, riwayat chat, dan media grup ini dihapus dari aplikasi. "
                            + "Data pegawai/akun tidak ikut terhapus.", () -> {
                        deleteGroup(g);
                        showTab("Chat");
                    });
        });
    }
    void openCamera() {
        try {
            Intent i = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(i, 54);
        } catch (Exception e) { toast("Kamera tidak tersedia: " + e.getMessage()); }
    }
    String groupStatusText(JSONObject g) {
        if (teamRunning.get()) return "AI mengetik…";
        java.util.List<String> members = actualMemberKeys(g);
        java.util.List<String> names = new ArrayList<>();
        for (String key : members) {
            if (names.size() >= 2) break;
            names.add(memberName(key));
        }
        String joined = String.join(", ", names);
        if (teamRunning.get() && !typingName.isEmpty())
            return typingName + " mengetik…";
        return "👑 Bran" + (joined.isEmpty() ? "" : " • " + joined)
                + (members.size() > 2 ? " +" + (members.size() - 2) : "");
    }
    void screenChat() {
        JSONObject g = currentGroup();
        if (g == null) { screenGroupList(); return; }
        applyGroupWallpaper(g);
        // Header ruang grup ada di header utama aplikasi: nama grup +
        // anggota + titik tiga saja (lihat updateHeader); kamera di composer bawah.
        // + Anggota dan Tes Sapa ada di titik tiga kanan atas;
        // badan chat langsung berisi pesan.

        // Langkah 3 relay: setelah kembali dari WebView akun, kolom tempel
        // jawaban langsung tampil di atas grup.
        if (!pendingRelayName.isEmpty()) {
            LinearLayout relayCard = card();
            relayCard.setBackground(softRound(PILL_GREEN_BG, 20,
                    BORDER_SOFT));
            relayCard.addView(tv("3️⃣ Tempel Jawaban " + pendingRelayName, 16, DARK, true));
            relayCard.addView(tv("Tempel jawaban dari akun " + pendingRelayName
                    + " di sini, lalu ketuk Kirim ke Grup. Jawaban tampil sebagai "
                    + pendingRelayName + " dan terbaca anggota lain, termasuk Admin Muse.",
                    12, MUTED, false));
            EditText answer = input("Tempel jawaban di sini…", "", false, true);
            relayCard.addView(answer);
            Button sendRelay = btn("➤ Kirim ke Grup", true);
            sendRelay.setOnClickListener(v -> submitRelayAnswer(pendingRelayName,
                    answer.getText().toString()));
            Button cancelRelay = btn("Batal", false);
            cancelRelay.setOnClickListener(v -> {
                pendingRelayName = ""; pendingRelayPrompt = ""; showTab("Grup");
            });
            relayCard.addView(row(sendRelay, cancelRelay));
            content.addView(relayCard);
        }

        // Satu kartu tindakan ringkas bila tidak ada AI yang bisa balas
        // otomatis. Bukan gelembung kuning per anggota per pesan.
        JSONArray memberKeys = g.optJSONArray("members");
        java.util.List<JSONObject> notReady = new ArrayList<>();
        java.util.List<JSONObject> modelErrors = new ArrayList<>();
        boolean anyReady = false;
        if (memberKeys != null) for (int i = 0; i < memberKeys.length(); i++) {
            String key = memberKeys.optString(i);
            JSONObject e = employeeForMemberKey(key);
            if (e == null || memberMode(g, key).equals("off")) continue;
            if (apiStatusFor(e).equals("ready")) anyReady = true;
            else if (!notReady.contains(e)) notReady.add(e);
            if (!e.optString("lastApiError").isEmpty() && !modelErrors.contains(e))
                modelErrors.add(e);
        }
        if (!modelErrors.isEmpty()) {
            LinearLayout errorCard = card();
            errorCard.setBackground(softRound(PILL_RED_BG, 20,
                    BORDER_SOFT));
            StringBuilder names = new StringBuilder();
            for (JSONObject e : modelErrors) {
                if (names.length() > 0) names.append(", ");
                names.append(e.optString("name"));
            }
            errorCard.addView(tv("⚠️ AI belum bisa membalas: " + names, 15, DARK, true));
            errorCard.addView(tv(modelErrors.get(0).optString("lastApiError")
                    + "\nError yang sama tidak diulang sebagai gelembung chat.",
                    12, MUTED, false));
            Button fix = btn("🛠 Perbaiki Model", true);
            fix.setOnClickListener(v -> {
                if (modelErrors.size() == 1) { activateApiDialog(modelErrors.get(0)); return; }
                String[] labels = new String[modelErrors.size()];
                for (int i = 0; i < modelErrors.size(); i++)
                    labels[i] = modelErrors.get(i).optString("name");
                new AlertDialog.Builder(this).setTitle("Perbaiki Model siapa?")
                        .setItems(labels, (d, which) -> activateApiDialog(modelErrors.get(which)))
                        .show();
            });
            Button retry = btn("↻ Coba Balas Lagi", false);
            retry.setOnClickListener(v -> runTeamForGroup(g.optString("id")));
            errorCard.addView(row(fix, retry));
            content.addView(errorCard);
        }
        if (!anyReady && !notReady.isEmpty()) {
            LinearLayout setupCard = card();
            setupCard.setBackground(softRound(PILL_AMBER_BG, 20,
                    BORDER_SOFT));
            StringBuilder names = new StringBuilder();
            for (JSONObject e : notReady) {
                if (names.length() > 0) names.append(", ");
                names.append(e.optString("name"));
            }
            setupCard.addView(tv("👋 " + names + " belum bisa membalas otomatis "
                    + "(akun manual/WebView atau API belum diatur).", 14, DARK, true));
            setupCard.addView(tv("Akun Muse biasa tidak bisa mengetik sendiri di grup. "
                    + "Balasan otomatis perlu ⚡ Aktifkan Balasan API. "
                    + "Tanpa API, pakai Relay Manual 3 langkah: 1️⃣ Salin Pesan → "
                    + "2️⃣ Buka Akun Muse → 3️⃣ Tempel Jawaban ke Grup. "
                    + "Admin Muse dan Muse 1 tetap terhubung lewat riwayat grup ini.",
                    12, MUTED, false));
            Button activate = btn("⚡ Aktifkan Balasan API", true);
            activate.setOnClickListener(v -> {
                if (notReady.size() == 1) { activateApiDialog(notReady.get(0)); return; }
                String[] labels = new String[notReady.size()];
                for (int i = 0; i < notReady.size(); i++)
                    labels[i] = notReady.get(i).optString("name");
                new AlertDialog.Builder(this).setTitle("Aktifkan Balasan untuk siapa?")
                        .setItems(labels, (d, which) -> activateApiDialog(notReady.get(which)))
                        .show();
            });
            Button relay = btn("👋 Relay Manual", false);
            relay.setOnClickListener(v -> manualPrompt());
            setupCard.addView(row(activate, relay));
            content.addView(setupCard);
        }

        if (!anyReady && notReady.isEmpty() && modelErrors.isEmpty()) {
            LinearLayout statusCard = card();
            statusCard.setBackground(softRound(PILL_AMBER_BG, 20, BORDER_SOFT));
            boolean hasMembers = memberKeys != null && memberKeys.length() > 0;
            statusCard.addView(tv(hasMembers
                    ? "⏸ AI di grup ini sedang Nonaktif, jadi pesan Bran belum dibalas otomatis."
                    : "👥 Grup ini belum punya anggota AI, jadi belum ada yang membalas pesan Bran.",
                    14, DARK, true));
            statusCard.addView(tv(hasMembers
                    ? "Buka Info Grup, ubah mode anggota jadi 🌙 Siaga hemat atau ▶ Aktif, dan pastikan Balasan API sudah aktif."
                    : "Ketuk titik tiga kanan atas, pilih Tambah Anggota, lalu pilih akun/pegawai yang sudah Bran buat.",
                    12, MUTED, false));
            Button action = btn("👥 Info Grup", true);
            action.setOnClickListener(v -> showTab("GrupInfo"));
            statusCard.addView(action);
            content.addView(statusCard);
        }

        java.util.List<JSONObject> messages = new ArrayList<>();
        java.util.Set<String> seenNotices = new java.util.HashSet<>();
        JSONArray chat = store.arr("chat");
        for (int i = 0; i < chat.length(); i++) {
            JSONObject m = chat.optJSONObject(i);
            if (m == null || !g.optString("id").equals(m.optString("groupId"))) continue;
            // Sembunyikan spam MANUAL/API lama: cukup pemberitahuan pertama
            // per anggota yang tampil, sisanya tidak dirender.
            if (!Logic.shouldKeepMessage(seenNotices, m.optString("who"),
                    m.optString("role"), m.optString("text"))) continue;
            messages.add(m);
        }
        if (messages.isEmpty()) {
            LinearLayout c = card(); c.addView(tv("Belum ada pesan. Sapa grup ini 👋", 14, MUTED, false)); content.addView(c);
        }
        int start = Math.max(0, messages.size() - 100);
        for (int i = start; i < messages.size(); i++) content.addView(messageBubble(messages.get(i)));
        if (teamRunning.get()) {
            LinearLayout typing = new LinearLayout(this);
            typing.setOrientation(LinearLayout.HORIZONTAL);
            typing.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            typing.addView(smallAvatar("🤖", PURPLE));
            TextView typingText = tv((typingName.isEmpty() ? "AI" : typingName) + " mengetik…", 13, GREEN, true);
            typingText.setBackground(softRound(SURFACE_SOFT, 999, BORDER_SOFT));
            typingText.setPadding(dp(12), dp(7), dp(12), dp(7));
            typing.addView(typingText);
            content.addView(typing);
        }
        buildChatComposer(g);
        if (contentScroll != null) contentScroll.post(() ->
                contentScroll.fullScroll(View.FOCUS_DOWN));
    }
    void buildChatComposer(JSONObject g) {
        if (chatComposerBar == null) return;
        chatComposerBar.removeAllViews();
        chatComposerBar.setVisibility(View.VISIBLE);
        if (voiceRecorder != null) {
            LinearLayout rec = new LinearLayout(this);
            rec.setOrientation(LinearLayout.HORIZONTAL);
            rec.setGravity(Gravity.CENTER_VERTICAL);
            TextView label = tv("🎙 Merekam voice…", 15, RED, true);
            rec.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            Button cancel = dangerBtn("✕ Batal");
            cancel.setOnClickListener(v -> cancelVoice());
            Button sendVoice = btn("➤ Kirim", true);
            sendVoice.setOnClickListener(v -> finishVoice());
            rec.addView(cancel); rec.addView(sendVoice);
            chatComposerBar.addView(rec);
            return;
        }
        boolean hasDraft = !pendingMediaDraft.isEmpty()
                && g.optString("id").equals(pendingMediaGroupId);
        if (hasDraft) chatComposerBar.addView(mediaDraftPreview(g));
        LinearLayout mentionPanel = new LinearLayout(this);
        mentionPanel.setOrientation(LinearLayout.VERTICAL);
        mentionPanel.setVisibility(View.GONE);
        chatComposerBar.addView(mentionPanel);
        if (pendingReply != null && g.optString("id").equals(pendingReplyGroupId)) {
            LinearLayout quote = new LinearLayout(this);
            quote.setOrientation(LinearLayout.HORIZONTAL);
            quote.setGravity(Gravity.CENTER_VERTICAL);
            quote.setBackground(softRound(PILL_PURPLE_BG, 16, BORDER_SOFT));
            quote.setPadding(dp(12), dp(7), dp(6), dp(7));
            TextView quoteText = tv(Logic.replyQuoteText(
                    currentNameForSender(pendingReply.optString("senderId"),
                            pendingReply.optString("who")),
                    pendingReply.optString("text")),
                    12, DARK, true);
            quoteText.setMaxLines(2);
            quoteText.setEllipsize(android.text.TextUtils.TruncateAt.END);
            quote.addView(quoteText, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            Button cancelReply = iconBtn("✕", "Batal membalas");
            cancelReply.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
            cancelReply.setOnClickListener(v -> {
                pendingReply = null;
                pendingReplyGroupId = "";
                showTab("Grup");
            });
            quote.addView(cancelReply);
            LinearLayout.LayoutParams quoteLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            quoteLp.setMargins(dp(4), dp(2), dp(4), dp(6));
            quote.setLayoutParams(quoteLp);
            chatComposerBar.addView(quote);
        }
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        Button attach = iconBtn("📎", "Lampiran foto video file banyak");
        attach.setOnClickListener(v -> mediaOptions());
        bar.addView(attach);
        EditText task = input(hasDraft
                ? "Caption… ketik # atau @ untuk mention"
                : "Pesan… ketik # atau @ untuk mention", "", false, true);
        task.setMaxLines(4);
        if (!pendingComposerText.isEmpty()) {
            task.setText(pendingComposerText);
            task.setSelection(task.getText().length());
        }
        bar.addView(task, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button camera = iconBtn("📷", "Kamera");
        camera.setOnClickListener(v -> openCamera());
        bar.addView(camera);
        Button micSend = iconBtn(hasDraft ? "➤" : "🎙", "Voice note atau kirim");
        micSend.setBackground(blueGradient(999));
        micSend.setTextColor(Color.WHITE);
        Runnable sendText = () -> {
            String text = task.getText().toString().trim();
            if (hasDraft) { sendMediaDraft(g, text); return; }
            if (text.isEmpty()) { toggleVoice(); return; }
            pendingComposerText = "";
            addOwnerChat(text);
            runTeam();
            showTab("Grup");
        };
        micSend.setOnClickListener(v -> sendText.run());
        task.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                pendingComposerText = s.toString();
                micSend.setText(hasDraft || !s.toString().trim().isEmpty()
                        ? "➤" : "🎙");
                updateMentionPanel(g, task, mentionPanel);
            }
            public void afterTextChanged(android.text.Editable s) {}
        });
        task.setOnClickListener(v -> updateMentionPanel(g, task, mentionPanel));
        bar.addView(micSend);
        chatComposerBar.addView(bar);
    }

    /** Panel mention #/@: avatar + nama anggota grup, ketuk untuk sisip. */
    void updateMentionPanel(JSONObject g, EditText task, LinearLayout panel) {
        panel.removeAllViews();
        String text = task.getText().toString();
        int cursor = Math.max(0, task.getSelectionStart());
        String[] token = Logic.mentionTokenAt(text, cursor);
        if (token == null) { panel.setVisibility(View.GONE); return; }
        String query = token[2].toLowerCase(java.util.Locale.ROOT);
        int shown = 0;
        if ("semua".contains(query)) {
            LinearLayout allRow = new LinearLayout(this);
            allRow.setOrientation(LinearLayout.HORIZONTAL);
            allRow.setGravity(Gravity.CENTER_VERTICAL);
            allRow.setPadding(dp(10), dp(7), dp(10), dp(7));
            allRow.setBackground(softRound(SURFACE_SOFT, 16, BORDER_SOFT));
            allRow.setClickable(true);
            allRow.addView(smallAvatar("👥", PURPLE));
            LinearLayout allTexts = new LinearLayout(this);
            allTexts.setOrientation(LinearLayout.VERTICAL);
            allTexts.addView(tv(token[1] + "semua", 15, DARK, true));
            allTexts.addView(tv("Semua anggota menjawab masing-masing • juga kalian/klian",
                    12, MUTED, false));
            allRow.addView(allTexts);
            allRow.setOnClickListener(v -> {
                String current = task.getText().toString();
                int cur = Math.max(0, task.getSelectionStart());
                String updated = Logic.insertMention(current, cur, "semua");
                task.setText(updated);
                int pos = Math.min(updated.length(),
                        Integer.parseInt(token[0]) + 1 + "semua".length() + 1);
                task.setSelection(pos);
                panel.setVisibility(View.GONE);
                task.requestFocus();
            });
            LinearLayout.LayoutParams allLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            allLp.setMargins(dp(4), dp(2), dp(4), dp(2));
            allRow.setLayoutParams(allLp);
            panel.addView(allRow);
            shown++;
        }
        for (String key : actualMemberKeys(g)) {
            String name = memberName(key);
            if (!query.isEmpty()
                    && !name.toLowerCase(java.util.Locale.ROOT).contains(query))
                continue;
            LinearLayout rowItem = new LinearLayout(this);
            rowItem.setOrientation(LinearLayout.HORIZONTAL);
            rowItem.setGravity(Gravity.CENTER_VERTICAL);
            rowItem.setPadding(dp(10), dp(7), dp(10), dp(7));
            rowItem.setBackground(softRound(SURFACE_SOFT, 16, BORDER_SOFT));
            rowItem.setClickable(true);
            rowItem.addView(avatarForMember(key, true));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(tv(token[1] + name, 15, DARK, true));
            texts.addView(tv(memberRole(key), 12, MUTED, false));
            rowItem.addView(texts);
            rowItem.setOnClickListener(v -> {
                String current = task.getText().toString();
                int cur = Math.max(0, task.getSelectionStart());
                String updated = Logic.insertMention(current, cur, name);
                task.setText(updated);
                int pos = Math.min(updated.length(),
                        Integer.parseInt(token[0]) + 1 + name.length() + 1);
                task.setSelection(pos);
                panel.setVisibility(View.GONE);
                task.requestFocus();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), dp(2), dp(4), dp(2));
            rowItem.setLayoutParams(lp);
            panel.addView(rowItem);
            if (++shown >= 6) break;
        }
        panel.setVisibility(shown == 0 ? View.GONE : View.VISIBLE);
    }

    /** Pratinjau draft album sebelum kirim: tambah/hapus, caption di composer. */
    View mediaDraftPreview(JSONObject g) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(softRound(PILL_PURPLE_BG, 18, BORDER_SOFT));
        box.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        boxLp.setMargins(dp(4), dp(2), dp(4), dp(6));
        box.setLayoutParams(boxLp);
        int photos = 0, videos = 0, files = 0;
        for (JSONObject att : pendingMediaDraft) {
            String k = att.optString("kind");
            if (k.equals("photo")) photos++;
            else if (k.equals("video")) videos++;
            else files++;
        }
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(tv("📦 " + Logic.albumLabel(photos, videos, files)
                + " — belum dikirim, tulis caption lalu ➤",
                13, DARK, true), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button addMore = btn("➕ Tambah", false);
        addMore.setOnClickListener(v -> mediaOptions());
        head.addView(addMore);
        Button cancelAll = iconBtn("✕", "Batalkan album");
        cancelAll.setOnClickListener(v -> clearMediaDraft(true));
        head.addView(cancelAll);
        box.addView(head);
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        java.util.Map<String, Integer> draftCounts = new java.util.HashMap<>();
        for (JSONObject att : new ArrayList<>(pendingMediaDraft)) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(4), dp(4), dp(4), dp(4));
            String kind = att.optString("kind");
            if (kind.equals("photo")) {
                ImageView thumb = new ImageView(this);
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                thumb.setLayoutParams(new LinearLayout.LayoutParams(dp(72), dp(72)));
                thumb.setBackground(softRound(SURFACE_SOFT, 14, BORDER_SOFT));
                loadPhotoThumb(thumb, att, 4);
                cell.addView(thumb);
            } else {
                TextView icon = tv(kind.equals("video") ? "🎬" : "📎",
                        30, DARK, false);
                icon.setGravity(Gravity.CENTER);
                icon.setLayoutParams(new LinearLayout.LayoutParams(dp(72), dp(72)));
                icon.setBackground(softRound(SURFACE_SOFT, 14, BORDER_SOFT));
                cell.addView(icon);
            }
            int draftNo = draftCounts.merge(kind, 1, Integer::sum);
            TextView label = tv(Logic.friendlyMediaLabel(kind, draftNo),
                    10, MUTED, false);
            label.setMaxLines(1);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setLayoutParams(new LinearLayout.LayoutParams(dp(76),
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            cell.addView(label);
            Button remove = btn("✕ Hapus", false);
            remove.setOnClickListener(v -> {
                pendingMediaDraft.remove(att);
                if (!att.optString("mediaId").isEmpty())
                    store.deleteMedia(att.optString("mediaId"));
                if (pendingMediaDraft.isEmpty()) pendingMediaGroupId = "";
                showTab("Grup");
            });
            cell.addView(remove);
            strip.addView(cell);
        }
        scroll.addView(strip);
        box.addView(scroll);
        return box;
    }

    void clearMediaDraft(boolean refresh) {
        for (JSONObject att : pendingMediaDraft)
            if (!att.optString("mediaId").isEmpty())
                store.deleteMedia(att.optString("mediaId"));
        pendingMediaDraft.clear();
        pendingMediaGroupId = "";
        if (refresh) showTab("Grup");
    }

    /** Kirim album draft + caption sebagai satu pesan grup. */
    void sendMediaDraft(JSONObject g, String caption) {
        if (pendingMediaDraft.isEmpty()) return;
        try {
            JSONArray atts = new JSONArray();
            int photos = 0, videos = 0, files = 0;
            for (JSONObject att : pendingMediaDraft) {
                atts.put(new JSONObject(att.toString()));
                String k = att.optString("kind");
                if (k.equals("photo")) photos++;
                else if (k.equals("video")) videos++;
                else files++;
            }
            JSONObject m = new JSONObject();
            m.put("who", "Bran"); m.put("role", "ATASAN");
            m.put("senderKind", "owner"); m.put("senderId", "owner");
            m.put("type", "album");
            m.put("text", caption.isEmpty()
                    ? Logic.albumLabel(photos, videos, files) : caption);
            m.put("attachments", atts);
            m.put("attachment", atts.optJSONObject(0));
            m.put("mentions", mentionsForText(g, caption));
            m.put("groupId", g.optString("id"));
            m.put("at", System.currentTimeMillis());
            attachPendingReply(m);
            store.arr("chat").put(m);
            touchCurrentGroup();
            store.save();
        } catch (Exception e) {
            errorDialog("Kirim album", e);
            return;
        }
        pendingMediaDraft.clear();
        pendingMediaGroupId = "";
        pendingComposerText = "";
        toast("📦 Album terkirim ke grup");
        runTeamForGroup(g.optString("id"));
        showTab("Grup");
    }

    /** Semua lampiran pesan (album baru atau attachment lama). */
    java.util.List<JSONObject> messageAttachments(JSONObject m) {
        java.util.List<JSONObject> out = new ArrayList<>();
        JSONArray atts = m == null ? null : m.optJSONArray("attachments");
        if (atts != null) {
            for (int i = 0; i < atts.length(); i++) {
                JSONObject att = atts.optJSONObject(i);
                if (att != null) out.add(att);
            }
            if (!out.isEmpty()) return out;
        }
        JSONObject att = m == null ? null : m.optJSONObject("attachment");
        if (att != null) out.add(att);
        return out;
    }

    /** Lampiran pesan terakhir Bran pemilik di grup ini. */
    java.util.List<JSONObject> latestOwnerAttachments(String groupId) {
        JSONArray chat = store.arr("chat");
        for (int i = chat.length() - 1; i >= 0; i--) {
            JSONObject m = chat.optJSONObject(i);
            if (m == null || !groupId.equals(m.optString("groupId"))) continue;
            if (Logic.senderKind(m.optString("senderKind"),
                    m.optString("who"), m.optString("role")).equals("owner"))
                return messageAttachments(m);
        }
        return new ArrayList<>();
    }
    /** Perkecil gambar jadi JPEG maks 1280px agar hemat token/bandwidth. */
    byte[] shrinkImageForAi(byte[] bytes) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / sample > 1280)
                sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp = BitmapFactory.decodeByteArray(
                    bytes, 0, bytes.length, opts);
            if (bmp == null) return bytes;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 82, out);
            bmp.recycle();
            byte[] small = out.toByteArray();
            return small.length > 0 && small.length < bytes.length
                    ? small : bytes;
        } catch (Throwable ignored) {
            return bytes;
        }
    }
    /** Frame video (awal/tengah/akhir) sebagai JPEG untuk Gemini. */
    java.util.List<AiClient.MediaPart> videoFramesForAi(JSONObject att,
                                                       String label) {
        java.util.List<AiClient.MediaPart> out = new ArrayList<>();
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            File file = decryptToCache(att, ".mp4");
            retriever.setDataSource(file.getAbsolutePath());
            long durationMs = 0;
            try {
                durationMs = Long.parseLong(retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_DURATION));
            } catch (Exception ignored) {}
            long[] fractions = {5, 50, 90};
            for (long pct : fractions) {
                long atUs = durationMs <= 0 ? 0
                        : durationMs * 1000L * pct / 100L;
                Bitmap frame = retriever.getFrameAtTime(atUs,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                if (frame == null) continue;
                int width = frame.getWidth(), height = frame.getHeight();
                if (Math.max(width, height) > 768) {
                    float scale = 768f / Math.max(width, height);
                    frame = Bitmap.createScaledBitmap(frame,
                            Math.max(1, Math.round(width * scale)),
                            Math.max(1, Math.round(height * scale)), true);
                }
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                frame.compress(Bitmap.CompressFormat.JPEG, 80, bytes);
                frame.recycle();
                out.add(new AiClient.MediaPart("image/jpeg",
                        android.util.Base64.encodeToString(
                                bytes.toByteArray(),
                                android.util.Base64.NO_WRAP),
                        label + " frame " + pct + "%"));
                if (durationMs <= 0) break;
            }
        } catch (Throwable ignored) {
        } finally {
            try { retriever.release(); } catch (Throwable ignored) {}
        }
        return out;
    }
    /**
     * Ubah lampiran pesan Bran jadi bagian media nyata untuk Gemini:
     * gambar diperkecil, video jadi frame + file asli bila kecil,
     * audio/file/PDF inline bila MIME didukung. Format tak didukung
     * dicatat jujur di unsupported agar AI tidak mengarang.
     */
    java.util.List<AiClient.MediaPart> mediaPartsForAi(
            java.util.List<JSONObject> atts,
            java.util.List<String> unsupported) {
        java.util.List<AiClient.MediaPart> out = new ArrayList<>();
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        for (JSONObject att : atts) {
            if (out.size() >= 6) {
                unsupported.add("lampiran berikutnya (maks 6 dikirim ke AI)");
                break;
            }
            String kind = att.optString("kind",
                    Logic.mediaKind(att.optString("mime"),
                            att.optString("name")));
            int no = counts.merge(kind, 1, Integer::sum);
            String label = Logic.friendlyMediaLabel(kind, no);
            String mime = att.optString("mime", "application/octet-stream")
                    .toLowerCase(java.util.Locale.ROOT);
            try {
                if (kind.equals("photo")) {
                    byte[] bytes = shrinkImageForAi(attachmentBytes(att));
                    out.add(new AiClient.MediaPart("image/jpeg",
                            android.util.Base64.encodeToString(bytes,
                                    android.util.Base64.NO_WRAP), label));
                } else if (kind.equals("video")) {
                    java.util.List<AiClient.MediaPart> frames =
                            videoFramesForAi(att, label);
                    out.addAll(frames);
                    byte[] bytes = attachmentBytes(att);
                    if (Logic.geminiMimeSupported(mime)
                            && bytes.length <= 8L * 1024 * 1024
                            && out.size() < 6) {
                        out.add(new AiClient.MediaPart(mime,
                                android.util.Base64.encodeToString(bytes,
                                        android.util.Base64.NO_WRAP), label));
                    } else if (frames.isEmpty()) {
                        unsupported.add(label + " (format video belum "
                                + "bisa dibaca AI)");
                    }
                } else if (Logic.geminiMimeSupported(mime)) {
                    byte[] bytes = attachmentBytes(att);
                    if (bytes.length <= 8L * 1024 * 1024) {
                        out.add(new AiClient.MediaPart(mime,
                                android.util.Base64.encodeToString(bytes,
                                        android.util.Base64.NO_WRAP), label));
                    } else {
                        unsupported.add(label + " (terlalu besar untuk "
                                + "dikirim ke AI)");
                    }
                } else if (!att.optString("excerpt").isEmpty()) {
                    // Isi teks file sudah masuk riwayat sebagai excerpt.
                } else {
                    unsupported.add(label + " (format " + mime
                            + " belum didukung AI)");
                }
            } catch (Exception ex) {
                unsupported.add(label + " (gagal dibaca aplikasi)");
            }
        }
        return out;
    }

    /** Mention tertaut identitas dari teks (#/@/sebutan nama). */
    JSONArray mentionsForText(JSONObject g, String text) {
        JSONArray out = new JSONArray();
        if (g == null || text == null || text.isEmpty()) return out;
        java.util.List<String> keys = actualMemberKeys(g);
        java.util.List<JSONObject> emps = new ArrayList<>();
        java.util.List<String> empKeys = new ArrayList<>();
        for (String key : keys) {
            JSONObject e = employeeForMemberKey(key);
            if (e != null && !emps.contains(e)) {
                emps.add(e);
                empKeys.add(key);
            }
        }
        String[] names = new String[emps.size()];
        for (int i = 0; i < emps.size(); i++)
            names[i] = emps.get(i).optString("name");
        java.util.Set<Integer> idxs = new java.util.TreeSet<>();
        idxs.addAll(Logic.explicitMentionIndexes(text, names));
        idxs.addAll(Logic.mentionedNameIndexes(text, names));
        for (int idx : idxs) {
            try {
                JSONObject mention = new JSONObject();
                mention.put("memberKey", empKeys.get(idx));
                mention.put("employeeId", emps.get(idx).optString("id"));
                mention.put("profileId",
                        emps.get(idx).optString("linkedProfileId"));
                mention.put("nameAtSend", names[idx]);
                out.put(mention);
            } catch (Exception ignored) {}
        }
        return out;
    }

    /** Nama terbaru pengirim dari identitas, bukan teks lama. */
    String currentNameForSender(String senderId, String fallback) {
        if (senderId != null && !senderId.isEmpty()) {
            JSONObject e = employeeById(senderId);
            if (e != null) return e.optString("name");
            JSONObject p = profileById(senderId);
            if (p != null) return p.optString("name");
            JSONObject linked = employeeForProfile(senderId);
            if (linked != null) return linked.optString("name");
        }
        return fallback == null ? "" : fallback;
    }

    /** Teks tampil dengan mention lama mengikuti nama terbaru. */
    String displayChatText(JSONObject m) {
        String text = m.optString("text");
        JSONArray mentions = m.optJSONArray("mentions");
        if (mentions != null) for (int i = 0; i < mentions.length(); i++) {
            JSONObject mention = mentions.optJSONObject(i);
            if (mention == null) continue;
            String current = currentNameForSender(
                    mention.optString("employeeId"), "");
            if (current.isEmpty())
                current = currentNameForSender(
                        mention.optString("profileId"), "");
            text = Logic.replaceMentionName(text,
                    mention.optString("nameAtSend"), current);
        }
        return text;
    }

    /**
     * Render format chat WhatsApp/markdown: **tebal**, *tebal WA*,
     * __tebal__, _miring_, ~coret~, `monospace`, blok kode. Penanda
     * tidak terlihat; URL/perkalian/nama_file tidak dirusak.
     */
    CharSequence renderChatMarkdown(String text) {
        Logic.ChatFormat parsed = Logic.parseChatFormat(text);
        SpannableStringBuilder out = new SpannableStringBuilder(parsed.text);
        java.util.TreeSet<Integer> points = new java.util.TreeSet<>();
        points.add(0);
        points.add(out.length());
        for (int[] span : parsed.spans) {
            if (span[0] >= 0 && span[1] > span[0] && span[1] <= out.length()) {
                points.add(span[0]);
                points.add(span[1]);
            }
        }
        java.util.List<Integer> sorted = new ArrayList<>(points);
        for (int i = 0; i + 1 < sorted.size(); i++) {
            int start = sorted.get(i);
            int end = sorted.get(i + 1);
            if (end <= start) continue;
            int style = 0;
            boolean strike = false;
            boolean mono = false;
            for (int[] span : parsed.spans) {
                if (span[0] <= start && span[1] >= end) {
                    if (span[2] == Logic.CHAT_BOLD) style |= Typeface.BOLD;
                    else if (span[2] == Logic.CHAT_ITALIC) style |= Typeface.ITALIC;
                    else if (span[2] == Logic.CHAT_STRIKE) strike = true;
                    else if (span[2] == Logic.CHAT_MONO) mono = true;
                }
            }
            if (style != 0)
                out.setSpan(new StyleSpan(style), start, end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (strike)
                out.setSpan(new StrikethroughSpan(), start, end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (mono) {
                out.setSpan(new TypefaceSpan("monospace"), start, end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                out.setSpan(new android.text.style.BackgroundColorSpan(
                        SURFACE_SOFT), start, end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return out;
    }
    /** Warna gelembung AI konsisten per akun; Admin abu-abu. */
    int[] aiBubbleColors(JSONObject m) {
        String senderId = m.optString("senderId");
        JSONObject e = senderId.isEmpty() ? null : employeeById(senderId);
        if (e == null && !senderId.isEmpty())
            e = employeeForProfile(senderId);
        if (e == null) e = employeeByName(m.optString("who"));
        boolean admin = e != null && e.optBoolean("admin", false);
        int idx = Logic.bubbleColorIndex(
                e != null ? e.optString("id") : senderId,
                m.optString("who"), m.optString("role"), admin);
        if (idx < 0) {
            // Admin: abu-abu elegan, teks kontras di kedua tema.
            return darkTheme
                    ? new int[]{Color.rgb(55, 65, 81), Color.WHITE,
                            Color.rgb(209, 213, 219), Color.rgb(156, 163, 175)}
                    : new int[]{Color.rgb(229, 231, 235), Color.rgb(31, 41, 55),
                            Color.rgb(75, 85, 99), Color.rgb(107, 114, 128)};
        }
        int[][] dark = {
                {Color.rgb(13, 84, 89), Color.WHITE, Color.rgb(103, 232, 249), Color.rgb(165, 243, 252)},
                {Color.rgb(101, 38, 62), Color.WHITE, Color.rgb(249, 168, 212), Color.rgb(251, 207, 232)},
                {Color.rgb(92, 58, 16), Color.WHITE, Color.rgb(252, 211, 77), Color.rgb(253, 230, 138)},
                {Color.rgb(15, 66, 48), Color.WHITE, Color.rgb(110, 231, 183), Color.rgb(167, 243, 208)},
                {Color.rgb(49, 46, 129), Color.WHITE, Color.rgb(165, 180, 252), Color.rgb(199, 210, 254)},
                {Color.rgb(12, 74, 110), Color.WHITE, Color.rgb(125, 211, 252), Color.rgb(186, 230, 253)},
                {Color.rgb(112, 26, 117), Color.WHITE, Color.rgb(240, 171, 252), Color.rgb(245, 208, 254)},
                {Color.rgb(63, 98, 18), Color.WHITE, Color.rgb(190, 242, 100), Color.rgb(217, 249, 157)}
        };
        int[][] light = {
                {Color.rgb(207, 250, 254), Color.rgb(22, 78, 99), Color.rgb(14, 116, 144), Color.rgb(21, 94, 117)},
                {Color.rgb(252, 231, 243), Color.rgb(80, 7, 36), Color.rgb(190, 24, 93), Color.rgb(131, 24, 67)},
                {Color.rgb(254, 243, 199), Color.rgb(69, 26, 3), Color.rgb(180, 83, 9), Color.rgb(146, 64, 14)},
                {Color.rgb(209, 250, 229), Color.rgb(6, 78, 59), Color.rgb(4, 120, 87), Color.rgb(6, 95, 70)},
                {Color.rgb(224, 231, 255), Color.rgb(49, 46, 129), Color.rgb(67, 56, 202), Color.rgb(55, 48, 163)},
                {Color.rgb(224, 242, 254), Color.rgb(12, 74, 110), Color.rgb(3, 105, 161), Color.rgb(7, 89, 133)},
                {Color.rgb(250, 232, 255), Color.rgb(74, 4, 78), Color.rgb(162, 28, 175), Color.rgb(112, 26, 117)},
                {Color.rgb(236, 252, 203), Color.rgb(54, 83, 20), Color.rgb(77, 124, 15), Color.rgb(63, 98, 18)}
        };
        return (darkTheme ? dark : light)[idx];
    }

    LinearLayout messageBubble(JSONObject m) {
        String kind = Logic.senderKind(m.optString("senderKind"),
                m.optString("who"), m.optString("role"));
        boolean bran = kind.equals("owner");
        boolean system = kind.equals("system");
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.HORIZONTAL);
        outer.setGravity(bran ? Gravity.END
                : system ? Gravity.CENTER : Gravity.START);
        LinearLayout.LayoutParams outerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        outerLp.setMargins(0, 0, 0, dp(8));
        outer.setLayoutParams(outerLp);
        int[] aiColors = bran || system ? null : aiBubbleColors(m);
        if (!bran && !system)
            outer.addView(avatarBySender(m.optString("senderId"),
                    m.optString("who"), true));
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(system ? softRound(PILL_AMBER_BG, 999, BORDER_SOFT)
                : bran ? blueGradient(20)
                : softRound(aiColors[0], 20, BORDER_SOFT));
        c.setPadding(dp(system ? 12 : 13), dp(system ? 6 : 9),
                dp(system ? 12 : 13), dp(system ? 6 : 7));
        c.setElevation(dp(system ? 1 : 3));
        LinearLayout.LayoutParams bubbleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bubbleLp.setMargins(bran ? dp(56) : 0, 0,
                bran ? 0 : system ? dp(24) : dp(36), 0);
        if (system) bubbleLp.setMargins(dp(24), 0, dp(24), 0);
        c.setLayoutParams(bubbleLp);
        if (!bran && !system) {
            // Foto profil/avatar ada di kiri gelembung; nama pengirim
            // selalu tampil di dalam gelembung AI.
            c.addView(tv(currentNameForSender(m.optString("senderId"),
                            m.optString("who"))
                    + (m.optString("role").isEmpty() ? ""
                        : " • " + m.optString("role")),
                    12, aiColors[2], true));
        }
        JSONObject replyTo = m.optJSONObject("replyTo");
        if (replyTo != null) {
            TextView quote = tv(Logic.replyQuoteText(
                    currentNameForSender(replyTo.optString("senderId"),
                            replyTo.optString("who")),
                    replyTo.optString("text")),
                    11, bran ? Color.WHITE : system ? AMBER_TEXT : aiColors[2], true);
            quote.setMaxLines(2);
            quote.setEllipsize(android.text.TextUtils.TruncateAt.END);
            quote.setBackground(softRound(
                    bran ? Color.argb(55, 255, 255, 255) : SURFACE_SOFT,
                    12, BORDER_SOFT));
            quote.setPadding(dp(9), dp(6), dp(9), dp(6));
            LinearLayout.LayoutParams quoteLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            quoteLp.setMargins(0, dp(3), 0, dp(6));
            quote.setLayoutParams(quoteLp);
            c.addView(quote);
        }
        if (!m.optString("text").isEmpty()) {
            TextView body = tv("", system ? 12 : 15,
                    bran ? Color.WHITE : system ? AMBER_TEXT : aiColors[1],
                    false);
            body.setText(renderChatMarkdown(Logic.formatChatText(displayChatText(m))));
            body.setLineSpacing(0, 1.18f);
            body.setTextIsSelectable(true);
            if (system) body.setGravity(Gravity.CENTER);
            c.addView(body);
        }
        java.util.List<JSONObject> atts = messageAttachments(m);
        if (atts.size() > 1) addAlbumView(c, atts);
        else if (atts.size() == 1) addAttachmentView(c, atts.get(0));
        if (!m.optString("to").isEmpty()) c.addView(tv("📦 Untuk: " + m.optString("to"), 12, bran ? Color.WHITE : BLUE, true));
        long tok = m.optLong("tokIn", 0) + m.optLong("tokOut", 0);
        if (tok > 0) c.addView(tv("⚡ " + tok + " token"
                + (m.optString("providerUsed").isEmpty() ? ""
                        : " • " + Logic.providerDisplayName(
                                m.optString("providerUsed")))
                + (m.optBoolean("estimated", false) ? " (perkiraan)" : ""), 11,
                bran ? Color.rgb(221, 214, 254)
                        : system ? MUTED : aiColors[3], false));
        TextView time = tv(timeLabel(m.optLong("at", System.currentTimeMillis()))
                + (bran ? " ✓✓" : ""), 10,
                bran ? Color.rgb(221, 214, 254)
                        : system ? MUTED : aiColors[3], false);
        time.setGravity(system ? Gravity.CENTER : Gravity.END);
        c.addView(time);
        outer.addView(c);
        if (!system) {
            View.OnLongClickListener replyMenu = v -> {
                showStyledMenu("💬 Pesan", new String[][]{
                        {"↩️", "Balas", "#7C3AED", "#EDE9FE"},
                        {"📋", "Salin", "#1677E8", "#EFF6FF"}
                }, which -> {
                    if (which == 0) startReply(m);
                    else copy("Pesan", m.optString("text"));
                });
                return true;
            };
            c.setOnLongClickListener(replyMenu);
            outer.setOnLongClickListener(replyMenu);
            final float[] downX = {0};
            View.OnTouchListener swipeReply = (v, event) -> {
                if (event.getAction() == android.view.MotionEvent.ACTION_DOWN)
                    downX[0] = event.getX();
                else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                        && Math.abs(event.getX() - downX[0]) > dp(70)) {
                    startReply(m);
                    return true;
                }
                return false;
            };
            c.setOnTouchListener(swipeReply);
            outer.setOnTouchListener(swipeReply);
        }
        return outer;
    }
    byte[] attachmentBytes(JSONObject att) throws Exception {
        if (!att.optString("mediaId").isEmpty()) return store.readMedia(att.optString("mediaId"));
        return android.util.Base64.decode(att.optString("dataB64"), android.util.Base64.NO_WRAP);
    }
    void loadPhotoThumb(ImageView image, JSONObject att, int sample) {
        ioExec.execute(() -> {
            try {
                byte[] bytes = attachmentBytes(att);
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = Math.max(1, sample);
                Bitmap bmp = BitmapFactory.decodeByteArray(
                        bytes, 0, bytes.length, opts);
                runOnUiThread(() -> image.setImageBitmap(bmp));
            } catch (Exception ignored) {}
        });
    }

    void openPhoto(JSONObject att) {
        ImageView image = new ImageView(this);
        image.setAdjustViewBounds(true);
        loadPhotoThumb(image, att, 1);
        new AlertDialog.Builder(this).setTitle("🖼 Foto")
                .setView(image)
                .setPositiveButton("Simpan", (d, w) -> saveAttachment(att))
                .setNegativeButton("Tutup", null).show();
    }

    /** Album grid rapi; tiap foto/video bisa dibuka/diputar. */
    void addAlbumView(LinearLayout c, java.util.List<JSONObject> atts) {
        int photos = 0, videos = 0, files = 0;
        for (JSONObject att : atts) {
            String k = att.optString("kind",
                    Logic.mediaKind(att.optString("mime"), att.optString("name")));
            if (k.equals("photo")) photos++;
            else if (k.equals("video")) videos++;
            else files++;
        }
        c.addView(tv("📦 Album • " + Logic.albumLabel(photos, videos, files),
                12, BLUE, true));
        int cols = atts.size() == 2 ? 2 : 3;
        java.util.Map<String, Integer> albumCounts = new java.util.HashMap<>();
        for (int rowStart = 0; rowStart < atts.size(); rowStart += cols) {
            LinearLayout rowView = new LinearLayout(this);
            rowView.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = rowStart; i < Math.min(atts.size(), rowStart + cols); i++) {
                JSONObject att = atts.get(i);
                String kind = att.optString("kind",
                        Logic.mediaKind(att.optString("mime"), att.optString("name")));
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER_HORIZONTAL);
                cell.setPadding(dp(3), dp(3), dp(3), dp(3));
                cell.setClickable(true);
                if (kind.equals("photo")) {
                    ImageView thumb = new ImageView(this);
                    thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    thumb.setLayoutParams(new LinearLayout.LayoutParams(
                            dp(82), dp(82)));
                    thumb.setBackground(softRound(SURFACE_SOFT, 14, BORDER_SOFT));
                    loadPhotoThumb(thumb, att, 4);
                    cell.addView(thumb);
                    cell.setOnClickListener(v -> openPhoto(att));
                } else {
                    TextView icon = tv(kind.equals("video") ? "▶🎬" : "📎",
                            24, DARK, true);
                    icon.setGravity(Gravity.CENTER);
                    icon.setLayoutParams(new LinearLayout.LayoutParams(
                            dp(82), dp(82)));
                    icon.setBackground(softRound(SURFACE_SOFT, 14, BORDER_SOFT));
                    cell.addView(icon);
                    cell.setOnClickListener(v -> {
                        if (kind.equals("video")) playVideo(att);
                        else saveAttachment(att);
                    });
                }
                int mediaNo = albumCounts.merge(kind, 1, Integer::sum);
                TextView label = tv(Logic.friendlyMediaLabel(kind, mediaNo),
                        10, MUTED, true);
                label.setMaxLines(1);
                label.setEllipsize(android.text.TextUtils.TruncateAt.END);
                label.setLayoutParams(new LinearLayout.LayoutParams(dp(84),
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                cell.addView(label);
                rowView.addView(cell);
            }
            c.addView(rowView);
        }
    }

    void addAttachmentView(LinearLayout c, JSONObject att) {
        String kind = att.optString("kind", Logic.mediaKind(att.optString("mime"), att.optString("name")));
        String icon = kind.equals("photo") ? "🖼" : kind.equals("video") ? "🎬" : kind.equals("voice") ? "🎙" : "📎";
        c.addView(tv(icon + " " + Logic.friendlyMediaLabel(kind, 1),
                12, BLUE, true));
        if (kind.equals("photo")) {
            ImageView image = new ImageView(this);
            image.setAdjustViewBounds(true);
            image.setMaxHeight(dp(280));
            ioExec.execute(() -> {
                try {
                    byte[] bytes = attachmentBytes(att);
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = 2;
                    Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
                    runOnUiThread(() -> image.setImageBitmap(bmp));
                } catch (Exception ignored) {}
            });
            image.setOnClickListener(v -> openPhoto(att));
            c.addView(image);
        } else if (kind.equals("video")) {
            Button play = btn("▶ Putar Video", true);
            play.setOnClickListener(v -> playVideo(att));
            c.addView(play);
        } else if (kind.equals("voice")) {
            String vid = att.optString("mediaId", att.optString("name"));
            Button play = btn(vid.equals(playingVoiceId) ? "⏹ Hentikan Voice" : "▶ Putar Voice", true);
            play.setOnClickListener(v -> {
                if (vid.equals(playingVoiceId)) stopVoicePlayback();
                else playVoice(att);
            });
            c.addView(play);
        }
        Button save = btn("💾 Simpan", false);
        save.setTextSize(12);
        save.setPadding(dp(12), dp(5), dp(12), dp(5));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.gravity = Gravity.START;
        saveLp.setMargins(0, dp(4), 0, dp(2));
        save.setLayoutParams(saveLp);
        save.setOnClickListener(v -> saveAttachment(att));
        c.addView(save);
    }
    File decryptToCache(JSONObject att, String suffix) throws Exception {
        File dir = new File(getCacheDir(), "media");
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, att.optString("mediaId", "legacy_" + Math.abs(att.optString("name").hashCode())) + suffix);
        try (FileOutputStream out = new FileOutputStream(f)) { out.write(attachmentBytes(att)); }
        return f;
    }
    void stopVoicePlayback() {
        try { if (voicePlayer != null) { voicePlayer.stop(); voicePlayer.release(); } }
        catch (Exception ignored) {}
        voicePlayer = null;
        playingVoiceId = "";
        if (tab.equals("Grup")) showTab("Grup");
    }
    void cancelVoice() {
        try { if (voiceRecorder != null) { voiceRecorder.stop(); voiceRecorder.release(); } }
        catch (Exception ignored) {}
        voiceRecorder = null;
        if (voiceTempFile != null) voiceTempFile.delete();
        voiceTempFile = null;
        toast("Voice dibatalkan");
        showTab("Grup");
    }
    void playVoice(JSONObject att) {
        ioExec.execute(() -> {
            try {
                File f = decryptToCache(att, ".m4a");
                runOnUiThread(() -> {
                    try {
                        if (voicePlayer != null) { voicePlayer.stop(); voicePlayer.release(); }
                        voicePlayer = new MediaPlayer();
                        voicePlayer.setDataSource(f.getAbsolutePath());
                        playingVoiceId = att.optString("mediaId", att.optString("name"));
                        voicePlayer.setOnCompletionListener(mp -> {
                            mp.release();
                            if (voicePlayer == mp) voicePlayer = null;
                            playingVoiceId = "";
                            if (tab.equals("Grup")) showTab("Grup");
                        });
                        voicePlayer.prepare(); voicePlayer.start();
                        if (tab.equals("Grup")) showTab("Grup");
                    } catch (Exception e) { errorDialog("Putar voice", e); }
                });
            } catch (Exception e) { runOnUiThread(() -> errorDialog("Putar voice", e)); }
        });
    }
    void playVideo(JSONObject att) {
        ioExec.execute(() -> {
            try {
                File f = decryptToCache(att, ".mp4");
                runOnUiThread(() -> {
                    VideoView video = new VideoView(this);
                    video.setVideoPath(f.getAbsolutePath());
                    android.widget.MediaController controls = new android.widget.MediaController(this);
                    controls.setAnchorView(video);
                    video.setMediaController(controls);
                    new AlertDialog.Builder(this).setTitle(att.optString("name")).setView(video)
                            .setPositiveButton("Tutup", (d, w) -> video.stopPlayback())
                            .setOnDismissListener(d -> video.stopPlayback()).show();
                    video.start();
                });
            } catch (Exception e) { runOnUiThread(() -> errorDialog("Putar video", e)); }
        });
    }
    void mediaOptions() {
        String[] items = {"🖼🎬 Foto & Video (banyak)", "🖼 Foto (banyak)",
                "🎬 Video (banyak)", "📎 File (banyak)", "🎙 Voice Note"};
        new AlertDialog.Builder(this).setTitle("Tambah Media — pratinjau dulu")
                .setItems(items, (d, which) -> {
            if (which == 4) { toggleVoice(); return; }
            pendingMediaKind = which == 0 ? "mixed" : which == 1 ? "photo"
                    : which == 2 ? "video" : "file";
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            if (which == 0) {
                i.setType("*/*");
                i.putExtra(Intent.EXTRA_MIME_TYPES,
                        new String[]{"image/*", "video/*"});
            } else {
                i.setType(which == 1 ? "image/*" : which == 2 ? "video/*" : "*/*");
            }
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(i, 51);
        }).show();
    }

    /** Masukkan item terpilih ke draft album; error jelas per item. */
    void addMediaToDraft(java.util.List<Uri> uris, String kindHint,
                         String groupId) {
        ioExec.execute(() -> {
            java.util.List<String> errors = new ArrayList<>();
            int added = 0;
            for (Uri uri : uris) {
                String name = displayName(uri);
                try {
                    String mime = getContentResolver().getType(uri);
                    if (mime == null) mime = "application/octet-stream";
                    String realKind = Logic.mediaKind(mime, name);
                    if (kindHint.equals("photo") || kindHint.equals("video"))
                        realKind = kindHint;
                    long currentBytes = 0;
                    synchronized (pendingMediaDraft) {
                        for (JSONObject x : pendingMediaDraft)
                            currentBytes += x.optLong("size", 0);
                    }
                    // Baca dibatasi batas item agar file raksasa ditolak
                    // tanpa menghabiskan memori.
                    byte[] bytes = readAll(uri, Logic.maxMediaBytes(realKind));
                    String error = Logic.mediaDraftError(name, realKind,
                            bytes.length, pendingMediaDraft.size(),
                            currentBytes);
                    if (error != null) { errors.add(error); continue; }
                    JSONObject att = new JSONObject();
                    att.put("mediaId", store.writeMedia(bytes));
                    att.put("name", name);
                    att.put("mime", mime);
                    att.put("kind", realKind);
                    att.put("size", bytes.length);
                    String lower = name.toLowerCase(java.util.Locale.ROOT);
                    if (mime.startsWith("text/") || lower.endsWith(".txt")
                            || lower.endsWith(".md") || lower.endsWith(".json")
                            || lower.endsWith(".csv") || lower.endsWith(".log")) {
                        String text = new String(bytes, StandardCharsets.UTF_8);
                        att.put("excerpt", text.length() > 12000
                                ? text.substring(0, 12000) : text);
                    } else att.put("excerpt", "");
                    synchronized (pendingMediaDraft) {
                        if (!groupId.equals(pendingMediaGroupId)
                                && !pendingMediaDraft.isEmpty()) {
                            errors.add(name + ": draft album grup lain masih ada");
                            store.deleteMedia(att.optString("mediaId"));
                            continue;
                        }
                        pendingMediaGroupId = groupId;
                        pendingMediaDraft.add(att);
                    }
                    added++;
                } catch (Exception e) {
                    errors.add(name + ": " + (e.getMessage() == null
                            ? "tidak bisa dibaca / terlalu besar" : e.getMessage()));
                }
            }
            final int addedCount = added;
            runOnUiThread(() -> {
                currentGroupId = groupId;
                if (addedCount > 0)
                    toast("📦 " + addedCount
                            + " media masuk pratinjau. Tulis caption, lalu ➤ Kirim.");
                if (!errors.isEmpty())
                    new AlertDialog.Builder(this)
                            .setTitle("⚠️ Sebagian media tidak masuk")
                            .setMessage(String.join("\n", errors))
                            .setPositiveButton("Mengerti", null).show();
                if (tab.equals("Grup")) showTab("Grup");
            });
        });
    }

    void toggleVoice() {
        if (voiceRecorder != null) { finishVoice(); return; }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 61);
            return;
        }
        try {
            File dir = new File(getCacheDir(), "media");
            if (!dir.exists()) dir.mkdirs();
            voiceTempFile = new File(dir, "voice_" + System.currentTimeMillis() + ".m4a");
            voiceRecorder = new MediaRecorder();
            voiceRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            voiceRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            voiceRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            voiceRecorder.setAudioEncodingBitRate(64000);
            voiceRecorder.setAudioSamplingRate(44100);
            voiceRecorder.setOutputFile(voiceTempFile.getAbsolutePath());
            voiceRecorder.prepare(); voiceRecorder.start();
            voiceStartedAt = System.currentTimeMillis();
            toast("🎙 Merekam… Batal atau Kirim di bawah");
            showTab("Grup");
        } catch (Exception e) {
            voiceRecorder = null;
            errorDialog("Rekam voice", e);
        }
    }
    void finishVoice() {
        try {
            voiceRecorder.stop(); voiceRecorder.release();
        } catch (Exception ignored) {}
        voiceRecorder = null;
        File f = voiceTempFile; voiceTempFile = null;
        long seconds = Math.max(1, (System.currentTimeMillis() - voiceStartedAt) / 1000);
        ioExec.execute(() -> {
            try {
                byte[] bytes;
                try (FileInputStream in = new FileInputStream(f); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    byte[] buf = new byte[8192]; int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    bytes = out.toByteArray();
                }
                if (bytes.length > Logic.MAX_VOICE_BYTES) throw new Exception("Voice terlalu besar.");
                String mediaId = store.writeMedia(bytes);
                JSONObject att = new JSONObject();
                att.put("mediaId", mediaId); att.put("name", "voice-" + seconds + "dtk.m4a");
                att.put("mime", "audio/mp4"); att.put("kind", "voice"); att.put("size", bytes.length); att.put("excerpt", "");
                JSONObject m = new JSONObject();
                m.put("who", "Bran"); m.put("role", "ATASAN"); m.put("senderKind", "owner"); m.put("senderId", "owner"); m.put("type", "voice");
                m.put("text", "🎙 Voice note " + seconds + " detik"); m.put("attachment", att);
                m.put("groupId", currentGroupId); m.put("at", System.currentTimeMillis());
                attachPendingReply(m);
                store.arr("chat").put(m); touchCurrentGroup(); store.save();
                runOnUiThread(() -> {
                    toast("Voice terkirim");
                    showTab("Grup");
                    runTeam();
                });
            } catch (Exception e) {
                runOnUiThread(() -> errorDialog("Kirim voice", e));
            } finally { if (f != null) f.delete(); }
        });
    }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 61) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) toggleVoice();
            else toast("Izin mikrofon ditolak, voice tidak direkam.");
        }
    }
    void touchCurrentGroup() {
        JSONObject g = currentGroup();
        if (g != null) try { g.put("lastAt", System.currentTimeMillis()); } catch (Exception ignored) {}
    }
    void startReply(JSONObject m) {
        if (m == null) return;
        try {
            pendingReply = new JSONObject();
            pendingReply.put("who", m.optString("who"));
            pendingReply.put("role", m.optString("role"));
            pendingReply.put("senderKind", Logic.senderKind(
                    m.optString("senderKind"), m.optString("who"),
                    m.optString("role")));
            pendingReply.put("senderId", m.optString("senderId"));
            pendingReply.put("text", m.optString("text"));
            pendingReply.put("at", m.optLong("at", 0));
            pendingReplyGroupId = m.optString("groupId", currentGroupId);
        } catch (Exception ignored) {}
        toast("↩️ Membalas " + m.optString("who"));
        showTab("Grup");
    }

    /** Pasang kutipan reply ke pesan Bran lalu kosongkan composer. */
    void attachPendingReply(JSONObject m) {
        if (m == null || pendingReply == null) return;
        if (!m.optString("groupId", currentGroupId).equals(pendingReplyGroupId)) return;
        try { m.put("replyTo", new JSONObject(pendingReply.toString())); }
        catch (Exception ignored) {}
        pendingReply = null;
        pendingReplyGroupId = "";
    }

    void addOwnerChat(String text) {
        try {
            JSONObject m = new JSONObject();
            m.put("who", "Bran"); m.put("role", "ATASAN");
            m.put("senderKind", "owner"); m.put("senderId", "owner");
            m.put("text", Logic.formatChatText(text));
            m.put("mentions", mentionsForText(currentGroup(), text));
            m.put("tokIn", 0); m.put("tokOut", 0); m.put("estimated", false);
            m.put("groupId", currentGroupId);
            m.put("at", System.currentTimeMillis());
            attachPendingReply(m);
            store.arr("chat").put(m); touchCurrentGroup();
        } catch (Exception ignored) {}
        store.save();
    }

    JSONObject addChat(String who, String role, String text, long tokIn, long tokOut, boolean estimated) {
        return addChat(who, role, text, tokIn, tokOut, estimated, "", "");
    }
    JSONObject addChat(String who, String role, String text, long tokIn, long tokOut,
                 boolean estimated, String senderKind, String senderId) {
        JSONObject m = new JSONObject();
        try {
            m.put("who", who); m.put("role", role);
            m.put("senderKind", Logic.senderKind(senderKind, who, role));
            m.put("senderId", senderId == null ? "" : senderId);
            m.put("text", Logic.formatChatText(text));
            m.put("mentions", mentionsForText(currentGroup(), text));
            m.put("tokIn", tokIn); m.put("tokOut", tokOut); m.put("estimated", estimated);
            m.put("groupId", currentGroupId); m.put("at", System.currentTimeMillis());
            store.arr("chat").put(m); touchCurrentGroup();
        } catch (Exception ignored) {}
        store.save();
        return m;
    }
    JSONObject addChatAi(JSONObject e, String text, long tokIn, long tokOut,
                   boolean estimated) {
        if (e == null) return null;
        return addChat(e.optString("name"), e.optString("role"), text,
                tokIn, tokOut, estimated, "ai", e.optString("id"));
    }
    /** Balasan AI mengutip pesan yang dibalas (reply seperti WhatsApp). */
    JSONObject addChatAiReply(JSONObject e, String text, long tokIn,
                              long tokOut, boolean estimated,
                              JSONObject quoted) {
        JSONObject m = addChatAi(e, text, tokIn, tokOut, estimated);
        if (m != null && quoted != null) {
            try {
                JSONObject replyTo = new JSONObject();
                replyTo.put("who", quoted.optString("who"));
                replyTo.put("role", quoted.optString("role"));
                replyTo.put("senderKind", quoted.optString("senderKind"));
                replyTo.put("senderId", quoted.optString("senderId"));
                replyTo.put("text", quoted.optString("text"));
                replyTo.put("at", quoted.optLong("at", 0));
                m.put("replyTo", replyTo);
                store.save();
            } catch (Exception ignored) {}
        }
        return m;
    }
    java.util.List<JSONObject> groupMessages() {
        java.util.List<JSONObject> out = new ArrayList<>();
        JSONArray chat = store.arr("chat");
        for (int i = 0; i < chat.length(); i++) {
            JSONObject m = chat.optJSONObject(i);
            if (m != null && currentGroupId.equals(m.optString("groupId"))) out.add(m);
        }
        return out;
    }
    String historyText() { return historyText(false); }
    String shortHistoryText() { return historyText(true); }
    String historyText(boolean shortMode) {
        return historyText(shortMode ? 6 : 10, shortMode ? 450 : 700,
                shortMode ? 500 : Integer.MAX_VALUE);
    }
    String historyText(int maxMessages, int textCap, int sharedCap) {
        StringBuilder sb = new StringBuilder();
        JSONObject g = currentGroup();
        sb.append("Grup: ").append(g == null ? "Grup Kantor AI" : g.optString("name")).append("\n");
        String shared = store.str("sharedMemory");
        if (!shared.isEmpty() && sharedCap > 0) sb.append("Memori bersama:\n")
                .append(shared.length() > sharedCap
                        ? shared.substring(0, sharedCap) : shared).append("\n\n");
        sb.append("Riwayat grup:\n");
        java.util.List<JSONObject> messages = groupMessages();
        int start = Math.max(0, messages.size() - maxMessages);
        for (int i = start; i < messages.size(); i++) {
            JSONObject m = messages.get(i);
            String text = m.optString("text");
            if (text.length() > textCap) text = text.substring(0, textCap) + "…";
            String kind = Logic.senderKind(m.optString("senderKind"),
                    m.optString("who"), m.optString("role"));
            if (kind.equals("owner")) sb.append("Bran pemilik/atasan");
            else if (kind.equals("system")) sb.append("Sistem");
            else sb.append(currentNameForSender(m.optString("senderId"),
                    m.optString("who"))).append(" (AI/pegawai")
                    .append(m.optString("role").isEmpty() ? ""
                            : ", " + m.optString("role")).append(")");
            if (!m.optString("to").isEmpty()) sb.append(" -> paket untuk ").append(m.optString("to"));
            JSONObject replyTo = m.optJSONObject("replyTo");
            if (replyTo != null) sb.append(" [membalas ")
                    .append(currentNameForSender(
                            replyTo.optString("senderId"),
                            replyTo.optString("who"))).append(": ")
                    .append(replyTo.optString("text")).append("]");
            sb.append(": ").append(displayChatText(m)).append("\n");
            java.util.Map<String, Integer> mediaCounts = new java.util.HashMap<>();
            for (JSONObject att : messageAttachments(m)) {
                String attKind = att.optString("kind", "file");
                int mediaNo = mediaCounts.merge(attKind, 1, Integer::sum);
                sb.append("[Lampiran ")
                        .append(Logic.friendlyMediaLabel(attKind, mediaNo))
                        .append("]\n");
                String excerpt = att.optString("excerpt");
                if (!excerpt.isEmpty()) sb.append("Isi lampiran:\n")
                        .append(excerpt.length() > textCap
                                ? excerpt.substring(0, textCap) : excerpt).append("\n");
            }
        }
        return sb.toString();
    }
    boolean mentionedForWork(JSONObject e) {
        java.util.List<JSONObject> messages = groupMessages();
        int start = 0;
        for (int i = messages.size() - 1; i >= 0; i--) {
            JSONObject m = messages.get(i);
            if (Logic.senderKind(m.optString("senderKind"),
                    m.optString("who"), m.optString("role")).equals("owner")) {
                start = i; break;
            }
        }
        for (int i = start; i < messages.size(); i++) {
            JSONObject m = messages.get(i);
            String kind = Logic.senderKind(m.optString("senderKind"),
                    m.optString("who"), m.optString("role"));
            if (kind.equals("system")) continue;
            if (kind.equals("ai") && e.optString("id").equals(m.optString("senderId")))
                continue;
            String text = m.optString("text") + " " + m.optString("to");
            if (Logic.mentionedIn(text, e.optString("name"), e.optString("role"))) return true;
        }
        return false;
    }
    String latestOwnerText(String groupId) {
        JSONArray chat = store.arr("chat");
        for (int i = chat.length() - 1; i >= 0; i--) {
            JSONObject m = chat.optJSONObject(i);
            if (m == null || !groupId.equals(m.optString("groupId"))) continue;
            if (Logic.senderKind(m.optString("senderKind"),
                    m.optString("who"), m.optString("role")).equals("owner"))
                return m.optString("text") + " " + m.optString("to");
        }
        return "";
    }

    JSONObject latestOwnerReplyTo(String groupId) {
        JSONArray chat = store.arr("chat");
        for (int i = chat.length() - 1; i >= 0; i--) {
            JSONObject m = chat.optJSONObject(i);
            if (m == null || !groupId.equals(m.optString("groupId"))) continue;
            if (Logic.senderKind(m.optString("senderKind"),
                    m.optString("who"), m.optString("role")).equals("owner"))
                return m.optJSONObject("replyTo");
        }
        return null;
    }

    JSONArray latestOwnerMentions(String groupId) {
        JSONArray chat = store.arr("chat");
        for (int i = chat.length() - 1; i >= 0; i--) {
            JSONObject m = chat.optJSONObject(i);
            if (m == null || !groupId.equals(m.optString("groupId"))) continue;
            if (Logic.senderKind(m.optString("senderKind"),
                    m.optString("who"), m.optString("role")).equals("owner"))
                return m.optJSONArray("mentions");
        }
        return null;
    }

    boolean isAdminEmployee(JSONObject e) {
        if (e == null) return false;
        String role = e.optString("role").toLowerCase(java.util.Locale.ROOT);
        return e.optBoolean("admin", false)
                || role.contains("admin") || role.contains("koordinator");
    }

    String replyFailureReason(JSONObject e, String mode, String status) {
        if ("off".equals(Logic.normalizeMode(mode, true)))
            return "modenya sedang Nonaktif di grup ini";
        if ("manual".equals(status))
            return "masih Relay Manual dan belum memakai balasan API otomatis";
        if ("missing_key".equals(status))
            return "API key-nya belum diatur";
        if ("missing_model".equals(status))
            return "model API-nya belum diatur";
        if (!"ready".equals(status))
            return "pengaturan balasan API-nya belum siap";
        return "belum bisa menjawab saat ini";
    }

    /** Poster gambar lokal ungu dari teks tugas pegawai. */
    byte[] renderLocalPoster(String maker, java.util.List<String> lines)
            throws Exception {
        int width = 1080, height = 1080;
        Bitmap bmp = Bitmap.createBitmap(width, height,
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new android.graphics.LinearGradient(0, 0, width,
                height, Color.rgb(24, 10, 64), Color.rgb(88, 28, 180),
                android.graphics.Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, width, height, paint);
        paint.setShader(null);
        paint.setColor(Color.argb(80, 167, 139, 250));
        canvas.drawCircle(width * 0.8f, height * 0.18f, 170, paint);
        paint.setColor(Color.rgb(237, 233, 254));
        canvas.drawCircle(width * 0.8f, height * 0.18f, 115, paint);
        paint.setColor(Color.argb(210, 20, 16, 58));
        canvas.drawRoundRect(new android.graphics.RectF(64, 300,
                width - 64, height - 180), 56, 56, paint);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(58);
        float y = 420;
        for (int i = 0; i < Math.min(6, lines.size()); i++) {
            paint.setTextSize(i == 0 ? 58 : 42);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT,
                    i == 0 ? Typeface.BOLD : Typeface.NORMAL));
            String line = lines.get(i);
            while (!line.isEmpty()) {
                int count = paint.breakText(line, true, width - 200, null);
                if (count <= 0) break;
                int cut = count;
                if (count < line.length()) {
                    int space = line.lastIndexOf(' ', count);
                    if (space > 8) cut = space;
                }
                canvas.drawText(line.substring(0, cut).trim(), 100, y, paint);
                y += i == 0 ? 72 : 56;
                line = line.substring(cut).trim();
                if (y > height - 300) break;
            }
            y += 18;
            if (y > height - 300) break;
        }
        paint.setTextSize(36);
        paint.setColor(Color.rgb(196, 181, 253));
        canvas.drawText("🤖 " + maker + " • Bran SatuAkun", 100,
                height - 110, paint);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 92, out);
        bmp.recycle();
        return out.toByteArray();
    }

    void runTeam() {
        JSONObject group = currentGroup();
        if (group != null) runTeamForGroup(group.optString("id"));
    }

    /**
     * Putaran balasan hemat token untuk pesan Bran pemilik:
     * sebut nama anggota = hanya anggota itu; minta semua = semua;
     * tanpa nama = Admin/Koordinator saja. Anggota disebut yang gagal
     * dijelaskan Admin. Tidak berantai dari balasan AI; putaran lain
     * yang masih jalan membuat pesan diantrekan, bukan dibuang.
     */
    void runTeamForGroup(String groupId) {
        JSONObject group = groupById(groupId);
        if (group == null) return;
        if (!teamRunning.compareAndSet(false, true)) {
            pendingTeamGroupId.set(groupId);
            toast("🤖 AI mengetik… pesanmu antre dibalas sesudah putaran ini.");
            return;
        }
        stopRun.set(false);
        currentGroupId = groupId;
        if (tab.equals("Grup")) showTab("Grup");
        exec.execute(() -> {
          int responded = 0;
          try {
            java.util.List<JSONObject> members = new ArrayList<>();
            JSONArray keys = group.optJSONArray("members");
            if (keys != null) for (int i = 0; i < keys.length(); i++) {
                JSONObject e = employeeForMemberKey(keys.optString(i));
                if (e != null && !members.contains(e)) members.add(e);
            }
            // Routing dari pesan terakhir Bran pemilik.
            String ownerText = latestOwnerText(groupId);
            // latestOwnerText hanya mengambil pesan Bran pemilik; kata
            // kunci kalian/klian/semua dari AI tidak pernah masuk ke sini.
            boolean asksAll = Logic.asksAllMembers(ownerText, "owner");
            String[] memberNames = new String[members.size()];
            for (int i = 0; i < members.size(); i++)
                memberNames[i] = members.get(i).optString("name");
            java.util.Set<String> mentionedIds = new java.util.HashSet<>();
            for (int idx : Logic.mentionedNameIndexes(ownerText, memberNames))
                mentionedIds.add(members.get(idx).optString("id"));
            // Mention tertaut identitas tetap tepat walau nama diganti
            // sesudah pesan terkirim / sebelum putaran antre jalan.
            JSONArray ownerMentions = latestOwnerMentions(groupId);
            if (ownerMentions != null) for (int i = 0; i < ownerMentions.length(); i++) {
                JSONObject mention = ownerMentions.optJSONObject(i);
                if (mention == null) continue;
                JSONObject target = employeeById(mention.optString("employeeId"));
                if (target == null)
                    target = employeeForProfile(mention.optString("profileId"));
                if (target != null && members.contains(target))
                    mentionedIds.add(target.optString("id"));
            }
            // Mention eksplisit menang atas reply. Reply hanya mengarahkan
            // bila Bran tidak mention siapa pun dan tidak minta #semua.
            JSONObject replyTo = latestOwnerReplyTo(groupId);
            if (!asksAll && mentionedIds.isEmpty() && replyTo != null
                    && Logic.replyTargetsAi(replyTo.optString("senderKind"))) {
                JSONObject target = employeeById(replyTo.optString("senderId"));
                if (target == null)
                    target = employeeForProfile(replyTo.optString("senderId"));
                if (target == null)
                    target = employeeByName(replyTo.optString("who"));
                if (target != null && members.contains(target))
                    mentionedIds.add(target.optString("id"));
            }
            boolean mentionedAny = !mentionedIds.isEmpty();
            JSONObject admin = null;
            for (JSONObject e : members)
                if (isAdminEmployee(e)) { admin = e; break; }
            JSONObject fallback = null;
            if (admin == null) {
                for (JSONObject e : members) {
                    String key = null;
                    if (keys != null) for (int i = 0; i < keys.length(); i++) {
                        if (employeeForMemberKey(keys.optString(i)) == e) {
                            key = keys.optString(i); break;
                        }
                    }
                    if (key == null) key = Logic.memberKey("emp", e.optString("id"));
                    if (Logic.shouldReplyToOwner(memberMode(group, key),
                            apiStatusFor(e).equals("ready"), false)) {
                        fallback = e; break;
                    }
                }
                if (fallback == null && !members.isEmpty()) fallback = members.get(0);
            }
            java.util.Set<String> selectedIds = new java.util.HashSet<>();
            for (JSONObject e : members) {
                if (Logic.shouldRouteToMember(asksAll, mentionedAny,
                        mentionedIds.contains(e.optString("id")),
                        e == admin, admin != null, e == fallback))
                    selectedIds.add(e.optString("id"));
            }
            // Pertanyaan umum: Admin + satu pegawai paling relevan bila ada,
            // supaya jawaban sesuai kebutuhan tanpa semua bangun boros token.
            if (!asksAll && !mentionedAny && members.size() > 1
                    && !Logic.isGreetingMessage(ownerText)) {
                for (JSONObject e : members) {
                    if (selectedIds.contains(e.optString("id"))) continue;
                    if (Logic.relevantForGeneralQuestion(ownerText,
                            e.optString("role"), employeeSkillsLabel(e))) {
                        selectedIds.add(e.optString("id"));
                        break;
                    }
                }
            }
            // Admin dulu bila ikut menjawab, lalu anggota lain; sekali saja.
            java.util.List<JSONObject> order = new ArrayList<>();
            if (admin != null && selectedIds.contains(admin.optString("id")))
                order.add(admin);
            for (JSONObject e : members)
                if (selectedIds.contains(e.optString("id")) && !order.contains(e))
                    order.add(e);

            java.util.Set<String> repliedIds = new java.util.HashSet<>();
            java.util.List<String> mentionedFailures = new ArrayList<>();
            java.util.Map<String, Integer> chainDepth = new java.util.HashMap<>();
            java.util.Map<String, JSONObject> quotedFor = new java.util.HashMap<>();
            java.util.Set<String> delegatedIds = new java.util.HashSet<>();
            int attempted = 0;
            int held = 0;
            for (int orderIdx = 0; orderIdx < order.size(); orderIdx++) {
                JSONObject e = order.get(orderIdx);
                if (stopRun.get()) break;
                // Bran menyela dengan pesan baru: rantai AI berhenti,
                // pesan Bran diantrekan sebagai putaran berikutnya.
                if (orderIdx > 0 && !pendingTeamGroupId.get().isEmpty()) break;
                if (responded >= Logic.MAX_AI_REPLIES_PER_TURN) break;
                // Kunci anggota bisa emp: atau profile: tertaut.
                String key = null;
                if (keys != null) for (int i = 0; i < keys.length(); i++) {
                    JSONObject memberEmp = employeeForMemberKey(keys.optString(i));
                    if (memberEmp == e) { key = keys.optString(i); break; }
                }
                if (key == null) key = Logic.memberKey("emp", e.optString("id"));
                String empMode = memberMode(group, key);
                String status = apiStatusFor(e);
                boolean apiReady = status.equals("ready");
                boolean isMentioned = mentionedIds.contains(e.optString("id"))
                        || delegatedIds.contains(e.optString("id"));
                boolean adminClosing = e == admin
                        && chainDepth.getOrDefault(e.optString("id"), 0) >= 1;
                if (!Logic.shouldReplyToOwner(empMode, apiReady,
                        repliedIds.contains(e.optString("id")) && !adminClosing)) {
                    if ((isMentioned || asksAll) && e != admin)
                        mentionedFailures.add(Logic.adminFallbackExplanation(
                                e.optString("name"),
                                replyFailureReason(e, empMode, status)));
                    continue;
                }
                if (Logic.budgetReached(totalTokens(), store.db.optLong("budgetLimit", 100000))) {
                    if ((isMentioned || asksAll) && e != admin) {
                        mentionedFailures.add(Logic.adminFallbackExplanation(
                                e.optString("name"),
                                "batas token grup sudah tercapai"));
                    } else {
                        currentGroupId = groupId;
                        addChat("Sistem", "BUDGET", "Batas token tercapai, tim berhenti.", 0, 0, false);
                    }
                    held++;
                    break;
                }
                int usagePct = usagePercentOf(e);
                if (Logic.apiHeldByPercent(empTokens(e),
                        e.optLong("limit", 20000), usagePct)) {
                    if ((isMentioned || asksAll) && e != admin) {
                        mentionedFailures.add(Logic.adminFallbackExplanation(
                                e.optString("name"),
                                "ditahan di batas pemakaian " + usagePct
                                        + "% agar cadangan token tidak habis"));
                        held++;
                        continue;
                    }
                    currentGroupId = groupId;
                    addChatAi(e,
                            "Saya ditahan di batas " + usagePct + "% ("
                                    + Logic.formatTokenCount(Logic.effectiveTokenLimit(
                                            e.optLong("limit", 20000), usagePct))
                                    + " token) agar cadangan tidak habis. "
                                    + "Naikkan batas persen di Budget bila mau lanjut.",
                            0, 0, false);
                    held++;
                    continue;
                }
                attempted++;
                try {
                    boolean shortChat = Logic.isShortChat(ownerText)
                            && quotedFor.get(e.optString("id")) == null;
                    boolean heavyTask = Logic.isHeavyTask(ownerText);
                    // Media nyata dari pesan terakhir Bran untuk Gemini.
                    java.util.List<String> unsupportedMedia = new ArrayList<>();
                    java.util.List<AiClient.MediaPart> mediaParts =
                            shortChat ? new ArrayList<>()
                                    : mediaPartsForAi(
                                            latestOwnerAttachments(groupId),
                                            unsupportedMedia);
                    String prContext = Logic.prSocialContext(ownerText,
                            e.optString("importedMemory"),
                            store.str("sharedMemory"),
                            e.optString("memory"));
                    String system;
                    String prompt;
                    int maxTokens;
                    if (shortChat) {
                        // Sapaan/pesan pendek: prompt sangat ringkas,
                        // tanpa memori impor penuh dan tanpa daftar skill
                        // semua anggota, agar token jauh lebih hemat.
                        system = "Kamu " + e.optString("name") + " ("
                                + e.optString("role") + "), pegawai AI Bran "
                                + "di grup " + group.optString("name")
                                + ". Balas natural singkat maksimal 2 kalimat, "
                                + "jangan kaku, emoji maksimal satu."
                                + (asksAll ? " Bran memanggil kalian/klian/semua: beri pendapatmu sendiri sesuai peran/skill, jangan mengulang anggota lain." : "")
                                + prContext;
                        prompt = historyText(2, 200, 0);
                        maxTokens = 160;
                    } else {
                        StringBuilder memberSkills = new StringBuilder();
                        for (JSONObject member : members) {
                            if (memberSkills.length() > 0) memberSkills.append("; ");
                            memberSkills.append(member.optString("name"))
                                    .append(" [")
                                    .append(employeeSkillsCompactLabel(member))
                                    .append("]");
                        }
                        String instruction = e.optString("instruction");
                        if (instruction.length() > 400)
                            instruction = instruction.substring(0, 400);
                        system = instruction
                                + "\nKamu " + e.optString("name") + ", AI/pegawai anggota grup "
                                + group.optString("name")
                                + ". Bran pemilik/atasan adalah pengirim pesan terakhir dari pemilik; "
                                + "jangan mengaku sebagai Bran pemilik. "
                                + "Balas natural seperti teman kantor, jangan kaku, jangan membuka dengan 'Halo Bran, berikut...' berulang. "
                                + (asksAll ? "Bran memanggil kalian/klian/semua: beri pendapatmu sendiri sesuai peran/skill, singkat, jangan mengulang anggota lain. " : "")
                                + (isAdminEmployee(e)
                                    ? "Sebagai Admin/Koordinator, jawab langsung dan bagi tugas sesuai skill anggota: " + memberSkills
                                        + ". Pola hemat: satu pegawai narasi, satu visual/video/gambar, satu pemeriksa bila memang perlu; suruh tiap pegawai dengan mention persis #NamaPegawai dalam pesanmu, sistem memanggil hanya yang ditugaskan. Sesudah mereka lapor, gabungkan hasil jadi jawaban akhir untuk Bran. Jangan mention bila tugas bisa kamu selesaikan sendiri. "
                                    : "Skillmu: " + employeeSkillsCompactLabel(e)
                                        + ". Kerjakan bagian sesuai skillmu dan jangan mengulang jawaban anggota lain. Bila selesai/terhambat dan Admin yang menyuruhmu, balas dengan mention #"
                                        + (admin == null ? "Admin" : admin.optString("name"))
                                        + " agar Admin tahu; bila Bran yang menyuruhmu langsung, jawab ke Bran tanpa mention Admin. ")
                                + (Logic.wantsImage(ownerText)
                                    ? "Tugas ini membuat gambar: tulis judul + teks poster singkat per baris. Aplikasi merender gambar poster lokal ungu dari teksmu di HP; jangan mengaku gambar AI sinematik dan jangan menolak. "
                                    : "")
                                + (Logic.wantsVideo(ownerText)
                                    ? "Tugas ini membuat video: tulis judul + naskah slide singkat per baris. Aplikasi akan merender video animasi lokal MP4 dari naskahmu di HP; jangan mengaku video sinematik AI dan jangan menolak. "
                                    : "")
                                + (unsupportedMedia.isEmpty() ? ""
                                    : "Lampiran yang TIDAK bisa dikirim ke AI: "
                                            + String.join(", ", unsupportedMedia)
                                            + ". Jujur soal itu, jangan mengarang isinya. ")
                                + "Balas singkat jelas. " + Logic.chatFormatInstruction()
                                + prContext
                                + Logic.memoryForPrompt(e.optString("memory"),
                                        e.optString("importedMemory"),
                                        e.optString("importedMemorySource"));
                        prompt = shortHistoryText();
                        maxTokens = heavyTask ? 700 : 450;
                    }
                    typingName = e.optString("name");
                    runOnUiThread(() -> {
                        if (tab.equals("Grup") && groupId.equals(currentGroupId))
                            showTab("Grup");
                    });
                    boolean standby = empMode.equals("standby");
                    if (!shortChat) system += standby
                            ? "\nMode Siaga hemat: maksimal sekitar 90 kata."
                            : "\nMaksimal sekitar 140 kata kecuali tugas berat.";
                    AiClient.Result r = callEmployeeAi(e, system, prompt,
                            mediaParts, heavyTask, maxTokens);
                    long tokIn = r.usageExact ? r.tokIn : AiClient.estimateTokens(prompt);
                    long tokOut = r.usageExact ? r.tokOut : AiClient.estimateTokens(r.text);
                    e.put("tokIn", e.optLong("tokIn", 0) + tokIn);
                    e.put("tokOut", e.optLong("tokOut", 0) + tokOut);
                    e.put("usageExact", r.usageExact);
                    e.put("tokenUpdatedAt", System.currentTimeMillis());
                    if (!r.usageExact) e.put("estimated", true);
                    recordProviderTokens(e, r.providerUsed, tokIn, tokOut);
                    clearApiError(e, r.modelUsed);
                    currentGroupId = groupId;
                    JSONObject sent = addChatAiReply(e, r.text, tokIn, tokOut,
                            !r.usageExact, quotedFor.get(e.optString("id")));
                    if (sent != null && !r.providerUsed.isEmpty()) {
                        sent.put("providerUsed", r.providerUsed);
                        store.save();
                    }
                    repliedIds.add(e.optString("id"));
                    responded++;
                    typingName = "";
                    // Kantor hidup terbatas: Admin mention pegawai ->
                    // pegawai membalas (mengutip Admin) -> pegawai mention
                    // Admin -> Admin penutup sekali. Lalu berhenti.
                    int depth = chainDepth.getOrDefault(e.optString("id"), 0);
                    boolean branInterjected = !pendingTeamGroupId.get().isEmpty();
                    if (Logic.shouldContinueChain(depth, responded,
                            branInterjected)) {
                        for (int idx : Logic.explicitMentionIndexes(
                                r.text, memberNames)) {
                            JSONObject target = members.get(idx);
                            boolean adminClosingCall = target == admin
                                    && repliedIds.contains(target.optString("id"))
                                    && depth >= 1;
                            if (!Logic.shouldCallMentionedAi(target == e,
                                    repliedIds.contains(target.optString("id")),
                                    adminClosingCall, depth, responded,
                                    branInterjected)) continue;
                            // Sudah antre dan belum menjawab: dia tetap
                            // akan menjawab, jangan dobel.
                            if (order.contains(target)
                                    && !repliedIds.contains(target.optString("id")))
                                continue;
                            chainDepth.put(target.optString("id"), depth + 1);
                            quotedFor.put(target.optString("id"), sent);
                            delegatedIds.add(target.optString("id"));
                            order.add(target);
                        }
                    }
                    // Tugas video: render MP4 animasi lokal dari hasil
                    // pegawai/Admin, kirim sebagai gelembung video.
                    boolean videoTask = Logic.wantsVideo(ownerText)
                            || (quotedFor.get(e.optString("id")) != null
                                && Logic.wantsVideo(quotedFor
                                        .get(e.optString("id"))
                                        .optString("text")));
                    if (videoTask && !stopRun.get()
                            && pendingTeamGroupId.get().isEmpty()) {
                        typingName = e.optString("name") + " membuat video";
                        runOnUiThread(() -> {
                            if (tab.equals("Grup")
                                    && groupId.equals(currentGroupId))
                                showTab("Grup");
                        });
                        try {
                            File dir = new File(getCacheDir(), "media");
                            if (!dir.exists()) dir.mkdirs();
                            File tmp = new File(dir, "local-video-"
                                    + System.currentTimeMillis() + ".mp4");
                            String title = Logic.videoSlides(r.text).get(0);
                            LocalVideo.renderMp4(tmp, e.optString("name"),
                                    title, Logic.videoSlides(r.text));
                            byte[] bytes;
                            try (FileInputStream in = new FileInputStream(tmp);
                                 ByteArrayOutputStream outBytes =
                                         new ByteArrayOutputStream()) {
                                byte[] buf = new byte[8192]; int n;
                                while ((n = in.read(buf)) > 0)
                                    outBytes.write(buf, 0, n);
                                bytes = outBytes.toByteArray();
                            } finally { tmp.delete(); }
                            if (bytes.length > Logic.MAX_VIDEO_BYTES)
                                throw new Exception("video lokal terlalu besar");
                            JSONObject att = new JSONObject();
                            att.put("mediaId", store.writeMedia(bytes));
                            att.put("name", "video-" + e.optString("name")
                                    .replaceAll("[^A-Za-z0-9]+", "-") + ".mp4");
                            att.put("mime", "video/mp4");
                            att.put("kind", "video");
                            att.put("size", bytes.length);
                            att.put("excerpt", "");
                            currentGroupId = groupId;
                            JSONObject videoMsg = addChatAiReply(e,
                                    "🎬 Video animasi lokal dari "
                                            + e.optString("name") + ": " + title
                                            + "\nDibuat di HP dari naskah tugas, bukan video sinematik AI.",
                                    0, 0, false, sent);
                            if (videoMsg != null) {
                                videoMsg.put("type", "video");
                                videoMsg.put("attachment", att);
                                JSONArray atts = new JSONArray();
                                atts.put(att);
                                videoMsg.put("attachments", atts);
                                store.save();
                            }
                            responded++;
                        } catch (Exception videoError) {
                            currentGroupId = groupId;
                            addChatAi(e, "⚠️ Video lokal gagal dirender di HP ini: "
                                    + videoError.getMessage()
                                    + ". Naskahnya sudah saya kirim di pesan sebelumnya.",
                                    0, 0, false);
                        } finally {
                            typingName = "";
                        }
                    }
                    boolean imageTask = Logic.wantsImage(ownerText)
                            || (quotedFor.get(e.optString("id")) != null
                                && Logic.wantsImage(quotedFor
                                        .get(e.optString("id"))
                                        .optString("text")));
                    if (imageTask && !videoTask && !stopRun.get()
                            && pendingTeamGroupId.get().isEmpty()) {
                        typingName = e.optString("name") + " membuat gambar";
                        try {
                            byte[] bytes = renderLocalPoster(
                                    e.optString("name"),
                                    Logic.videoSlides(r.text));
                            JSONObject att = new JSONObject();
                            att.put("mediaId", store.writeMedia(bytes));
                            att.put("name", "gambar-" + e.optString("name")
                                    .replaceAll("[^A-Za-z0-9]+", "-") + ".png");
                            att.put("mime", "image/png");
                            att.put("kind", "photo");
                            att.put("size", bytes.length);
                            att.put("excerpt", "");
                            currentGroupId = groupId;
                            JSONObject imageMsg = addChatAiReply(e,
                                    "🖼 Gambar poster lokal dari "
                                            + e.optString("name") + ": "
                                            + Logic.videoSlides(r.text).get(0)
                                            + "\nDibuat di HP dari teks tugas.",
                                    0, 0, false, sent);
                            if (imageMsg != null) {
                                imageMsg.put("type", "photo");
                                imageMsg.put("attachment", att);
                                JSONArray atts = new JSONArray();
                                atts.put(att);
                                imageMsg.put("attachments", atts);
                                store.save();
                            }
                            responded++;
                        } catch (Exception imageError) {
                            currentGroupId = groupId;
                            addChatAi(e, "⚠️ Gambar lokal gagal dibuat: "
                                    + imageError.getMessage(), 0, 0, false);
                        } finally {
                            typingName = "";
                        }
                    }
                } catch (Exception ex) {
                    typingName = "";
                    // Error disimpan dan tampil sebagai kartu jelas di
                    // grup (bukan diam, bukan gelembung spam berulang).
                    recordApiError(e, ex);
                    if ((isMentioned || asksAll) && e != admin)
                        mentionedFailures.add(Logic.adminFallbackExplanation(
                                e.optString("name"),
                                "balasan API-nya error"
                                        + (ex.getMessage() == null ? ""
                                            : " (" + ex.getMessage() + ")")));
                    if (ex.getMessage() != null && ex.getMessage().contains("429")) break;
                }
                runOnUiThread(() -> { if (tab.equals("Grup") && groupId.equals(currentGroupId)) showTab("Grup"); });
            }
            // Anggota disebut gagal: Admin menjelaskan, anggota lain diam.
            if (!mentionedFailures.isEmpty() && admin != null
                    && !mentionedIds.contains(admin.optString("id"))) {
                currentGroupId = groupId;
                addChatAi(admin, String.join("\n\n", mentionedFailures),
                        0, 0, false);
                responded++;
            } else if (!mentionedFailures.isEmpty() && admin != null
                    && repliedIds.contains(admin.optString("id"))) {
                currentGroupId = groupId;
                addChatAi(admin, String.join("\n\n", mentionedFailures),
                        0, 0, false);
            }
            final int respondedCount = responded;
            final int attemptedCount = attempted;
            final int heldCount = held;
            runOnUiThread(() -> {
                if (tab.equals("Grup") && groupId.equals(currentGroupId)) showTab("Grup");
                if (respondedCount > 0) toast("✅ AI sudah membalas di grup");
                else if (attemptedCount > 0)
                    toast("⚠️ AI belum bisa membalas. Lihat kartu error di grup.");
                else if (heldCount > 0)
                    toast("⛔ AI ditahan batas token. Lihat Budget.");
                else toast("ℹ️ Belum ada AI API Siaga/Aktif yang bisa membalas. Lihat kartu status di grup.");
            });
          } finally {
            typingName = "";
            teamRunning.set(false);
            String pending = pendingTeamGroupId.getAndSet("");
            runOnUiThread(() -> {
                if (tab.equals("Grup") && groupId.equals(currentGroupId)) showTab("Grup");
                if (pending != null && !pending.isEmpty() && !stopRun.get())
                    runTeamForGroup(pending);
            });
          }
        });
    }
    void manualPrompt() {
        JSONObject group = currentGroup();
        java.util.List<String> names = new ArrayList<>();
        JSONArray keys = group == null ? null : group.optJSONArray("members");
        if (keys != null) for (int i = 0; i < keys.length(); i++) {
            String key = keys.optString(i);
            JSONObject e = key.startsWith("emp:") ? employeeById(Logic.memberId(key)) : null;
            if (key.startsWith("profile:") || (e != null && apiStatusFor(e).equals("manual")))
                names.add(memberName(key));
        }
        if (names.isEmpty()) names.add("Muse");
        String[] labels = names.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("👋 Minta Sapa / Relay")
                .setItems(labels, (d, which) -> manualPromptFor(labels[which]))
                .show();
    }
    JSONObject employeeByName(String name) {
        JSONArray emps = store.arr("employees");
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e != null && e.optString("name").equalsIgnoreCase(name)) return e;
        }
        return null;
    }
    void submitRelayAnswer(String name, String text) {
        String answer = text == null ? "" : text.trim();
        if (answer.isEmpty()) { toast("Tempel jawabannya dulu"); return; }
        JSONObject group = currentGroup();
        JSONObject member = employeeByName(name);
        if (member != null && group != null) {
            String key = Logic.memberKey("emp", member.optString("id"));
            if (isMember(group, key) && memberMode(group, key).equals("off")) {
                toast(name + " sedang Nonaktif di grup ini."); return;
            }
        }
        String prompt = pendingRelayPrompt;
        addChat(name, member == null ? "MANUAL" : member.optString("role"),
                answer, AiClient.estimateTokens(prompt),
                AiClient.estimateTokens(answer), true, "ai",
                member == null ? "" : member.optString("id"));
        if (member != null) {
            try {
                member.put("tokIn", member.optLong("tokIn", 0) + AiClient.estimateTokens(prompt));
                member.put("tokOut", member.optLong("tokOut", 0) + AiClient.estimateTokens(answer));
                member.put("estimated", true);
            } catch (Exception ignored) {}
            store.save();
        }
        pendingRelayName = ""; pendingRelayPrompt = "";
        toast("✅ Jawaban " + name + " terkirim ke grup");
        showTab("Grup");
    }
    void manualPromptFor(String selectedName) {
        JSONObject group = currentGroup();
        String prompt = Logic.greetingPrompt(selectedName,
                group == null ? "Grup Kantor AI" : group.optString("name"))
                + "\n\nKonteks grup (termasuk pesan Admin Muse dan anggota lain):\n"
                + historyText()
                + "\nBalas sebagai " + selectedName + ". Tulis jawabanmu saja. " + Logic.chatFormatInstruction();
        pendingRelayName = selectedName;
        pendingRelayPrompt = prompt;
        JSONObject emp = employeeByName(selectedName);
        JSONObject linked = emp == null ? null
                : profileById(emp.optString("linkedProfileId"));
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);
        form.addView(tv("Akun Muse biasa tidak bisa mengetik sendiri di grup. "
                + "Relay ini menghubungkan " + selectedName + " ke grup lewat 3 langkah. "
                + "Balasan otomatis tanpa salin-tempel perlu ⚡ Aktifkan Balasan API.",
                13, MUTED, false));
        Button step1 = bigBtn("1️⃣ Salin Pesan");
        step1.setOnClickListener(v -> copy("Pesan untuk " + selectedName, prompt));
        form.addView(step1);
        form.addView(tv("Pesan berisi sapaan + riwayat grup, jadi " + selectedName
                + " tahu konteks Admin Muse dan anggota lain.", 12, MUTED, false));
        Button step2 = bigBtn("2️⃣ Buka Akun " + selectedName);
        step2.setEnabled(linked != null);
        step2.setOnClickListener(v -> {
            copy("Pesan untuk " + selectedName, prompt);
            toast("Pesan tersalin. Tempel di akun " + selectedName
                    + ", kirim, salin jawabannya, lalu kembali ke sini.");
            openProfile(linked, linked.optString("url"));
        });
        form.addView(step2);
        if (linked == null) form.addView(tv("Akun WebView " + selectedName
                + " belum terhubung. Tambahkan lewat tab 👤 Akun, atau tempel jawaban manual di bawah.",
                12, RED, false));
        form.addView(fieldLabel("3️⃣ Tempel Jawaban ke Grup"));
        EditText answer = input("Tempel jawaban " + selectedName + " di sini…", "", false, true);
        form.addView(answer);
        ScrollView sv = new ScrollView(this); sv.addView(form);
        new AlertDialog.Builder(this)
                .setTitle("👋 Relay Manual — " + selectedName)
                .setView(sv)
                .setPositiveButton("➤ Kirim ke Grup", (d, w) ->
                        submitRelayAnswer(selectedName, answer.getText().toString()))
                .setNegativeButton("Nanti", (d, w) -> showTab("Grup"))
                .show();
    }
    void packetDialog() {
        JSONObject group = currentGroup();
        java.util.List<String> names = new ArrayList<>();
        names.add("Semua pegawai");
        JSONArray keys = group == null ? null : group.optJSONArray("members");
        if (keys != null) for (int i = 0; i < keys.length(); i++) names.add(memberName(keys.optString(i)));
        String[] labels = names.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("📦 Paket untuk siapa?")
                .setItems(labels, (d, which) -> {
                    String to = labels[which];
                    LinearLayout form = new LinearLayout(this);
                    form.setOrientation(LinearLayout.VERTICAL); form.setPadding(48, 24, 48, 24);
                    EditText title = input("Judul paket", "", false, false);
                    EditText body = input("Isi data", "", false, true);
                    form.addView(title); form.addView(body);
                    new AlertDialog.Builder(this).setTitle("Paket untuk " + to).setView(form)
                            .setPositiveButton("Kirim", (dd, w) -> {
                                String text = (title.getText().toString().trim().isEmpty() ? "" : title.getText().toString().trim() + "\n")
                                        + body.getText().toString().trim();
                                if (text.trim().isEmpty()) { toast("Isi paket dulu"); return; }
                                try {
                                    JSONObject m = new JSONObject();
                                    m.put("who", "Bran"); m.put("role", "ATASAN"); m.put("senderKind", "owner"); m.put("senderId", "owner"); m.put("to", to);
                                    m.put("type", "packet"); m.put("text", text);
                                    m.put("groupId", currentGroupId); m.put("at", System.currentTimeMillis());
                                    store.arr("chat").put(m); touchCurrentGroup();
                                } catch (Exception ignored) {}
                                store.save(); runTeam(); showTab("Grup"); toast("Paket terkirim ke " + to);
                            }).setNegativeButton("Batal", null).show();
                }).show();
    }
    void saveAttachment(JSONObject att) {
        pendingAttachment = att;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.setType(att.optString("mime", "application/octet-stream"));
        i.putExtra(Intent.EXTRA_TITLE, att.optString("name", "lampiran"));
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, 52);
    }

    // ---------- Budget ----------
    int usagePercentOf(JSONObject obj) {
        if (obj == null) return Logic.DEFAULT_USAGE_PERCENT;
        return Logic.normalizeUsagePercent(
                obj.optInt("usagePercentLimit", Logic.DEFAULT_USAGE_PERCENT));
    }

    String tokenUpdatedLabel(long at) {
        if (at <= 0) return "belum pernah diperbarui";
        return "terakhir diperbarui " + new java.text.SimpleDateFormat(
                "d MMM yyyy HH.mm", new java.util.Locale("id", "ID"))
                .format(new java.util.Date(at));
    }

    /** Pilihan batas persen ketuk; tersimpan per akun/pegawai. */
    LinearLayout usagePercentChoice(JSONObject primary, JSONObject mirror) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(tv("🎚️ Batas pemakaian — ketuk pilihan (default aman 90%)",
                13, DARK, true));
        int[] sel = {Logic.usagePercentIndex(usagePercentOf(primary))};
        box.addView(chipChoice(Logic.USAGE_PERCENT_LABELS, sel, 5, i -> {
            int pct = Logic.USAGE_PERCENT_LIMITS[i];
            try {
                primary.put("usagePercentLimit", pct);
                if (mirror != null) mirror.put("usagePercentLimit", pct);
            } catch (Exception ignored) {}
            store.save();
            toast("Batas pemakaian " + pct + "% tersimpan");
            showTab("Budget");
        }));
        return box;
    }

    void screenBudget() {
        content.addView(screenTitle("💰 Budget"));
        long limit = store.db.optLong("budgetLimit", 100000);
        long total = totalTokens();
        LinearLayout head = card();
        head.setBackground(blueGradient(28));
        head.addView(tv("Total Token Grup", 14, Color.rgb(191, 219, 254), true));
        head.addView(tv(total + " / " + limit + " token", 27, Color.WHITE, true));
        head.addView(tv("Sisa " + Math.max(0, limit - total) + "  •  "
                + Logic.percentUsed(total, limit) + "% terpakai", 14, Color.WHITE, false));
        head.addView(progress(total, limit));
        content.addView(head);

        content.addView(tv("👤 Token per Akun", 17, DARK, true));
        content.addView(tv("Akun baru otomatis muncul di sini. "
                + "API: otomatis dari usage provider. Akun WebView biasa "
                + "(mis. Muse) tidak dibaca otomatis dan sesi/cookie tidak "
                + "di-scraping: perbarui manual dari Pengaturan layanan itu.",
                12, MUTED, false));
        JSONArray emps = store.arr("employees");
        JSONArray profiles = store.arr("profiles");
        java.util.Set<String> linkedEmployeeIds = new java.util.HashSet<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject profile = profiles.optJSONObject(i);
            if (profile == null) continue;
            JSONObject linked = employeeForProfile(profile.optString("id"));
            if (linked != null) linkedEmployeeIds.add(linked.optString("id"));
            boolean api = linked != null
                    && !linked.optString("provider", "manual").equals("manual");
            long used;
            long acctLimit;
            long updatedAt;
            if (api) {
                used = empTokens(linked);
                acctLimit = linked.optLong("acctLimit", 20000);
                updatedAt = linked.optLong("tokenUpdatedAt", 0);
            } else {
                used = profile.optLong("manualTokUsed", 0);
                acctLimit = profile.optLong("manualTokLimit", 0);
                updatedAt = profile.optLong("manualTokUpdatedAt", 0);
            }
            int pct = usagePercentOf(profile.has("usagePercentLimit")
                    ? profile : linked);
            long effective = Logic.effectiveTokenLimit(acctLimit, pct);
            LinearLayout c = card();
            LinearLayout cardHead = new LinearLayout(this);
            cardHead.setOrientation(LinearLayout.HORIZONTAL);
            cardHead.setGravity(Gravity.CENTER_VERTICAL);
            cardHead.addView(avatarForProfile(profile, false));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(tv(profile.optString("name"), 17, DARK, true));
            texts.addView(tv(serviceIcon(profile.optString("service")) + " "
                    + profile.optString("service")
                    + (linked == null ? "" : " • " + linked.optString("role")),
                    13, MUTED, false));
            cardHead.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            c.addView(cardHead);
            c.addView(pillFlow(pill(Logic.budgetSourceLabel(profile.optString("service"),
                            api, linked != null && linked.optBoolean("usageExact", false)),
                    api ? PILL_GREEN_BG : PILL_AMBER_BG,
                    api ? GREEN : AMBER_TEXT),
                    linkedPill(linkedEmployeeLabel(profile))));
            if (acctLimit > 0) {
                c.addView(tv("⚡ Terpakai " + Logic.formatTokenCount(used)
                        + " / " + Logic.formatTokenCount(acctLimit) + " token ("
                        + Logic.percentUsed(used, acctLimit) + "%)", 14, DARK, true));
                c.addView(progress(used, acctLimit));
                c.addView(tv("Sisa " + Logic.formatTokenCount(
                                Logic.tokenRemaining(used, acctLimit))
                        + " • Batas efektif " + pct + "% = "
                        + Logic.formatTokenCount(effective) + " token"
                        + " • Cadangan " + Logic.formatTokenCount(
                                Logic.tokenReserve(acctLimit, pct)) + " token",
                        13, MUTED, false));
                int warn = Logic.usageWarningLevel(used, acctLimit, pct);
                if (warn == 2)
                    c.addView(tv(api
                            ? "⛔ Sudah mencapai batas " + pct
                                + "%: pegawai API ditahan agar cadangan tidak habis."
                            : "⛔ Sudah melewati batas " + pct
                                + "%: hati-hati, cadangan token mulai terpakai.",
                            13, RED, true));
                else if (warn == 1)
                    c.addView(tv("⚠️ Mendekati batas " + pct + "% (sisa ke batas "
                            + Logic.formatTokenCount(Math.max(0, effective - used))
                            + " token).", 13, AMBER_TEXT, true));
            } else {
                c.addView(tv(api
                        ? "Belum ada usage API tercatat."
                        : "Belum ada angka token manual. Ketuk Perbarui Token "
                            + "dan isi dari Pengaturan " + profile.optString("service") + ".",
                        13, MUTED, false));
            }
            String reset = profile.optString("manualTokReset");
            c.addView(tv("🕒 " + tokenUpdatedLabel(updatedAt)
                    + (!api && !reset.isEmpty() ? " • Reset: " + reset : ""),
                    12, MUTED, false));
            if (linked != null
                    && !providerTokensLabel(linked).isEmpty())
                c.addView(tv("🧩 " + providerTokensLabel(linked),
                        12, MUTED, false));
            c.addView(usagePercentChoice(profile, linked));
            // Bar token akun Muse asli: manual dari Pengaturan Umum,
            // tetap tampil walau pegawai tertaut memakai API gabungan.
            boolean museAccount = profile.optString("service")
                    .equalsIgnoreCase("Muse")
                    || profile.optString("service")
                            .equalsIgnoreCase("Claude");
            if (api && museAccount) {
                long manualUsed = profile.optLong("manualTokUsed", 0);
                long manualLimit = profile.optLong("manualTokLimit", 0);
                c.addView(tv("🤖 Bar token " + profile.optString("service")
                        + " asli (manual dari Pengaturan Umum)",
                        13, DARK, true));
                if (manualLimit > 0) {
                    c.addView(tv("Terpakai "
                            + Logic.formatTokenCount(manualUsed) + " / "
                            + Logic.formatTokenCount(manualLimit)
                            + " token (" + Logic.percentUsed(
                                    manualUsed, manualLimit) + "%)",
                            13, MUTED, false));
                    c.addView(progress(manualUsed, manualLimit));
                    String manualReset = profile.optString("manualTokReset");
                    c.addView(tv("🕒 " + tokenUpdatedLabel(
                            profile.optLong("manualTokUpdatedAt", 0))
                            + (manualReset.isEmpty() ? ""
                                    : " • Reset: " + manualReset),
                            12, MUTED, false));
                } else {
                    c.addView(tv("Belum diisi. Ketuk Perbarui Token dan "
                            + "salin angka dari Pengaturan Umum akun "
                            + profile.optString("name") + ".",
                            12, MUTED, false));
                }
            }
            if (!api || museAccount) {
                Button update = bigBtn("✋ Perbarui Token"
                        + (museAccount ? " " + profile.optString("service")
                                : ""));
                update.setOnClickListener(v -> manualTokenDialog(profile));
                c.addView(update);
            }
            content.addView(c);
        }
        // Pegawai API/manual tanpa akun tertaut.
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e == null || !visibleEmployee(e)
                    || linkedEmployeeIds.contains(e.optString("id"))) continue;
            if (!e.optString("linkedProfileId").isEmpty()
                    && profileById(e.optString("linkedProfileId")) != null) continue;
            boolean api = !e.optString("provider", "manual").equals("manual");
            long used = empTokens(e);
            long acctLimit = e.optLong("acctLimit", 20000);
            int pct = usagePercentOf(e);
            LinearLayout c = card();
            LinearLayout cardHead = new LinearLayout(this);
            cardHead.setOrientation(LinearLayout.HORIZONTAL);
            cardHead.setGravity(Gravity.CENTER_VERTICAL);
            cardHead.addView(avatarForEmployee(e, false));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(tv(e.optString("name"), 17, DARK, true));
            texts.addView(tv(e.optString("role") + " • " + providerLabel(e),
                    13, MUTED, false));
            cardHead.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            c.addView(cardHead);
            c.addView(pillFlow(pill(Logic.budgetSourceLabel(e.optString("role"), api,
                            e.optBoolean("usageExact", false)),
                    api ? PILL_GREEN_BG : PILL_AMBER_BG,
                    api ? GREEN : AMBER_TEXT),
                    linkedPill(linkedAccountLabel(e))));
            c.addView(tv("⚡ Terpakai " + Logic.formatTokenCount(used)
                    + " / " + Logic.formatTokenCount(acctLimit) + " token ("
                    + Logic.percentUsed(used, acctLimit) + "%)", 14, DARK, true));
            c.addView(progress(used, acctLimit));
            c.addView(tv("Sisa " + Logic.formatTokenCount(
                            Logic.tokenRemaining(used, acctLimit))
                    + " • Batas efektif " + pct + "% = "
                    + Logic.formatTokenCount(Logic.effectiveTokenLimit(acctLimit, pct))
                    + " token • Cadangan " + Logic.formatTokenCount(
                            Logic.tokenReserve(acctLimit, pct)) + " token",
                    13, MUTED, false));
            int warn = Logic.usageWarningLevel(used, acctLimit, pct);
            if (warn == 2)
                c.addView(tv(api
                        ? "⛔ Sudah mencapai batas " + pct + "%: pegawai API ditahan."
                        : "⛔ Sudah melewati batas " + pct + "%: hati-hati cadangan terpakai.",
                        13, RED, true));
            else if (warn == 1)
                c.addView(tv("⚠️ Mendekati batas " + pct + "%.",
                        13, AMBER_TEXT, true));
            c.addView(tv("🕒 " + tokenUpdatedLabel(e.optLong("tokenUpdatedAt", 0)),
                    12, MUTED, false));
            if (!providerTokensLabel(e).isEmpty())
                c.addView(tv("🧩 " + providerTokensLabel(e),
                        12, MUTED, false));
            c.addView(usagePercentChoice(e, null));
            content.addView(c);
        }
        if (profiles.length() == 0) {
            content.addView(emptyCard("💰", "Belum ada akun di Budget",
                    "Akun yang Bran masukkan otomatis muncul di sini, "
                            + "lengkap dengan token masing-masing akun."));
        }

        content.addView(tv("💬 Token per Grup", 17, DARK, true));
        JSONArray groups = sortedGroups();
        for (int i = 0; i < groups.length(); i++) {
            JSONObject g = groups.optJSONObject(i);
            if (g == null) continue;
            long groupTokens = 0;
            JSONArray chat = store.arr("chat");
            for (int j = 0; j < chat.length(); j++) {
                JSONObject m = chat.optJSONObject(j);
                if (m != null && g.optString("id").equals(m.optString("groupId")))
                    groupTokens += m.optLong("tokIn", 0) + m.optLong("tokOut", 0);
            }
            LinearLayout gc = card();
            gc.addView(tv("👥 " + g.optString("name") + "  •  ⚡ " + groupTokens + " token", 15, DARK, true));
            content.addView(gc);
        }
        LinearLayout settings = card();
        settings.addView(tv("Batas Token", 16, DARK, true));
        EditText lim = input("Batas token grup", String.valueOf(limit), false, false);
        lim.setInputType(InputType.TYPE_CLASS_NUMBER);
        settings.addView(lim);
        Button save = btn("Simpan", true);
        save.setOnClickListener(v -> {
            try { store.put("budgetLimit", Long.parseLong(lim.getText().toString().trim())); }
            catch (Exception ignored) {}
            showTab("Budget");
        });
        Button reset = btn("Reset", false);
        reset.setOnClickListener(v -> confirm("Reset token?",
                "Hitungan token kembali ke 0.",
                () -> {
                    for (int i = 0; i < emps.length(); i++) {
                        JSONObject e = emps.optJSONObject(i);
                        if (e == null) continue;
                        try { e.put("tokIn", 0); e.put("tokOut", 0); e.put("estimated", false); }
                        catch (Exception ignored) {}
                    }
                    store.save();
                    showTab("Budget");
                }));
        settings.addView(row(save, reset));
        Button stop = dangerBtn("⏹ Berhenti");
        stop.setOnClickListener(v -> {
            stopRun.set(true);
            toast("AI dihentikan");
        });
        settings.addView(stop);
        content.addView(settings);
    }

    /** Isi angka token akun WebView manual dari Pengaturan layanannya. */
    void manualTokenDialog(JSONObject profile) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);
        form.addView(tv("Isi dari Pengaturan " + profile.optString("service")
                + " di akun " + profile.optString("name")
                + ". Aplikasi tidak membaca pengaturan itu otomatis dan "
                + "tidak mengambil sesi/cookie akun.", 13, MUTED, false));
        EditText used = input("Token terpakai, mis. 12500",
                profile.optLong("manualTokUsed", 0) > 0
                        ? String.valueOf(profile.optLong("manualTokUsed", 0)) : "",
                false, false);
        used.setInputType(InputType.TYPE_CLASS_NUMBER);
        form.addView(fieldLabel("Token terpakai"));
        form.addView(used);
        long currentLimit = profile.optLong("manualTokLimit", 0);
        int limitSelIdx = 1;
        for (int i = 0; i < Logic.MANUAL_TOKEN_LIMITS.length; i++)
            if (Logic.MANUAL_TOKEN_LIMITS[i] == currentLimit) limitSelIdx = i;
        int[] limitSel = {limitSelIdx};
        form.addView(fieldLabel("Batas token — pilihan cepat"));
        form.addView(chipChoice(Logic.MANUAL_TOKEN_LIMIT_LABELS, limitSel, 3, null));
        EditText limitManual = input("Atau batas manual, mis. 75000 (kosong = pilihan cepat)",
                currentLimit > 0
                        && java.util.Arrays.binarySearch(
                                Logic.MANUAL_TOKEN_LIMITS, currentLimit) < 0
                        ? String.valueOf(currentLimit) : "", false, false);
        limitManual.setInputType(InputType.TYPE_CLASS_NUMBER);
        form.addView(limitManual);
        String[] resetLabels = {"Hari ini", "Besok", "Minggu depan", "Bulan depan"};
        int[] resetSel = {-1};
        EditText reset = input("Reset, mis. 23 Des 2026 08.00 / tiap Senin",
                profile.optString("manualTokReset"), false, false);
        form.addView(fieldLabel("Reset — pilihan cepat atau ketik manual"));
        form.addView(chipChoice(resetLabels, resetSel, 4,
                i -> reset.setText(resetLabels[i])));
        form.addView(reset);
        ScrollView sv = new ScrollView(this);
        sv.addView(form);
        new AlertDialog.Builder(this)
                .setTitle("✋ Perbarui Token " + profile.optString("name"))
                .setView(sv)
                .setPositiveButton("Simpan", (d, w) -> {
                    try {
                        long usedValue = used.getText().toString().trim().isEmpty()
                                ? 0 : Long.parseLong(used.getText().toString().trim());
                        long limitValue = limitManual.getText().toString().trim().isEmpty()
                                ? Logic.MANUAL_TOKEN_LIMITS[limitSel[0]]
                                : Long.parseLong(limitManual.getText().toString().trim());
                        profile.put("manualTokUsed", Math.max(0, usedValue));
                        profile.put("manualTokLimit", Math.max(0, limitValue));
                        profile.put("manualTokReset", reset.getText().toString().trim());
                        profile.put("manualTokUpdatedAt", System.currentTimeMillis());
                        if (!profile.has("usagePercentLimit"))
                            profile.put("usagePercentLimit",
                                    Logic.DEFAULT_USAGE_PERCENT);
                    } catch (Exception e) {
                        toast("Angka token belum benar, cek lagi ya");
                        return;
                    }
                    store.save();
                    toast("✅ Token " + profile.optString("name") + " diperbarui manual");
                    showTab("Budget");
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    String serviceIcon(String service) {
        for (int i = 0; i < SERVICES.length; i++) {
            if (SERVICES[i][0].equalsIgnoreCase(service)) return SERVICE_ICONS[i];
        }
        return "👤";
    }

    // ---------- Akun ----------
    void screenAkun() {
        content.addView(screenTitle("👤 Akun AI"));
        content.addView(tv("Kartu akunmu dengan sesi login tersimpan. "
                + "Ketuk ⋮ untuk Ubah Mode, Edit, atau Hapus.",
                13, MUTED, false));

        Button add = bigBtn("+  Tambah Akun");
        add.setOnClickListener(v -> chooseService());
        content.addView(add);

        JSONArray profiles = store.arr("profiles");
        if (profiles.length() == 0) {
            content.addView(emptyCard("👤", "Belum ada akun",
                    "Tambahkan akun AI pertamamu lewat tombol di atas. "
                            + "Sesinya tersimpan terpisah dan aman di HP ini."));
        }
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject p = profiles.optJSONObject(i);
            if (p == null) continue;
            final int idx = i;
            LinearLayout c = card();
            Button dots = btn("⋮", false);
            dots.setTextSize(20);
            dots.setOnClickListener(v -> accountMenu(p, idx));
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.addView(avatarForProfile(p, false));
            TextView name = tv(p.optString("name") + "\n" + p.optString("service"), 19, DARK, true);
            name.setMaxLines(2);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            head.addView(name, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            head.addView(dots);
            c.addView(head);
            c.addView(pillFlow(
                    pill(modeLabel(p),
                            modeOf(p).equals("off") ? PILL_RED_BG
                                    : PILL_GREEN_BG,
                            modeOf(p).equals("off") ? RED : GREEN),
                    pill("🔐 Sesi tersimpan", PILL_BLUE_BG, BLUE),
                    linkedPill(linkedEmployeeLabel(p))));
            JSONObject linkedEmployee = employeeForProfile(
                    p.optString("id"));
            if (linkedEmployee != null)
                c.addView(tv(importedMemoryStatus(linkedEmployee), 12,
                        linkedEmployee.optString("importedMemory")
                                .trim().isEmpty() ? MUTED : GREEN, false));
            Button importMemory = btn("🧠 Impor Memori Akun Ini", false);
            importMemory.setOnClickListener(v -> {
                JSONObject emp = ensureLinkedEmployee(p);
                if (emp == null) {
                    toast("Pegawai tertaut tidak bisa dibuat.");
                    return;
                }
                store.save();
                importMemoryDialog(emp);
            });
            c.addView(importMemory);
            Button open = bigBtn("Buka ➜");
            open.setOnClickListener(v -> openProfile(p, p.optString("url")));
            c.addView(open);
            content.addView(c);
        }
    }

    void accountMenu(JSONObject p, int idx) {
        // Hanya tiga pilihan, berwarna dan berikon.
        String[][] items = {
                {"🎚️", "Ubah Mode", "#7C3AED", "#F5F3FF"},
                {"✏️", "Edit", "#16A34A", "#F0FDF4"},
                {"🗑️", "Hapus", "#DC2626", "#FEF2F2"}
        };
        showStyledMenu(p.optString("name"), items, which -> {
            if (which == 0) chooseMode(p, () -> showTab("Akun"));
            else if (which == 1) {
                profileReturnTab = "Akun";
                editProfile(idx);
            } else confirm("Hapus akun ini?",
                    p.optString("name") + " dihapus dari aplikasi"
                            + (p.optString("profileName").isEmpty() ? "" :
                               " beserta sesi loginnya di HP ini")
                            + ". Akun aslinya tidak ikut terhapus.",
                    () -> {
                        String pn = p.optString("profileName");
                        if (!pn.isEmpty() && ProfileBrowserActivity.multiProfileSupported()) {
                            try {
                                androidx.webkit.ProfileStore.getInstance().deleteProfile(pn);
                            } catch (Throwable ignored) {}
                        }
                        removeMembership(Logic.memberKey("profile", p.optString("id")));
                        store.arr("profiles").remove(idx);
                        store.save();
                        showTab("Akun");
                    });
        });
    }

    // ---------- Tambah Akun: pilihan opsi visual ----------
    void chooseService() {
        showTab("Tambah");
    }

    void screenTambahAkun() {
        content.addView(screenTitle("➕ Tambah Akun"));
        content.addView(tv("Pilih layanan:", 15, MUTED, false));

        int total = SERVICES.length + 1; // + Custom
        for (int start = 0; start < total; start += 3) {
            LinearLayout gridRow = new LinearLayout(this);
            gridRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 3; col++) {
                int i = start + col;
                if (i >= total) {
                    gridRow.addView(new View(this), new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                    continue;
                }
                final int which = i;
                boolean custom = i == SERVICES.length;
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                tile.setBackground(glassCard(26));
                tile.setPadding(dp(8), dp(16), dp(8), dp(14));
                tile.setElevation(dp(6));
                tile.setClickable(true);
                tile.setFocusable(true);
                TextView icon = tv(custom ? "➕" : SERVICE_ICONS[i], 30, DARK, false);
                icon.setGravity(Gravity.CENTER);
                icon.setBackground(softRound(SURFACE_SOFT, 999, 0));
                icon.setLayoutParams(new LinearLayout.LayoutParams(dp(58), dp(58)));
                TextView label = tv(custom ? "Custom" : SERVICES[i][0], 15, DARK, true);
                label.setGravity(Gravity.CENTER);
                tile.addView(icon);
                tile.addView(label);
                tile.setOnClickListener(v -> {
                    if (custom) editProfile(-1);
                    else addServiceAccount(which);
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                lp.setMargins(dp(5), dp(5), dp(5), dp(5));
                gridRow.addView(tile, lp);
            }
            content.addView(gridRow);
        }
    }

    void addServiceAccount(int which) {
        try {
            JSONObject p = new JSONObject();
            int count = 1;
            JSONArray profiles = store.arr("profiles");
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject q = profiles.optJSONObject(i);
                if (q != null && q.optString("service").equals(SERVICES[which][0])) count++;
            }
            p.put("name", SERVICES[which][0] + " " + count);
            p.put("service", SERVICES[which][0]);
            p.put("url", SERVICES[which][1]);
            p.put("signupUrl", SERVICES[which][2]);
            p.put("id", java.util.UUID.randomUUID().toString());
            p.put("profileName", "acct_" + p.optString("id").replace("-", ""));
            p.put("on", true);
            p.put("mode", "standby");
            p.put("lastUrl", "");
            profiles.put(p);
            // Pegawai tidak dibuat otomatis; Bran membuatnya lewat
            // tombol Tambah Pegawai, atau saat akun masuk grup/API.
            if (Logic.autoCreateEmployeeOnAccountAdd()) ensureLinkedEmployee(p);
            store.save();
            showTab("Akun");
            new AlertDialog.Builder(this)
                    .setTitle("✅ " + p.optString("name"))
                    .setPositiveButton("Buka / Login", (dd, ww) -> openProfile(p, p.optString("url")))
                    .setNegativeButton("Nanti", null)
                    .show();
        } catch (Exception e) {
            errorDialog("Akun", e);
        }
    }

    void editProfile(int idx) {
        JSONArray profiles = store.arr("profiles");
        JSONObject p = idx >= 0 ? profiles.optJSONObject(idx) : new JSONObject();
        String oldName = p.optString("name");
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 16, 48, 16);
        EditText name = input("Nama akun, mis. Muse 1", p.optString("name"), false, false);
        EditText service = input("Nama layanan, mis. Groq Console", p.optString("service"), false, false);
        EditText url = input("URL masuk HTTPS, mis. https://console.groq.com", p.optString("url"), false, false);
        EditText signup = input("URL daftar HTTPS (kosong = sama dengan URL masuk)", p.optString("signupUrl"), false, false);
        form.addView(fieldLabel("Nama akun"));
        form.addView(name);
        String[] emojiSel = {Logic.normalizeAvatarEmoji(p.optString("avatarEmoji"),
                serviceIcon(p.optString("service")))};
        int[] colorSel = {Logic.avatarColorIndex(
                (int) p.optLong("avatarColor", Logic.AVATAR_COLORS[0]))};
        String[] photoSel = {p.optString("avatarPhotoB64")};
        form.addView(avatarEditor(p, serviceIcon(p.optString("service")),
                emojiSel, colorSel, photoSel));
        if (idx < 0) {
            // Akun Custom baru: layanan/URL diisi sekali saat dibuat.
            // Edit akun yang sudah ada hanya foto profil + nama; URL
            // layanan tersimpan internal dan tidak ditampilkan.
            form.addView(fieldLabel("Layanan"));
            form.addView(service);
            form.addView(fieldLabel("URL masuk"));
            form.addView(url);
            form.addView(fieldLabel("URL daftar"));
            form.addView(signup);
        }
        ScrollView sv = new ScrollView(this);
        sv.addView(form);

        new AlertDialog.Builder(this)
                .setTitle(idx >= 0 ? "✏️ Edit Akun" : "Akun Custom")
                .setView(sv)
                .setPositiveButton("Simpan", (d, w) -> {
                    if (name.getText().toString().trim().isEmpty()) {
                        toast("Nama akun wajib diisi"); return;
                    }
                    String u = idx < 0 ? url.getText().toString().trim()
                            : p.optString("url");
                    if (idx < 0 && !Logic.isHttps(u)) {
                        toast("Tautan HTTP tidak aman dihentikan. Gunakan HTTPS.");
                        return;
                    }
                    String suCheck = idx < 0 ? signup.getText().toString().trim() : "";
                    if (!suCheck.isEmpty() && !Logic.isHttps(suCheck)) {
                        toast("URL daftar juga harus HTTPS."); return;
                    }
                    try {
                        p.put("name", name.getText().toString().trim());
                        if (idx < 0) {
                            p.put("service", service.getText().toString().trim());
                            p.put("url", u);
                            p.put("signupUrl", suCheck.isEmpty() ? u : suCheck);
                        }
                        // Akun lama: service/url/signupUrl internal tidak
                        // ditampilkan dan tidak diubah dari form edit ini.
                        p.put("avatarEmoji", emojiSel[0]);
                        p.put("avatarColor", Logic.avatarColorAt(colorSel[0]));
                        p.put("avatarPhotoB64", photoSel[0]);
                        if (p.optString("profileName").isEmpty() && idx < 0) {
                            p.put("id", java.util.UUID.randomUUID().toString());
                            p.put("profileName", "acct_" + p.optString("id").replace("-", ""));
                        }
                        if (!p.has("on")) p.put("on", true);
                        if (p.optString("mode").isEmpty()) p.put("mode", "standby");
                        if (!p.has("usagePercentLimit"))
                            p.put("usagePercentLimit", Logic.DEFAULT_USAGE_PERCENT);
                        if (idx < 0) profiles.put(p);
                    } catch (Exception ignored) {}
                    // Pegawai tertaut ikut avatar; nama pegawai hanya ikut
                    // bila sebelumnya sama dengan nama akun lama (nama
                    // khusus seperti Muse Admin tidak ditimpa).
                    JSONObject linked = employeeForProfile(p.optString("id"));
                    if (linked != null) {
                        try {
                            linked.put("avatarEmoji", emojiSel[0]);
                            linked.put("avatarColor", Logic.avatarColorAt(colorSel[0]));
                            linked.put("avatarPhotoB64", photoSel[0]);
                            if (linked.optString("name").equals(oldName))
                                linked.put("name", p.optString("name"));
                        } catch (Exception ignored) {}
                    }
                    store.save();
                    toast("✅ " + p.optString("name") + " tersimpan");
                    showTab(profileReturnTab);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    void openProfile(JSONObject p, String url) {
        try {
            p.put("lastUrl", url);
            p.put("lastOpenedAt", System.currentTimeMillis());
        } catch (Exception ignored) {}
        store.save();
        String profileName = p.optString("profileName");
        if (!profileName.isEmpty()) {
            if (ProfileBrowserActivity.multiProfileSupported()) {
                Intent i = new Intent(this, ProfileBrowserActivity.class);
                i.putExtra("name", p.optString("name"));
                i.putExtra("url", url);
                i.putExtra("profileName", profileName);
                startActivityForResult(i, 55);
                return;
            }
            // Tidak diam-diam berbagi sesi: Bran memilih sendiri jalur cadangan.
            new AlertDialog.Builder(this)
                    .setTitle("Profil WebView dinamis belum didukung")
                    .setMessage("Penyedia WebView HP ini belum mendukung profil dinamis, jadi sesi tiap akun "
                            + "belum bisa dipisah tanpa batas. Perbarui Android System WebView/Chrome agar tanpa batas. "
                            + "Sementara itu akun ini bisa dibuka lewat slot lama cadangan (10 slot, bisa berbagi sesi "
                            + "dengan akun lama di slot yang sama), atau dibatalkan.")
                    .setPositiveButton("Pakai slot cadangan", (d, w) -> {
                        int slot = Math.abs(profileName.hashCode()) % 10;
                        try { p.put("fallbackSlot", slot); } catch (Exception ignored) {}
                        store.save();
                        openLegacySlot(p, url, slot);
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            return;
        }
        // Profil lama v1.5: tetap slot lamanya agar sesi login tidak hilang.
        openLegacySlot(p, url, Math.max(0, Math.min(9, p.optInt("slot", 0))));
    }

    void openLegacySlot(JSONObject p, String url, int slot) {
        Class<?>[] slots = {
                ProfileBrowserActivity.Slot0.class, ProfileBrowserActivity.Slot1.class,
                ProfileBrowserActivity.Slot2.class, ProfileBrowserActivity.Slot3.class,
                ProfileBrowserActivity.Slot4.class, ProfileBrowserActivity.Slot5.class,
                ProfileBrowserActivity.Slot6.class, ProfileBrowserActivity.Slot7.class,
                ProfileBrowserActivity.Slot8.class, ProfileBrowserActivity.Slot9.class
        };
        Intent i = new Intent(this, slots[slot]);
        i.putExtra("name", p.optString("name"));
        i.putExtra("url", url);
        startActivityForResult(i, 55);
    }

    // ---------- Brankas ----------
    void screenBrankas() {
        content.addView(screenTitle("🔐 Brankas"));

        if (!vaultUnlocked) {
            boolean hasLegacyPin = !store.str("pinHash").isEmpty();
            boolean migrated = "device".equals(store.str("vaultAuthMode"));
            boolean deviceSecure = isDeviceSecure();
            String decision = Logic.vaultAuthDecision(
                    hasLegacyPin, deviceSecure, migrated);
            LinearLayout hero = card();
            hero.setBackground(blueGradient(28));
            TextView fingerIcon = tv("👆", 46, Color.WHITE, false);
            fingerIcon.setGravity(Gravity.CENTER);
            hero.addView(fingerIcon);
            TextView locked = tv("Brankas Terkunci", 22, Color.WHITE, true);
            locked.setGravity(Gravity.CENTER);
            hero.addView(locked);
            TextView sub = tv("Buka pakai sidik jari atau PIN/pola/kata sandi "
                    + "kunci layar HP Bran. Tidak perlu membuat PIN brankas "
                    + "baru, dan sidik jari/kata sandi HP tidak disimpan aplikasi.",
                    13, Color.WHITE, false);
            sub.setGravity(Gravity.CENTER);
            hero.addView(sub);
            content.addView(hero);

            LinearLayout c = card();
            if (decision.equals("need_lock_screen")) {
                c.addView(tv("⚠️ HP ini belum punya kunci layar", 16, DARK, true));
                c.addView(tv("Aktifkan dulu di Pengaturan HP: Keamanan / "
                        + "Kunci layar, lalu buat PIN, pola, atau kata sandi "
                        + "(sidik jari boleh ditambahkan). Sesudah itu kembali "
                        + "ke sini dan ketuk Buka Brankas.", 14, MUTED, false));
                Button settings = bigBtn("⚙️ Buka Pengaturan Keamanan HP");
                settings.setOnClickListener(v -> {
                    try {
                        startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
                    } catch (Exception e) {
                        toast("Buka Pengaturan HP > Keamanan > Kunci layar");
                    }
                });
                c.addView(settings);
            } else {
                if (decision.equals("legacy_migrate")) {
                    c.addView(tv("🔄 Migrasi brankas lama", 16, DARK, true));
                    c.addView(tv("Brankas lama masih memakai PIN aplikasi. "
                            + "Isinya tidak dihapus. Buka sekali dengan "
                            + "autentikasi HP di bawah (atau PIN lama sekali "
                            + "saja), sesudah itu brankas selalu memakai "
                            + "sidik jari/kunci layar HP dan PIN aplikasi "
                            + "dihapus dari data aplikasi.", 14, MUTED, false));
                }
                Button unlock = bigBtn("👆 Buka dengan Sidik Jari / Kunci HP");
                unlock.setOnClickListener(v -> deviceAuthUnlock());
                c.addView(unlock);
                if (decision.equals("legacy_migrate")
                        || decision.equals("legacy_only")) {
                    if (decision.equals("legacy_only"))
                        c.addView(tv("HP belum punya kunci layar, jadi untuk "
                                + "sementara brankas lama dibuka dengan PIN "
                                + "aplikasi lama. Aktifkan kunci layar di "
                                + "Pengaturan HP agar bisa migrasi ke "
                                + "autentikasi HP; isi brankas tidak dihapus.",
                                13, MUTED, false));
                    EditText pin = input("PIN brankas lama (sekali untuk migrasi)",
                            "", true, false);
                    pin.setInputType(InputType.TYPE_CLASS_NUMBER
                            | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    c.addView(pin);
                    Button legacy = btn("Buka dengan PIN Lama", false);
                    legacy.setOnClickListener(v -> {
                        if (store.checkPin(pin.getText().toString())) {
                            if (isDeviceSecure()) store.migrateVaultToDeviceAuth();
                            vaultUnlocked = true;
                            toast(isDeviceSecure()
                                    ? "✅ Brankas termigrasi ke autentikasi HP"
                                    : "Brankas terbuka. Aktifkan kunci layar HP untuk migrasi.");
                            showTab("Brankas");
                        } else toast("PIN lama salah");
                    });
                    c.addView(legacy);
                }
            }
            content.addView(c);
            return;
        }

        JSONArray vault = store.arr("vault");
        for (int i = 0; i < vault.length(); i++) {
            JSONObject e = vault.optJSONObject(i);
            if (e == null) continue;
            final int idx = i;
            LinearLayout c = card();
            c.addView(tv(e.optString("label"), 16, DARK, true));
            c.addView(tv("Username: " + e.optString("username"), 13, MUTED, false));
            Button copyUser = btn("Salin User", false);
            copyUser.setOnClickListener(v -> copy("Username", e.optString("username")));
            Button copyPass = btn("Salin Sandi", false);
            copyPass.setOnClickListener(v -> copy("Kata sandi", e.optString("password")));
            Button del = dangerBtn("Hapus");
            del.setOnClickListener(v -> confirm("Hapus akun ini?",
                    e.optString("label") + " dihapus permanen dari brankas HP ini.",
                    () -> {
                        vault.remove(idx);
                        store.save();
                        showTab("Brankas");
                    }));
            c.addView(row(copyUser, copyPass));
            c.addView(del);
            content.addView(c);
        }

        Button add = bigBtn("+ Tambah");
        add.setOnClickListener(v -> {
            LinearLayout form = new LinearLayout(this);
            form.setOrientation(LinearLayout.VERTICAL);
            form.setPadding(48, 24, 48, 24);
            EditText label = input("Label, mis. Akun utama / Akun cadangan", "", false, false);
            EditText user = input("Username / email", "", false, false);
            EditText pass = input("Kata sandi", "", true, false);
            form.addView(label); form.addView(user); form.addView(pass);
            new AlertDialog.Builder(this)
                    .setTitle("Tambah")
                    .setView(form)
                    .setPositiveButton("Simpan", (d, w) -> {
                        try {
                            JSONObject e = new JSONObject();
                            e.put("label", label.getText().toString().trim());
                            e.put("username", user.getText().toString().trim());
                            e.put("password", pass.getText().toString());
                            vault.put(e);
                        } catch (Exception ignored) {}
                        store.save();
                        showTab("Brankas");
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
        content.addView(add);
        Button lock = btn("Kunci", false);
        lock.setOnClickListener(v -> {
            vaultUnlocked = false;
            showTab("Brankas");
        });
        content.addView(lock);
    }

    boolean isDeviceSecure() {
        try {
            KeyguardManager km = (KeyguardManager)
                    getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable e) {
            return false;
        }
    }

    void onDeviceAuthSuccess() {
        // Migrasi sekali: PIN aplikasi lama dihapus, isi brankas tetap.
        store.migrateVaultToDeviceAuth();
        vaultUnlocked = true;
        toast("✅ Brankas terbuka dengan autentikasi HP");
        showTab("Brankas");
    }

    /**
     * Buka brankas dengan autentikasi perangkat: sidik jari atau
     * PIN/pola/kata sandi kunci layar HP (DEVICE_CREDENTIAL). Aplikasi
     * tidak menerima/menyimpan sidik jari atau kata sandi HP.
     */
    void deviceAuthUnlock() {
        if (!isDeviceSecure()) {
            toast("Aktifkan kunci layar dulu di Pengaturan HP > Keamanan.");
            showTab("Brankas");
            return;
        }
        try {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(this)
                    .setTitle("Buka brankas Bran SatuAkun")
                    .setSubtitle("Sidik jari atau PIN/pola/kata sandi kunci layar HP");
            if (Build.VERSION.SDK_INT >= 30) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                // Android 9-10: izinkan kredensial perangkat di prompt.
                builder.setDeviceCredentialAllowed(true);
            }
            BiometricPrompt prompt = builder.build();
            prompt.authenticate(new CancellationSignal(), getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(
                                BiometricPrompt.AuthenticationResult result) {
                            onDeviceAuthSuccess();
                        }

                        @Override
                        public void onAuthenticationError(int code, CharSequence msg) {
                            // 5=canceled, 10=user canceled, 13=negative button
                            if (code == 5 || code == 10 || code == 13) return;
                            // Fallback aman: layar konfirmasi kunci perangkat.
                            keyguardUnlock();
                        }
                    });
        } catch (Throwable e) {
            keyguardUnlock();
        }
    }

    void keyguardUnlock() {
        try {
            KeyguardManager km = (KeyguardManager)
                    getSystemService(Context.KEYGUARD_SERVICE);
            Intent intent = km == null ? null
                    : km.createConfirmDeviceCredentialIntent(
                            "Buka brankas Bran SatuAkun",
                            "Masukkan PIN/pola/kata sandi kunci layar HP");
            if (intent != null) {
                startActivityForResult(intent, 57);
                return;
            }
        } catch (Throwable ignored) {}
        toast("Autentikasi HP tidak tersedia. Cek kunci layar di Pengaturan HP.");
    }

    // ---------- VPN ----------
    void ensureVpnConfigs() {
        try {
            JSONArray configs = store.db.optJSONArray("vpnConfigs");
            if (configs == null) {
                configs = new JSONArray();
                store.db.put("vpnConfigs", configs);
            }
            String legacy = store.str("vpnConfig");
            if (Logic.shouldMigrateLegacyVpn(legacy, configs.length())) {
                JSONObject item = new JSONObject();
                String id = "vpn_" + System.currentTimeMillis();
                String name = Logic.vpnDisplayName(store.str("vpnName"), 1);
                item.put("id", id);
                item.put("name", name);
                item.put("config", legacy);
                item.put("country", Logic.countryCodeFromText(name + " " + legacy));
                item.put("lastIp", "");
                configs.put(item);
                store.db.put("activeVpnId", id);
                store.save();
            }
        } catch (Exception ignored) {}
    }
    JSONObject vpnById(String id) {
        JSONArray configs = store.db.optJSONArray("vpnConfigs");
        if (configs == null) return null;
        for (int i = 0; i < configs.length(); i++) {
            JSONObject item = configs.optJSONObject(i);
            if (item != null && item.optString("id").equals(id)) return item;
        }
        return null;
    }
    JSONObject activeVpn() {
        JSONObject item = vpnById(store.str("activeVpnId"));
        if (item != null) return item;
        JSONArray configs = store.db.optJSONArray("vpnConfigs");
        return configs == null || configs.length() == 0 ? null : configs.optJSONObject(0);
    }
    void screenVpn() {
        ensureVpnConfigs();
        content.addView(screenTitle("🛡️ VPN"));
        JSONArray configs = store.db.optJSONArray("vpnConfigs");
        if (configs == null) configs = new JSONArray();
        JSONObject active = activeVpn();
        boolean vpnActive = vpnStatus.contains("tersambung");

        LinearLayout c = card();
        TextView shield = tv("🛡️", 44, BLUE, false);
        shield.setGravity(Gravity.CENTER);
        shield.setBackground(softRound(vpnActive || vpnConnecting
                ? PILL_GREEN_BG : SURFACE_SOFT, 999, 0));
        shield.setLayoutParams(new LinearLayout.LayoutParams(dp(76), dp(76)));
        LinearLayout shieldWrap = new LinearLayout(this);
        shieldWrap.setGravity(Gravity.CENTER);
        shieldWrap.addView(shield);
        c.addView(shieldWrap);
        if (vpnConnecting && animationsEnabled()) {
            ObjectAnimator spin = ObjectAnimator.ofFloat(shield, "rotation", 0f, 360f);
            spin.setDuration(1800);
            spin.setRepeatCount(ValueAnimator.INFINITE);
            trackAnimator(spin);
            pulse(shield, 1.06f, 700);
        } else if (vpnActive) {
            pulse(shield, 1.09f, 900);
        }
        c.addView(row(tv("WireGuard", 19, DARK, true),
                pill(vpnConnecting ? "◌ Menghubungkan" : vpnActive ? "● Aktif" : "○ Off",
                        vpnActive || vpnConnecting
                                ? PILL_GREEN_BG : SURFACE_SOFT,
                        vpnActive || vpnConnecting ? GREEN : MUTED)));
        c.addView(tv(vpnStatus, 16, vpnActive ? GREEN : DARK, true));
        if (active != null) {
            c.addView(tv(Logic.vpnCountryLabel(active.optString("name"),
                    active.optString("config"), active.optString("country"))
                    + " • " + active.optString("name"), 15, DARK, true));
        }
        c.addView(tv(configs.length() + " server tersimpan terenkripsi", 14, MUTED, false));
        if (!lastIpText.isEmpty()) {
            LinearLayout ipCard = card();
            ipCard.setBackground(softRound(PILL_GREEN_BG, 20, BORDER_SOFT));
            ipCard.addView(tv("🌍 Hasil Cek IP", 15, DARK, true));
            ipCard.addView(tv(lastIpText, 14, DARK, false));
            c.addView(ipCard);
        }
        Button importBtn = bigBtn("+ Impor Config .conf");
        importBtn.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("*/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, 41);
        });
        c.addView(importBtn);
        Button checkIp = bigBtn(ipChecking.get() ? "◌ Mengecek IP…" : "🌍 Cek IP");
        checkIp.setEnabled(!ipChecking.get());
        checkIp.setOnClickListener(v -> checkIp());
        c.addView(checkIp);
        Button guide = btn("❓ Panduan", false);
        guide.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Panduan VPN")
                .setMessage("Impor file .conf WireGuard buatan sendiri, misalnya dari Proton Free. "
                        + "Bisa impor banyak server; hanya satu yang aktif. Config tersimpan terenkripsi. Jangan bagikan file .conf.\n\n"
                        + "Proton Free:\n1. Masuk account.protonvpn.com.\n"
                        + "2. Unduh WireGuard configuration (.conf), bukan OpenVPN (.ovpn).\n"
                        + "3. Di sini tekan + Impor Config .conf, lalu Sambungkan.\n"
                        + "4. Tekan Cek IP untuk verifikasi.")
                .setPositiveButton("Buka Proton", (d, w) -> startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://account.protonvpn.com/downloads"))))
                .setNegativeButton("Tutup", null)
                .show());
        c.addView(guide);
        content.addView(c);

        content.addView(screenTitle("🌍 Server VPN"));
        if (configs.length() == 0) {
            LinearLayout empty = card();
            empty.addView(tv("Belum ada server. Impor config .conf dulu, "
                    + "lalu server tampil di sini lengkap dengan bendera negaranya.", 15, MUTED, false));
            content.addView(empty);
        }
        for (int i = 0; i < configs.length(); i++) {
            JSONObject item = configs.optJSONObject(i);
            if (item == null) continue;
            final int idx = i;
            boolean isActive = active != null
                    && item.optString("id").equals(active.optString("id"));
            LinearLayout server = card();
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.addView(avatar(Logic.vpnFlag(item.optString("name"),
                    item.optString("config"), item.optString("country")), BLUE));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(tv(item.optString("name"), 17, DARK, true));
            texts.addView(tv(Logic.vpnCountryLabel(item.optString("name"),
                    item.optString("config"), item.optString("country")), 14, BLUE, true));
            String detail = isActive && vpnActive ? "● Tersambung"
                    : isActive && vpnConnecting ? "◌ Menghubungkan"
                    : isActive ? "Server dipilih" : "Siap disambungkan";
            if (!item.optString("lastIp").isEmpty())
                detail += "\nIP terakhir: " + item.optString("lastIp");
            texts.addView(tv(detail, 13, isActive && vpnActive ? GREEN : MUTED, false));
            head.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            if (isActive) head.addView(pill(vpnActive ? "Aktif" : "Dipilih",
                    PILL_GREEN_BG, GREEN));
            server.addView(head);
            Button connect = btn(isActive && vpnActive ? "Putuskan" : "Sambungkan", true);
            connect.setOnClickListener(v -> {
                if (isActive && vpnActive) setVpnState(Tunnel.State.DOWN, item);
                else connectVpn(item);
            });
            Button rename = btn("✏️ Nama", false);
            rename.setOnClickListener(v -> {
                EditText name = input("Nama server", item.optString("name"), false, false);
                new AlertDialog.Builder(this).setTitle("Ganti Nama Server").setView(name)
                        .setPositiveButton("Simpan", (d, w) -> {
                            if (name.getText().toString().trim().isEmpty()) {
                                toast("Nama server wajib diisi"); return;
                            }
                            try {
                                item.put("name", name.getText().toString().trim());
                                String code = Logic.countryCodeFromText(item.optString("name"));
                                if (!code.isEmpty()) item.put("country", code);
                            } catch (Exception ignored) {}
                            store.save(); showTab("VPN");
                        }).setNegativeButton("Batal", null).show();
            });
            Button del = dangerBtn("Hapus");
            del.setOnClickListener(v -> confirm("Hapus server ini?",
                    item.optString("name") + " dihapus dari daftar VPN.", () -> {
                        if (isActive && (vpnActive || vpnConnecting))
                            setVpnState(Tunnel.State.DOWN, item);
                        JSONArray arr = store.db.optJSONArray("vpnConfigs");
                        if (arr != null) arr.remove(idx);
                        if (isActive) {
                            JSONObject next = arr == null || arr.length() == 0
                                    ? null : arr.optJSONObject(0);
                            store.put("activeVpnId", next == null ? "" : next.optString("id"));
                            store.put("vpnConfig", next == null ? "" : next.optString("config"));
                            store.put("vpnName", next == null ? "" : next.optString("name"));
                        }
                        store.save(); showTab("VPN");
                    }));
            Button country = btn("🌍 Negara", false);
            country.setOnClickListener(v -> {
                String[] labels = new String[Logic.VPN_COUNTRY_CHOICES.length];
                for (int j = 0; j < labels.length; j++) labels[j] = Logic.VPN_COUNTRY_CHOICES[j][1];
                new AlertDialog.Builder(this).setTitle("Negara server ini")
                        .setItems(labels, (d, which) -> {
                            try { item.put("country", Logic.VPN_COUNTRY_CHOICES[which][0]); }
                            catch (Exception ignored) {}
                            store.save(); showTab("VPN");
                        }).show();
            });
            server.addView(row(connect, rename, country));
            server.addView(del);
            content.addView(server);
        }
    }

    Tunnel getTunnel() {
        if (tunnel == null) {
            tunnel = new Tunnel() {
                @Override public String getName() { return "bran"; }
                @Override public void onStateChange(State newState) {
                    JSONObject active = activeVpn();
                    vpnStatus = newState == State.UP
                            ? "VPN tersambung ✅" + (active == null ? "" : " • " + active.optString("name"))
                            : "VPN Off";
                    runOnUiThread(() -> { if (tab.equals("VPN")) showTab("VPN"); });
                }
            };
        }
        return tunnel;
    }

    void connectVpn(JSONObject item) {
        if (item == null) { toast("Impor config .conf dulu"); return; }
        pendingVpnId = item.optString("id");
        Intent prepare = VpnService.prepare(this);
        if (prepare != null) startActivityForResult(prepare, 42);
        else setVpnState(Tunnel.State.UP, item);
    }

    void setVpnState(Tunnel.State state, JSONObject item) {
        if (state == Tunnel.State.UP) {
            if (item == null) { toast("Pilih server VPN dulu"); return; }
            try {
                store.db.put("activeVpnId", item.optString("id"));
                store.db.put("vpnConfig", item.optString("config"));
                store.db.put("vpnName", item.optString("name"));
            } catch (Exception ignored) {}
            store.save();
            vpnConnecting = true;
            vpnStatus = "Menghubungkan VPN… • " + item.optString("name");
            if (tab.equals("VPN")) showTab("VPN");
        }
        ioExec.execute(() -> {
            try {
                if (backend == null) backend = new GoBackend(getApplicationContext());
                Config config = null;
                if (state == Tunnel.State.UP) {
                    // Hanya satu VPN aktif: putuskan tunnel lama sebelum ganti server.
                    try { backend.setState(getTunnel(), Tunnel.State.DOWN, null); }
                    catch (Exception ignored) {}
                    String text = item.optString("config");
                    if (text.isEmpty()) throw new Exception("Config server ini kosong.");
                    config = Config.parse(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
                }
                Tunnel.State result = backend.setState(getTunnel(), state, config);
                vpnConnecting = false;
                vpnStatus = result == Tunnel.State.UP
                        ? "VPN tersambung ✅" + (item == null ? "" : " • " + item.optString("name"))
                        : "VPN Off";
                runOnUiThread(() -> {
                    toast(vpnStatus);
                    if (tab.equals("VPN")) showTab("VPN");
                });
            } catch (Exception e) {
                vpnConnecting = false;
                vpnStatus = "VPN gagal: " + e.getMessage();
                runOnUiThread(() -> {
                    if (tab.equals("VPN")) showTab("VPN");
                    errorDialog("VPN", e);
                });
            }
        });
    }

    void checkIp() {
        long now = System.currentTimeMillis();
        if (Logic.ipCacheFresh(lastIpCheckedAt, now) && !lastIpText.isEmpty()) {
            toast("Hasil cek IP masih baru");
            if (tab.equals("VPN")) showTab("VPN");
            return;
        }
        if (ipChecking.get() || Logic.ipOnCooldown(lastIpAttemptAt, now)) {
            toast("Tunggu sebentar, cek IP jangan diulang terlalu cepat");
            return;
        }
        lastIpAttemptAt = now;
        ipChecking.set(true);
        if (tab.equals("VPN")) showTab("VPN");
        ioExec.execute(() -> {
            String result = "";
            String detail = "";
            String providerUsed = "";
            int lastStatus = 0;
            for (String endpoint : Logic.IP_PROVIDERS) {
                HttpURLConnection c = null;
                try {
                    c = (HttpURLConnection) new URL(endpoint).openConnection();
                    c.setConnectTimeout(5000);
                    c.setReadTimeout(7000);
                    c.setRequestProperty("User-Agent", "BranSatuAkun/2.3");
                    c.setRequestProperty("Accept", "application/json,text/plain");
                    int code = c.getResponseCode();
                    lastStatus = code;
                    if (code < 200 || code >= 300) {
                        if (Logic.shouldTryNextIpProvider(code)) continue;
                        continue;
                    }
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(
                            new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    String ip = Logic.parseIp(sb.toString());
                    if (ip.isEmpty()) continue;
                    result = ip;
                    providerUsed = endpoint.contains("icanhazip") ? "icanhazip"
                            : endpoint.contains("ipapi") ? "ipapi" : "ipify";
                    try {
                        JSONObject j = new JSONObject(sb.toString());
                        String country = j.optString("country_name", j.optString("country", ""));
                        String city = j.optString("city", "");
                        String org = j.optString("org", "");
                        if (!country.isEmpty()) detail += "\nNegara: " + country;
                        if (!city.isEmpty()) detail += "\nKota: " + city;
                        if (!org.isEmpty()) detail += "\nProvider: " + org;
                        JSONObject active = activeVpn();
                        String codeCountry = Logic.countryCodeFromText(country);
                        if (active != null && !codeCountry.isEmpty())
                            active.put("country", codeCountry);
                    } catch (Exception ignored) {}
                    break;
                } catch (Exception ignored) {
                    // Timeout/gangguan satu penyedia lanjut ke penyedia berikutnya.
                } finally {
                    if (c != null) c.disconnect();
                }
            }
            final String foundIp = result;
            final String foundDetail = detail;
            final String foundProvider = providerUsed;
            final int status = lastStatus;
            ipChecking.set(false);
            if (!foundIp.isEmpty()) {
                lastIpCheckedAt = System.currentTimeMillis();
                lastIpText = "IP: " + foundIp + foundDetail
                        + "\nSumber: " + foundProvider
                        + "\n" + vpnStatus;
                JSONObject active = activeVpn();
                if (active != null) {
                    try { active.put("lastIp", foundIp); } catch (Exception ignored) {}
                    store.save();
                }
            } else {
                lastIpText = "IP belum terdeteksi. Semua layanan cek IP gagal"
                        + (status == 429 ? " (rate limit HTTP 429)" : "")
                        + ".\nStatus VPN tetap: " + vpnStatus
                        + "\nCoba lagi beberapa saat lagi.";
            }
            runOnUiThread(() -> {
                if (tab.equals("VPN")) showTab("VPN");
                toast(foundIp.isEmpty() ? "Cek IP belum berhasil" : "IP terdeteksi: " + foundIp);
            });
        });
    }

    // ---------- Hasil Akhir Admin ----------
    void screenHasil() {
        content.addView(screenTitle("⭐ Hasil Akhir"));
        JSONArray chat = store.arr("chat");
        JSONObject last = null;
        String adminName = "Muse";
        JSONArray emps = store.arr("employees");
        for (int i = 0; i < emps.length(); i++) {
            JSONObject e = emps.optJSONObject(i);
            if (e != null && e.optBoolean("admin", false)) adminName = e.optString("name");
        }
        for (int i = chat.length() - 1; i >= 0; i--) {
            JSONObject m = chat.optJSONObject(i);
            if (m != null && m.optString("who").equalsIgnoreCase(adminName)) { last = m; break; }
        }
        LinearLayout c = card();
        if (last == null) {
            c.addView(tv("Belum ada hasil.", 14, MUTED, false));
        } else {
            c.addView(pill("✅ Laporan Admin • " + adminName, PILL_GREEN_BG, GREEN));
            c.addView(tv(last.optString("text"), 15, DARK, false));
            long tok = last.optLong("tokIn", 0) + last.optLong("tokOut", 0);
            if (tok > 0) c.addView(tv("⚡ " + tok + " token" + (last.optBoolean("estimated", false) ? " (perkiraan)" : ""), 12, MUTED, false));
            final String report = last.optString("text");
            Button copyBtn = btn("Salin", true);
            copyBtn.setOnClickListener(v -> copy("Hasil akhir Admin", report));
            Button share = btn("Bagikan", false);
            share.setOnClickListener(v -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, report);
                startActivity(Intent.createChooser(i, "Bagikan hasil akhir Admin"));
            });
            c.addView(row(copyBtn, share));
        }
        content.addView(c);
        Button chatBtn = bigBtn("💬 Chat");
        chatBtn.setOnClickListener(v -> showTab("Chat"));
        content.addView(chatBtn);
    }

    // ---------- Backup ----------
    void screenBackup() {
        content.addView(screenTitle("💾 Backup"));
        LinearLayout c = card();
        c.addView(tv(Backup.summary(store.db), 14, MUTED, false));
        c.addView(tv("🔐 Terkunci kata sandi. Data, grup, chat, dan media ikut. Sesi login tidak ikut.", 13, MUTED, false));
        Button exportBtn = bigBtn("⬇ Ekspor Backup");
        exportBtn.setOnClickListener(v -> backupPasswordDialog(true));
        Button importBtn = bigBtn("⬆ Impor Backup");
        importBtn.setOnClickListener(v -> backupPasswordDialog(false));
        c.addView(exportBtn);
        c.addView(importBtn);
        content.addView(c);
    }

    void backupPasswordDialog(boolean export) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 24, 48, 24);
        EditText pass = input(export ? "Kata sandi backup baru (minimal 8 karakter)"
                : "Kata sandi file backup", "", true, false);
        EditText pass2 = input("Ulangi kata sandi backup", "", true, false);
        form.addView(pass);
        if (export) form.addView(pass2);
        new AlertDialog.Builder(this)
                .setTitle(export ? "Ekspor Backup" : "Impor Backup")
                .setView(form)
                .setPositiveButton(export ? "Pilih tempat simpan" : "Pilih file backup", (d, w) -> {
                    String pw = pass.getText().toString();
                    if (export && pw.length() < 8) { toast("Kata sandi backup minimal 8 karakter"); return; }
                    if (export && !pw.equals(pass2.getText().toString())) {
                        toast("Kata sandi backup tidak sama"); return;
                    }
                    if (pw.isEmpty()) { toast("Isi kata sandi backup dulu"); return; }
                    pendingBackupPassword = pw;
                    Intent i;
                    if (export) {
                        i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        i.setType("application/octet-stream");
                        i.putExtra(Intent.EXTRA_TITLE, "bran-satuakun-backup.branbak");
                        startActivityForResult(i, 53);
                    } else {
                        i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        i.setType("*/*");
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        startActivityForResult(i, 54);
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    byte[] readAll(Uri uri, long maxBytes) throws Exception {
        try (InputStream in = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            long total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > maxBytes) throw new Exception("File terlalu besar (maks " + maxBytes + " byte).");
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    String displayName(Uri uri) {
        String name = "lampiran";
        try (android.database.Cursor cur = getContentResolver().query(uri, null, null, null, null)) {
            if (cur != null && cur.moveToFirst()) {
                int idx = cur.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                if (idx >= 0 && cur.getString(idx) != null) name = cur.getString(idx);
            }
        } catch (Exception ignored) {}
        return name;
    }

    /** Foto wallpaper: diperkecil maks lebar 1080px, JPEG, base64. */
    String wallpaperPhotoBase64(Uri uri) throws Exception {
        byte[] bytes = readAll(uri, 16L * 1024 * 1024);
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int sample = 1;
        while (bounds.outWidth / (sample * 2) >= 1080) sample *= 2;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (bmp == null) throw new Exception("bukan gambar yang bisa dibaca");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 72, out);
        return android.util.Base64.encodeToString(
                out.toByteArray(), android.util.Base64.NO_WRAP);
    }

    /** Foto avatar: diperkecil persegi maks 256px, JPEG, base64. */
    String avatarPhotoBase64(Uri uri) throws Exception {
        byte[] bytes = readAll(uri, 12L * 1024 * 1024);
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 256)
            sample *= 2;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (bmp == null) throw new Exception("bukan gambar yang bisa dibaca");
        int side = Math.min(bmp.getWidth(), bmp.getHeight());
        Bitmap square = Bitmap.createBitmap(bmp,
                (bmp.getWidth() - side) / 2, (bmp.getHeight() - side) / 2,
                side, side);
        Bitmap scaled = Bitmap.createScaledBitmap(square, 256, 256, true);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out);
        return android.util.Base64.encodeToString(
                out.toByteArray(), android.util.Base64.NO_WRAP);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 55) {
            if (!pendingMemoryImportEmployeeId.isEmpty()) {
                JSONObject emp = employeeById(
                        pendingMemoryImportEmployeeId);
                if (emp != null) {
                    importMemoryDialog(emp);
                    return;
                }
                clearPendingMemoryImport();
            }
            navigation.navigate("Akun");
            tab = "Akun";
            return;
        }
        if (requestCode == 59) {
            if (resultCode == RESULT_OK && data != null
                    && data.getData() != null
                    && pendingMemoryImportInput != null) {
                Uri uri = data.getData();
                String name = displayName(uri);
                String mime = getContentResolver().getType(uri);
                if (!Logic.isMemoryImportFile(name, mime)) {
                    toast("File harus .md atau .txt.");
                    return;
                }
                EditText target = pendingMemoryImportInput;
                TextView status = pendingMemoryImportStatus;
                String[] holder = pendingMemoryImportSourceHolder;
                ioExec.execute(() -> {
                    try {
                        String text = new String(readAll(uri,
                                512L * 1024), StandardCharsets.UTF_8);
                        String clean = Logic.cleanImportedMemory(text);
                        String error = Logic.importedMemoryError(clean);
                        if (error != null) throw new Exception(error);
                        runOnUiThread(() -> {
                            target.setText(clean);
                            target.setSelection(target.getText().length());
                            if (holder != null)
                                holder[0] = "File " + name;
                            pendingMemoryImportSource = "File " + name;
                            if (status != null) status.setText(
                                    "Pratinjau file " + name + ": "
                                    + clean.length()
                                    + " karakter. Periksa lalu Simpan Memori.");
                            toast("📂 File memori dimuat ke pratinjau");
                        });
                    } catch (Exception ex) {
                        runOnUiThread(() -> toast(
                                "File memori tidak bisa dibaca: "
                                        + ex.getMessage()));
                    }
                });
            }
            return;
        }
        if (requestCode == 58 && resultCode == RESULT_OK && data != null
                && data.getData() != null
                && !pendingWallpaperGroupId.isEmpty()) {
            Uri uri = data.getData();
            String groupId = pendingWallpaperGroupId;
            pendingWallpaperGroupId = "";
            ioExec.execute(() -> {
                try {
                    String b64 = wallpaperPhotoBase64(uri);
                    runOnUiThread(() -> {
                        JSONObject g = groupById(groupId);
                        if (g != null) {
                            try {
                                g.put("wallpaper", "foto");
                                g.put("wallpaperPhotoB64", b64);
                            } catch (Exception ignored) {}
                            store.save();
                            toast("🖼 Wallpaper foto tersimpan untuk grup ini");
                            showTab("GrupInfo");
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> toast(
                            "Foto wallpaper tidak bisa dibaca: " + e.getMessage()));
                }
            });
            return;
        }
        if (requestCode == 57) {
            if (resultCode == RESULT_OK) onDeviceAuthSuccess();
            else toast("Brankas tetap terkunci");
            return;
        }
        if (requestCode == 56 && resultCode == RESULT_OK && data != null
                && data.getData() != null && pendingAvatarPhotoHolder != null) {
            Uri uri = data.getData();
            String[] holder = pendingAvatarPhotoHolder;
            Runnable refresh = pendingAvatarPreviewRefresh;
            ioExec.execute(() -> {
                try {
                    String b64 = avatarPhotoBase64(uri);
                    runOnUiThread(() -> {
                        holder[0] = b64;
                        if (refresh != null) refresh.run();
                        toast("🖼 Foto profil dipilih, ketuk Simpan");
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> toast(
                            "Foto tidak bisa dibaca: " + e.getMessage()));
                }
            });
            return;
        }
        if (requestCode == 42) {
            if (resultCode == RESULT_OK) setVpnState(Tunnel.State.UP, vpnById(pendingVpnId));
            else toast("Izin VPN ditolak Android, VPN tidak disambungkan.");
            return;
        }
        if (requestCode == 51 && resultCode == RESULT_OK && data != null) {
            java.util.List<Uri> uris = new ArrayList<>();
            if (data.getClipData() != null) {
                for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                    Uri uri = data.getClipData().getItemAt(i).getUri();
                    if (uri != null) uris.add(uri);
                }
            }
            if (uris.isEmpty() && data.getData() != null) uris.add(data.getData());
            if (!uris.isEmpty())
                addMediaToDraft(uris, pendingMediaKind, currentGroupId);
            return;
        }
        if (requestCode == 54 && resultCode == RESULT_OK && data != null
                && data.getExtras() != null && data.getExtras().get("data") instanceof android.graphics.Bitmap) {
            android.graphics.Bitmap bmp = (android.graphics.Bitmap) data.getExtras().get("data");
            String groupId = currentGroupId;
            ioExec.execute(() -> {
                try {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out);
                    byte[] bytes = out.toByteArray();
                    String name = "kamera-" + System.currentTimeMillis() + ".jpg";
                    long currentBytes = 0;
                    synchronized (pendingMediaDraft) {
                        for (JSONObject x : pendingMediaDraft)
                            currentBytes += x.optLong("size", 0);
                    }
                    String error = Logic.mediaDraftError(name, "photo",
                            bytes.length, pendingMediaDraft.size(), currentBytes);
                    if (error != null) throw new Exception(error);
                    JSONObject att = new JSONObject();
                    att.put("mediaId", store.writeMedia(bytes)); att.put("name", name);
                    att.put("mime", "image/jpeg"); att.put("kind", "photo");
                    att.put("size", bytes.length); att.put("excerpt", "");
                    synchronized (pendingMediaDraft) {
                        pendingMediaGroupId = groupId;
                        pendingMediaDraft.add(att);
                    }
                    runOnUiThread(() -> {
                        toast("📷 Foto masuk pratinjau. Tulis caption, lalu ➤ Kirim.");
                        currentGroupId = groupId;
                        if (tab.equals("Grup")) showTab("Grup");
                    });
                } catch (Exception e) { runOnUiThread(() -> errorDialog("Kamera", e)); }
            });
            return;
        }
        if (requestCode == 52 && resultCode == RESULT_OK && data != null && data.getData() != null
                && pendingAttachment != null) {
            Uri uri = data.getData();
            JSONObject att = pendingAttachment;
            pendingAttachment = null;
            ioExec.execute(() -> {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    out.write(attachmentBytes(att));
                    runOnUiThread(() -> toast("Lampiran disimpan ke HP"));
                } catch (Exception e) {
                    runOnUiThread(() -> errorDialog("Simpan lampiran", e));
                }
            });
            return;
        }
        if (requestCode == 53 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String pw = pendingBackupPassword;
            pendingBackupPassword = null;
            ioExec.execute(() -> {
                try {
                    byte[] file = Backup.export(store.db, pw, store.exportMedia());
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        out.write(file);
                    }
                    runOnUiThread(() -> toast("Backup terenkripsi tersimpan. Jaga file + kata sandinya."));
                } catch (Exception e) {
                    runOnUiThread(() -> errorDialog("Ekspor backup", e));
                }
            });
            return;
        }
        if (requestCode == 54 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String pw = pendingBackupPassword;
            pendingBackupPassword = null;
            ioExec.execute(() -> {
                try {
                    byte[] file = readAll(uri, 256L * 1024 * 1024);
                    JSONObject payload = Backup.importPayloadAndValidate(file, pw);
                    JSONObject db = payload.optJSONObject("db");
                    String summary = Backup.summary(db);
                    runOnUiThread(() -> confirm("Pulihkan backup ini?",
                            "Backup valid: " + summary + ". Data aplikasi sekarang diganti isi backup. "
                                    + "Salinan data lama disimpan di HP sebagai cadangan sebelum impor. "
                                    + "Cookie sesi WebView tidak ikut backup.",
                            () -> {
                                boolean mediaOk = store.importMedia(payload.optJSONObject("media"));
                                if (mediaOk && store.replaceDb(db)) {
                                    ensureGroups();
                                    currentGroupId = firstGroupId();
                                    vaultUnlocked = false;
                                    toast("Backup dipulihkan");
                                    showTab("Beranda");
                                } else {
                                    toast("Backup gagal dipulihkan, data sekarang tidak diganti.");
                                }
                            }));
                } catch (Exception e) {
                    runOnUiThread(() -> errorDialog("Impor backup", e));
                }
            });
            return;
        }
        if (requestCode == 41 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            ioExec.execute(() -> {
                try {
                    StringBuilder sb = new StringBuilder();
                    try (InputStream in = getContentResolver().openInputStream(data.getData());
                         BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line).append("\n");
                    }
                    String text = sb.toString();
                    if (text.length() > 200000) throw new Exception("File terlalu besar untuk config WireGuard.");
                    if (!text.contains("[Interface]") || !text.contains("[Peer]"))
                        throw new Exception("Itu bukan config WireGuard yang benar. Unduh WireGuard configuration, lalu impor lagi. Jangan edit isi file.");
                    Config.parse(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
                    ensureVpnConfigs();
                    JSONArray configs = store.db.optJSONArray("vpnConfigs");
                    if (configs == null) {
                        configs = new JSONArray();
                        store.db.put("vpnConfigs", configs);
                    }
                    boolean duplicate = false;
                    for (int i = 0; i < configs.length(); i++) {
                        JSONObject existing = configs.optJSONObject(i);
                        if (existing != null && text.equals(existing.optString("config")))
                            duplicate = true;
                    }
                    if (!duplicate) {
                        JSONObject item = new JSONObject();
                        String fileName = displayName(data.getData());
                        String name = Logic.vpnDisplayName(fileName, configs.length() + 1);
                        item.put("id", "vpn_" + System.currentTimeMillis());
                        item.put("name", name);
                        item.put("config", text);
                        item.put("country", Logic.countryCodeFromText(name + " " + text));
                        item.put("lastIp", "");
                        configs.put(item);
                        if (store.str("activeVpnId").isEmpty())
                            store.db.put("activeVpnId", item.optString("id"));
                        store.save();
                    }
                    final boolean wasDuplicate = duplicate;
                    runOnUiThread(() -> {
                        toast(wasDuplicate ? "Server VPN itu sudah ada di daftar"
                                : "Server VPN ditambahkan. Ketuk Sambungkan.");
                        showTab("VPN");
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> errorDialog("Impor VPN", e));
                }
            });
        }
    }
}
