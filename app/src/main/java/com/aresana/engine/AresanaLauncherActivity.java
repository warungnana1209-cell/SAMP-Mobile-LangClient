package com.aresana.engine;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.gta.game.SAMP;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class AresanaLauncherActivity extends Activity {
    private static final String SERVER_NAME = "ARESANA ROLEPLAY";
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 7777;
    private static final String DEFAULT_NICK = "Player";

    private static final String[][] NAV_ITEMS = {
            {"BERANDA", "Beranda"},
            {"BERITA", "Berita"},
            {"STATISTIK", "Statistik"},
            {"KOMUNITAS", "Komunitas"},
            {"PROFIL", "Profil"},
            {"PENGATURAN", "Pengaturan"},
            {"BANTUAN", "Bantuan"},
            {"SHOP", "Shop"}
    };

    private static final String[][] NEWS_CARDS = {
            {"NEWS 01", "1 APK Gabungan Aktif", "Launcher ARESANA CLIENT kini menyatu dengan engine SA-MP."},
            {"NEWS 02", "Versi Tetap Data", "Memprioritaskan /sdcard/com.aresanasamp.id lalu /sdcard/com.orange.samp."},
            {"NEWS 03", "Auto-Sync Config", "Menulis host, port, dan nick ke settings.ini & clientData.json."}
    };

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private FrameLayout splashOverlay;
    private LinearLayout mainShell;
    private FrameLayout loadingOverlay;
    private ProgressBar loadingBar;
    private TextView loadingStepTv;
    private TextView loadingSubTv;

    private LinearLayout berandaPage;
    private LinearLayout menuPage;
    private TextView menuTitleTv;
    private LinearLayout menuBody;
    private final List<String> navKeys = new ArrayList<>();
    private final List<LinearLayout> navRows = new ArrayList<>();
    private boolean muted = false;
    private boolean launching = false;
    private ImageView audioIconView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF060B14);

        ImageView bg = new ImageView(this);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        loadAsset(bg, "images/background.jpg");
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        // 1. MAIN MENU (sidebar liquid glass + stage kanan)
        mainShell = new LinearLayout(this);
        mainShell.setOrientation(LinearLayout.HORIZONTAL);
        mainShell.setPadding(dp(14), dp(12), dp(14), dp(12));
        mainShell.setVisibility(View.INVISIBLE);
        root.addView(mainShell, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout rail = new LinearLayout(this);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setPadding(dp(8), dp(8), dp(8), dp(8));
        rail.setBackground(glass(0x8809111E, 0xFF38BDF8, 14));
        mainShell.addView(rail, new LinearLayout.LayoutParams(dp(218), -1));

        TextView menuHeader = new TextView(this);
        menuHeader.setText("MAIN MENU");
        menuHeader.setTextColor(Color.WHITE);
        menuHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        menuHeader.setTypeface(Typeface.DEFAULT_BOLD);
        menuHeader.setGravity(Gravity.CENTER);
        menuHeader.setPadding(dp(4), dp(6), dp(4), dp(8));
        rail.addView(menuHeader);

        ScrollView navScroll = new ScrollView(this);
        navScroll.setVerticalScrollBarEnabled(false);
        LinearLayout navList = new LinearLayout(this);
        navList.setOrientation(LinearLayout.VERTICAL);
        rail.addView(navScroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        navScroll.addView(navList);

        navKeys.clear();
        navRows.clear();
        for (String[] item : NAV_ITEMS) {
            navList.addView(makeNavRow(item[0], item[1]));
        }

        LinearLayout audioRow = new LinearLayout(this);
        audioRow.setOrientation(LinearLayout.HORIZONTAL);
        audioRow.setGravity(Gravity.CENTER);
        audioIconView = makeIconBtn("images/icons/unmute.png", v -> {
            muted = !muted;
            loadAsset(audioIconView, muted ? "images/icons/mute.png" : "images/icons/unmute.png");
        });
        audioRow.addView(audioIconView, new LinearLayout.LayoutParams(dp(36), dp(36)));
        rail.addView(audioRow);

        FrameLayout rightStage = new FrameLayout(this);
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, -1, 1f);
        rightLp.leftMargin = dp(12);
        mainShell.addView(rightStage, rightLp);

        berandaPage = new LinearLayout(this);
        berandaPage.setOrientation(LinearLayout.VERTICAL);
        berandaPage.setPadding(dp(8), dp(6), dp(8), dp(8));
        rightStage.addView(berandaPage, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout brandHeader = new LinearLayout(this);
        brandHeader.setOrientation(LinearLayout.HORIZONTAL);
        brandHeader.setGravity(Gravity.CENTER_VERTICAL);
        brandHeader.setPadding(dp(14), dp(10), dp(18), dp(10));
        brandHeader.setBackground(glass(0x9909111E, 0xFF38BDF8, 14));

        ImageView logo = new ImageView(this);
        loadAsset(logo, "images/logo-ikon.png");
        brandHeader.addView(logo, new LinearLayout.LayoutParams(dp(42), dp(42)));

        TextView brandTv = new TextView(this);
        brandTv.setText("ARESANA CLIENT");
        brandTv.setTextColor(Color.WHITE);
        brandTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        brandTv.setTypeface(Typeface.DEFAULT_BOLD);
        brandTv.setPadding(dp(12), 0, 0, 0);
        brandHeader.addView(brandTv);

        berandaPage.addView(brandHeader, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View spacer = new View(this);
        berandaPage.addView(spacer, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout startBox = new LinearLayout(this);
        startBox.setOrientation(LinearLayout.VERTICAL);
        startBox.setGravity(Gravity.END);

        TextView serverTv = new TextView(this);
        serverTv.setText(SERVER_NAME);
        serverTv.setTextColor(Color.WHITE);
        serverTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        serverTv.setTypeface(Typeface.DEFAULT_BOLD);
        startBox.addView(serverTv);

        TextView statusTv = new TextView(this);
        statusTv.setText("ONLINE • " + FixedDataHelper.LABEL);
        statusTv.setTextColor(0xFF7DD3FC);
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        statusTv.setPadding(0, dp(2), 0, dp(10));
        startBox.addView(statusTv);

        Button startBtn = new Button(this);
        startBtn.setText("START");
        startBtn.setTextColor(Color.WHITE);
        startBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        startBtn.setTypeface(Typeface.DEFAULT_BOLD);
        startBtn.setBackground(glass(0xCC0284C7, 0xFF7DD3FC, 10));
        startBox.addView(startBtn, new LinearLayout.LayoutParams(dp(200), dp(52)));

        startBtn.setOnClickListener(v -> startLoadingSequence());

        LinearLayout.LayoutParams startLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        startLp.gravity = Gravity.END | Gravity.BOTTOM;
        berandaPage.addView(startBox, startLp);

        menuPage = new LinearLayout(this);
        menuPage.setOrientation(LinearLayout.VERTICAL);
        menuPage.setPadding(dp(16), dp(14), dp(16), dp(14));
        menuPage.setBackground(glass(0xB809111E, 0xFF38BDF8, 14));
        menuPage.setVisibility(View.GONE);
        rightStage.addView(menuPage, new FrameLayout.LayoutParams(-1, -1));

        menuTitleTv = new TextView(this);
        menuTitleTv.setTextColor(Color.WHITE);
        menuTitleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        menuTitleTv.setTypeface(Typeface.DEFAULT_BOLD);
        menuPage.addView(menuTitleTv);

        menuBody = new LinearLayout(this);
        menuBody.setOrientation(LinearLayout.VERTICAL);
        menuBody.setPadding(0, dp(12), 0, 0);
        menuPage.addView(menuBody);

        // 2. LOADING APP OVERLAY (panel kanan ala FiveM)
        loadingOverlay = new FrameLayout(this);
        loadingOverlay.setBackgroundColor(0x66060B14);
        loadingOverlay.setVisibility(View.GONE);

        LinearLayout loadingCard = new LinearLayout(this);
        loadingCard.setOrientation(LinearLayout.VERTICAL);
        loadingCard.setPadding(dp(20), dp(18), dp(20), dp(18));
        loadingCard.setBackground(glass(0xD809111E, 0xFF38BDF8, 14));

        TextView loadingTitle = new TextView(this);
        loadingTitle.setText("MEMUAT ENGINE • " + SERVER_NAME);
        loadingTitle.setTextColor(Color.WHITE);
        loadingTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        loadingTitle.setTypeface(Typeface.DEFAULT_BOLD);
        loadingCard.addView(loadingTitle);

        loadingStepTv = new TextView(this);
        loadingStepTv.setText("Memeriksa folder data...");
        loadingStepTv.setTextColor(0xFF7DD3FC);
        loadingStepTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        loadingStepTv.setPadding(0, dp(8), 0, dp(8));
        loadingCard.addView(loadingStepTv);

        loadingBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        loadingBar.setMax(100);
        loadingBar.setProgress(15);
        loadingCard.addView(loadingBar, new LinearLayout.LayoutParams(dp(340), dp(10)));

        loadingSubTv = new TextView(this);
        loadingSubTv.setText(FixedDataHelper.LABEL);
        loadingSubTv.setTextColor(0xFFCBD5E1);
        loadingSubTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        loadingSubTv.setPadding(0, dp(8), 0, 0);
        loadingCard.addView(loadingSubTv);

        FrameLayout.LayoutParams lcLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lcLp.gravity = Gravity.END | Gravity.BOTTOM;
        lcLp.setMargins(dp(24), dp(24), dp(24), dp(24));
        loadingOverlay.addView(loadingCard, lcLp);
        root.addView(loadingOverlay, new FrameLayout.LayoutParams(-1, -1));

        // 3. SPLASH SCREEN OVERLAY (transisi singkat sebelum Main Menu)
        splashOverlay = new FrameLayout(this);
        splashOverlay.setBackgroundColor(0xCC060B14);

        LinearLayout splashBox = new LinearLayout(this);
        splashBox.setOrientation(LinearLayout.VERTICAL);
        splashBox.setGravity(Gravity.CENTER);
        splashBox.setPadding(dp(28), dp(24), dp(28), dp(24));
        splashBox.setBackground(glass(0xB809111E, 0xFF38BDF8, 18));

        ImageView splashLogo = new ImageView(this);
        loadAsset(splashLogo, "images/logo-ikon.png");
        splashBox.addView(splashLogo, new LinearLayout.LayoutParams(dp(84), dp(84)));

        TextView splashTitle = new TextView(this);
        splashTitle.setText("ARESANA CLIENT");
        splashTitle.setTextColor(Color.WHITE);
        splashTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        splashTitle.setTypeface(Typeface.DEFAULT_BOLD);
        splashTitle.setPadding(0, dp(12), 0, dp(4));
        splashBox.addView(splashTitle);

        TextView splashSub = new TextView(this);
        splashSub.setText("Menyiapkan " + FixedDataHelper.LABEL + "...");
        splashSub.setTextColor(0xFF7DD3FC);
        splashSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        splashBox.addView(splashSub);

        FrameLayout.LayoutParams spLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.gravity = Gravity.CENTER;
        splashOverlay.addView(splashBox, spLp);
        root.addView(splashOverlay, new FrameLayout.LayoutParams(-1, -1));

        setContentView(root);
        selectTab("BERANDA");

        mainHandler.postDelayed(() -> {
            splashOverlay.setVisibility(View.GONE);
            mainShell.setVisibility(View.VISIBLE);
        }, 900L);
    }

    private void startLoadingSequence() {
        if (launching) return;
        launching = true;

        String dataDir = FixedDataHelper.resolveDataDir();
        if (!FixedDataHelper.hasCoreData(new File(dataDir))) {
            launching = false;
            Toast.makeText(
                    this,
                    "Data belum ditemukan di " + FixedDataHelper.PRIMARY_DIR + " maupun " + FixedDataHelper.FALLBACK_DIR,
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        loadingOverlay.setVisibility(View.VISIBLE);
        loadingBar.setProgress(25);
        loadingStepTv.setText("Folder aktif: " + dataDir);
        loadingSubTv.setText("Menyinkronkan settings.ini & clientData.json...");

        mainHandler.postDelayed(() -> {
            FixedDataHelper.syncServerConfig(this, DEFAULT_NICK, SERVER_HOST, SERVER_PORT);
            loadingBar.setProgress(75);
            loadingStepTv.setText("Konfigurasi tersimpan (" + SERVER_HOST + ":" + SERVER_PORT + ")");
            loadingSubTv.setText("Membuka engine SA-MP...");
        }, 350L);

        mainHandler.postDelayed(() -> {
            Intent intent = new Intent(this, SAMP.class);
            intent.putExtra("game_dir", dataDir);
            intent.putExtra("data_dir", dataDir);
            intent.putExtra("nick", DEFAULT_NICK);
            intent.putExtra("host", SERVER_HOST);
            intent.putExtra("port", SERVER_PORT);
            startActivity(intent);
            launching = false;
            loadingOverlay.setVisibility(View.GONE);
        }, 750L);
    }

    private LinearLayout makeNavRow(String key, String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        row.addView(tv);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        row.setLayoutParams(lp);
        row.setOnClickListener(v -> selectTab(key));

        navKeys.add(key);
        navRows.add(row);
        return row;
    }

    private void selectTab(String key) {
        for (int i = 0; i < navKeys.size(); i++) {
            boolean active = navKeys.get(i).equals(key);
            navRows.get(i).setBackground(active ? glass(0x8838BDF8, 0xFF7DD3FC, 10) : null);
        }

        if ("BERANDA".equals(key)) {
            berandaPage.setVisibility(View.VISIBLE);
            menuPage.setVisibility(View.GONE);
            return;
        }

        berandaPage.setVisibility(View.GONE);
        menuPage.setVisibility(View.VISIBLE);
        menuTitleTv.setText(key);
        menuBody.removeAllViews();

        if ("BERITA".equals(key)) {
            for (String[] card : NEWS_CARDS) {
                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setPadding(dp(12), dp(10), dp(12), dp(10));
                box.setBackground(glass(0x66060B14, 0xFF38BDF8, 10));

                TextView t = new TextView(this);
                t.setText(card[0] + " • " + card[1]);
                t.setTextColor(0xFF7DD3FC);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                box.addView(t);

                TextView d = new TextView(this);
                d.setText(card[2]);
                d.setTextColor(0xFFE2E8F0);
                d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                d.setPadding(0, dp(3), 0, 0);
                box.addView(d);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(8);
                menuBody.addView(box, lp);
            }
            return;
        }

        TextView info = new TextView(this);
        if ("PENGATURAN".equals(key)) {
            info.setText("Engine: " + FixedDataHelper.LABEL
                    + "\nFolder aktif: " + FixedDataHelper.resolveDataDir()
                    + "\nTarget: " + SERVER_HOST + ":" + SERVER_PORT);
        } else {
            info.setText("Halaman " + key + " siap digunakan.");
        }
        info.setTextColor(0xFFE2E8F0);
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        menuBody.addView(info);
    }

    private ImageView makeIconBtn(String assetPath, View.OnClickListener listener) {
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        iv.setPadding(dp(6), dp(6), dp(6), dp(6));
        iv.setBackground(glass(0x6609111E, 0xFF38BDF8, 10));
        loadAsset(iv, assetPath);
        iv.setOnClickListener(listener);
        return iv;
    }

    private void loadAsset(ImageView target, String path) {
        try (InputStream is = getAssets().open(path)) {
            Bitmap bmp = BitmapFactory.decodeStream(is);
            if (bmp != null) target.setImageBitmap(bmp);
        } catch (Exception ignored) {
        }
    }

    private GradientDrawable glass(int fill, int stroke, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setStroke(dp(1), stroke);
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
