package com.xaka.launcher.bedrock;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String BEDROCK_PACKAGE = "com.mojang.minecraftpe";
    private static final int PICK_PACK = 41;
    private int purple = Color.rgb(155, 35, 210);
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(17, 15, 22));
        getWindow().setNavigationBarColor(Color.rgb(17, 15, 22));
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(22));
        root.setBackgroundColor(Color.rgb(17, 15, 22));

        TextView brand = new TextView(this);
        brand.setText("XAKA");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(14);
        brand.setLetterSpacing(0.28f);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(brand);

        TextView title = new TextView(this);
        title.setText("Launcher");
        title.setTextColor(Color.WHITE);
        title.setTextSize(36);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView edition = new TextView(this);
        edition.setText("BEDROCK EDITION");
        edition.setTextColor(Color.rgb(205, 135, 245));
        edition.setTextSize(12);
        edition.setLetterSpacing(0.18f);
        edition.setPadding(0, dp(2), 0, dp(28));
        root.addView(edition);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(18), dp(18), dp(18));
        panel.setBackgroundColor(Color.rgb(34, 29, 42));
        root.addView(panel, new LinearLayout.LayoutParams(-1, -2));

        TextView game = new TextView(this);
        game.setText("MINECRAFT");
        game.setTextColor(Color.WHITE);
        game.setTextSize(18);
        game.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(game);

        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(14);
        status.setPadding(0, dp(8), 0, dp(18));
        panel.addView(status);
        refreshStatus();

        Button play = makeButton("ЗАПУСТИТЬ BEDROCK", purple);
        panel.addView(play, matchWrap());
        play.setOnClickListener(v -> launchBedrock());

        TextView section = new TextView(this);
        section.setText("ИНСТРУМЕНТЫ");
        section.setTextColor(Color.rgb(190, 175, 205));
        section.setTextSize(12);
        section.setTypeface(Typeface.DEFAULT_BOLD);
        section.setPadding(0, dp(28), 0, dp(10));
        root.addView(section);

        Button packs = makeButton("ИМПОРТ РЕСУРС-ПАКА / ADD-ON", Color.rgb(52, 43, 65));
        root.addView(packs, matchWrap());
        packs.setOnClickListener(v -> choosePack());

        Button refresh = makeButton("ПРОВЕРИТЬ УСТАНОВКУ", Color.rgb(52, 43, 65));
        LinearLayout.LayoutParams refreshLp = matchWrap();
        refreshLp.topMargin = dp(10);
        root.addView(refresh, refreshLp);
        refresh.setOnClickListener(v -> refreshStatus());

        TextView note = new TextView(this);
        note.setText("XakaLauncher запускает официальную Minecraft Bedrock, установленную на устройстве. Игра не входит в состав лаунчера.");
        note.setTextColor(Color.rgb(145, 137, 153));
        note.setTextSize(12);
        note.setPadding(0, dp(22), 0, 0);
        root.addView(note);

        setContentView(root);
    }

    private Button makeButton(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, dp(54));
    }

    private void refreshStatus() {
        boolean installed = isBedrockInstalled();
        status.setText(installed
            ? "Установлена · можно запускать"
            : "Minecraft Bedrock не найдена на устройстве");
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
            "application/octet-stream", "application/zip", "application/x-zip-compressed"
        });
        startActivityForResult(intent, PICK_PACK);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_PACK || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        Intent open = new Intent(Intent.ACTION_VIEW);
        open.setDataAndType(uri, "*/*");
        open.setPackage(BEDROCK_PACKAGE);
        open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(open);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Не удалось передать файл игре. Попробуй открыть .mcpack через меню «Поделиться».", Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
