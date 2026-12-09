package com.xaka.launcher.bedrock;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String BEDROCK_PACKAGE = "com.mojang.minecraftpe";
    private static final int PICK_PACK = 41;
    private static final int BG = Color.rgb(17, 15, 22);
    private static final int PURPLE = Color.rgb(155, 55, 220);
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildScreen();
    }

    @Override protected void onResume() {
        super.onResume();
        if (status != null) refreshStatus();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(30), dp(24), dp(28));
        scroll.addView(root);

        TextView brand = text("XAKA", 14, Color.WHITE, true);
        brand.setLetterSpacing(0.28f);
        root.addView(brand);

        TextView title = text("Launcher", 38, Color.WHITE, true);
        root.addView(title);

        TextView edition = text("BEDROCK EDITION", 12, Color.rgb(207, 145, 245), true);
        edition.setLetterSpacing(0.18f);
        edition.setPadding(0, dp(2), 0, dp(30));
        root.addView(edition);

        LinearLayout gameCard = card(root);
        TextView game = text("MINECRAFT", 18, Color.WHITE, true);
        gameCard.addView(game);

        status = text("Проверяем установку…", 14, Color.LTGRAY, false);
        status.setPadding(0, dp(9), 0, dp(18));
        gameCard.addView(status);
        refreshStatus();

        Button play = button("ЗАПУСТИТЬ BEDROCK", PURPLE);
        gameCard.addView(play, buttonParams(58));
        play.setOnClickListener(v -> launchBedrock());

        TextView tools = text("ИНСТРУМЕНТЫ", 12, Color.rgb(190, 175, 205), true);
        tools.setPadding(0, dp(30), 0, dp(10));
        root.addView(tools);

        Button packs = button("ИМПОРТ .MCPACK / .MCADDON", Color.rgb(52, 43, 65));
        root.addView(packs, buttonParams(54));
        packs.setOnClickListener(v -> choosePack());

        Button refresh = button("ПРОВЕРИТЬ УСТАНОВКУ", Color.rgb(52, 43, 65));
        LinearLayout.LayoutParams refreshParams = buttonParams(54);
        refreshParams.topMargin = dp(10);
        root.addView(refresh, refreshParams);
        refresh.setOnClickListener(v -> refreshStatus());

        TextView note = text(
            "Лаунчер открывает установленную официальную Minecraft Bedrock. " +
            "Игра не входит в APK. Импорт паков передаёт выбранный файл Minecraft.",
            12, Color.rgb(145, 137, 153), false);
        note.setPadding(0, dp(24), 0, 0);
        root.addView(note);

        setContentView(scroll);
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(18), dp(18), dp(18));
        panel.setBackgroundColor(Color.rgb(34, 29, 42));
        parent.addView(panel, new LinearLayout.LayoutParams(-1, -2));
        return panel;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(size);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }

    private LinearLayout.LayoutParams buttonParams(int height) {
        return new LinearLayout.LayoutParams(-1, dp(height));
    }

    private void refreshStatus() {
        boolean installed = isBedrockInstalled();
        status.setText(installed
            ? "● Установлена · можно запускать"
            : "○ Minecraft Bedrock не найдена на устройстве");
        status.setTextColor(installed ? Color.rgb(130, 225, 160) : Color.rgb(245, 190, 125));
    }

    private boolean isBedrockInstalled() {
        try {
            getPackageManager().getPackageInfo(BEDROCK_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ex) {
            return false;
        }
    }

    private void launchBedrock() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(BEDROCK_PACKAGE);
        if (launch != null) {
            startActivity(launch);
            return;
        }
        new AlertDialog.Builder(this)
            .setTitle("Minecraft Bedrock не найдена")
            .setMessage("Установи официальную Minecraft из Google Play, затем вернись в XakaLauncher.")
            .setNegativeButton("Закрыть", null)
            .setPositiveButton("Открыть Google Play", (d, w) -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=" + BEDROCK_PACKAGE)));
                } catch (ActivityNotFoundException ex) {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + BEDROCK_PACKAGE)));
                }
            }).show();
    }

    private void choosePack() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
            "application/zip", "application/x-zip-compressed", "application/octet-stream"
        });
        startActivityForResult(intent, PICK_PACK);
    }

    private String displayName(Uri uri) {
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(uri,
                new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) return cursor.getString(index);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return uri.getLastPathSegment() == null ? "" : uri.getLastPathSegment();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_PACK || resultCode != RESULT_OK || data == null || data.getData() == null) return;

        Uri uri = data.getData();
        String name = displayName(uri).toLowerCase(java.util.Locale.ROOT);
        boolean supported = name.endsWith(".mcpack") || name.endsWith(".mcaddon") || name.endsWith(".mcworld");
        if (!supported) {
            new AlertDialog.Builder(this)
                .setTitle("Неподдерживаемый файл")
                .setMessage("Выбери файл с расширением .mcpack, .mcaddon или .mcworld.")
                .setPositiveButton("Понятно", null)
                .show();
            return;
        }

        Intent open = new Intent(Intent.ACTION_VIEW);
        open.setDataAndType(uri, "application/zip");
        open.setPackage(BEDROCK_PACKAGE);
        open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(open);
            Toast.makeText(this, "Файл передан Minecraft", Toast.LENGTH_SHORT).show();
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this,
                "Minecraft не смогла принять файл. Попробуй открыть его через «Поделиться».",
                Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
