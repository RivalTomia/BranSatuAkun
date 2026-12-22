package id.rifal.bransatuakun;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.webkit.Profile;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

/**
 * Browser profil akun tanpa batas jumlah akun.
 *
 * Jalur utama (v1.6): profil WebView dinamis AndroidX WebKit Multi-Profile.
 * Tiap akun punya nama profil sendiri (acct_<id>); cookie, localStorage,
 * IndexedDB, dan sesi login tiap profil terisolasi dan persisten, dan jumlah
 * profil tidak dibatasi aplikasi — hanya penyimpanan HP. Syaratnya penyedia
 * WebView di HP mendukung fitur MULTI_PROFILE (WebView modern). Bila tidak
 * mendukung, aplikasi memberi pilihan eksplisit, tidak diam-diam berbagi sesi.
 *
 * Jalur lama (v1.5): Slot0..Slot9, tiap slot proses sendiri dengan
 * setDataDirectorySuffix. Tetap dipertahankan agar sesi login profil lama
 * tidak hilang setelah update; profil baru tidak lagi memakai slot.
 *
 * Aplikasi tidak pernah logout otomatis.
 */
public class ProfileBrowserActivity extends Activity {
    public static class Slot0 extends ProfileBrowserActivity { protected int slot() { return 0; } }
    public static class Slot1 extends ProfileBrowserActivity { protected int slot() { return 1; } }
    public static class Slot2 extends ProfileBrowserActivity { protected int slot() { return 2; } }
    public static class Slot3 extends ProfileBrowserActivity { protected int slot() { return 3; } }
    public static class Slot4 extends ProfileBrowserActivity { protected int slot() { return 4; } }
    public static class Slot5 extends ProfileBrowserActivity { protected int slot() { return 5; } }
    public static class Slot6 extends ProfileBrowserActivity { protected int slot() { return 6; } }
    public static class Slot7 extends ProfileBrowserActivity { protected int slot() { return 7; } }
    public static class Slot8 extends ProfileBrowserActivity { protected int slot() { return 8; } }
    public static class Slot9 extends ProfileBrowserActivity { protected int slot() { return 9; } }

    protected int slot() { return -1; }

    public static boolean multiProfileSupported() {
        try {
            return WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE);
        } catch (Throwable t) {
            return false;
        }
    }
    private WebView web;
    private TextView title;
    private ValueCallback<Uri[]> fileCallback;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String profileName = getIntent().getStringExtra("profileName");
        if (slot() >= 0) {
            try {
                WebView.setDataDirectorySuffix("slot" + slot());
            } catch (Exception ignored) {
            }
        }
        String name = getIntent().getStringExtra("name");
        String url = getIntent().getStringExtra("url");
        if (name == null) name = "Profil";
        if (url == null || url.isEmpty()) url = "about:blank";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        // Toolbar ramping satu baris: judul fleksibel satu baris (ellipsize),
        // tombol ikon lebar tetap. Lebar minimum bawaan Button Android besar
        // dan pernah menyempitkan judul sampai huruf per huruf vertikal
        // (screenshot Bran, v2.0), jadi lebar tombol dikunci di barButton().
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), 0, dp(6), 0);
        GradientDrawable barBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(35, 139, 246), Color.rgb(17, 91, 214)});
        bar.setBackground(barBg);
        bar.setElevation(dp(3));
        bar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));

        title = new TextView(this);
        title.setText(name);
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        bar.addView(title);

        Button back = barButton("‹", "Kembali");
        back.setOnClickListener(v -> handleBack());
        bar.addView(back);
        Button reload = barButton("↻", "Muat ulang");
        reload.setOnClickListener(v -> web.reload());
        bar.addView(reload);
        Button external = barButton("↗", "Buka di browser eksternal");
        String startUrl = url;
        external.setOnClickListener(v -> {
            String u = web.getUrl();
            if (u == null || u.startsWith("about:")) u = startUrl;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
            } catch (Exception e) {
                Toast.makeText(this, "Tidak ada browser eksternal", Toast.LENGTH_SHORT).show();
            }
        });
        bar.addView(external);
        Button close = barButton("✕", "Tutup");
        close.setOnClickListener(v -> finish());
        bar.addView(close);
        root.addView(bar);

        web = new WebView(this);
        if (slot() < 0 && profileName != null && !profileName.isEmpty()) {
            try {
                // Profil dinamis per akun: cookie/storage terisolasi & persisten.
                WebViewCompat.setProfile(web, profileName);
            } catch (Throwable t) {
                Toast.makeText(this, "Profil WebView dinamis tidak didukung penyedia WebView HP ini. "
                        + "Sesi akun ini memakai profil bawaan; perbarui Android System WebView/Chrome.",
                        Toast.LENGTH_LONG).show();
            }
        }
        web.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        CookieManager cm = cookieManager();
        cm.setAcceptCookie(true);
        try { cm.setAcceptThirdPartyCookies(web, true); } catch (Exception ignored) {}

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), 71);
                    return true;
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
            }
        });
        web.setDownloadListener((dlUrl, userAgent, contentDisposition, mimeType, contentLength) -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(dlUrl)));
            } catch (Exception e) {
                Toast.makeText(this, "Unduhan tidak bisa dibuka di HP ini", Toast.LENGTH_LONG).show();
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String u = request.getUrl().toString();
                if (u.startsWith("https://") || u.startsWith("http://")) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
                } catch (Exception ignored) {
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String u) {
                cookieManager().flush();
            }
        });
        root.addView(web);
        setContentView(root);
        web.loadUrl(url);
    }

    private CookieManager cookieManager() {
        if (slot() < 0 && web != null) {
            try {
                Profile profile = WebViewCompat.getProfile(web);
                if (profile != null) return profile.getCookieManager();
            } catch (Throwable ignored) {
            }
        }
        return CookieManager.getInstance();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private Button barButton(String text, String description) {
        Button b = new Button(this);
        b.setText(text);
        b.setContentDescription(description);
        b.setTextColor(Color.WHITE);
        b.setTextSize(18);
        b.setAllCaps(false);
        b.setBackgroundColor(Color.TRANSPARENT);
        // Kunci ukuran ikon: tanpa ini lebar minimum bawaan Button
        // memakan toolbar dan judul terpotong vertikal.
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(0, 0, 0, 0);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        return b;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 71 && fileCallback != null) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null)
                result = new Uri[]{data.getData()};
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Simpan cookie sesi ke disk agar tetap login setelah aplikasi ditutup.
        cookieManager().flush();
        if (web != null) web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    /**
     * Kembali menelusuri riwayat WebView dulu. Bila riwayat habis, tutup
     * browser profil dan kembali ke layar Akun sebelumnya di MainActivity;
     * tidak pernah langsung keluar aplikasi dari WebView.
     */
    void handleBack() {
        if (web != null && web.canGoBack()) web.goBack();
        else finish();
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }
}
