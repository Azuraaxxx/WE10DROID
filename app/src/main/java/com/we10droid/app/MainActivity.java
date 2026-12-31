package com.we10droid.app;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    private static final String CONFIG_NAME = "we10_config.ini";
    private static final String ISO_NAME = "game.iso";
    private File isoFile;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Minta izin All Files Access di Android 11+ (termasuk Android 13)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
                Toast.makeText(this, "Aktifkan izin akses semua file dulu", Toast.LENGTH_LONG).show();
                return;
            }
        }

        // Buat folder sendiri di /storage/emulated/0/WE10DROID
        File dataDir = new File(Environment.getExternalStorageDirectory(), "WE10DROID");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // Salin config jika belum ada
        File configFile = new File(dataDir, CONFIG_NAME);
        if (!configFile.exists()) {
            copyAssetToFile(CONFIG_NAME, configFile);
        }

        isoFile = new File(dataDir, ISO_NAME);

        // Bangun UI Menu ala Launcher
        buildMenuUI();
    }

    private void buildMenuUI() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(60, 40, 60, 40);

        // Background gradasi gelap ala PES/WE
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor("#0B162C"), Color.parseColor("#050A14")}
        );
        root.setBackground(bg);

        // Judul Game
        TextView title = new TextView(this);
        title.setText("WE10DROID");
        title.setTextSize(42);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("WINNING ELEVEN 10 • LAUNCHER");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.parseColor("#D4AF37"));
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.setMargins(0, 4, 0, 36);
        subtitle.setLayoutParams(subParams);
        root.addView(subtitle);

        // Status ISO
        statusText = new TextView(this);
        statusText.setTextSize(14);
        statusText.setGravity(Gravity.CENTER);
        if (isoFile.exists()) {
            statusText.setText("Status: game.iso siap dimainkan");
            statusText.setTextColor(Color.parseColor("#4ADE80"));
        } else {
            statusText.setText("Status: game.iso belum ada di Memori Internal/WE10DROID/");
            statusText.setTextColor(Color.parseColor("#F87171"));
        }
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statusParams.setMargins(0, 0, 0, 40);
        statusText.setLayoutParams(statusParams);
        root.addView(statusText);

        // Container Tombol Horizontal
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);

        Button playBtn = createStyledButton("MAIN", "#E11D48", "#FFFFFF");
        playBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchGameInEmulator();
            }
        });

        Button exitBtn = createStyledButton("KELUAR", "#1E293B", "#CBD5E1");
        exitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(340, 120);
        btnParams.setMargins(20, 0, 20, 0);
        playBtn.setLayoutParams(btnParams);
        exitBtn.setLayoutParams(btnParams);

        btnRow.addView(playBtn);
        btnRow.addView(exitBtn);
        root.addView(btnRow);

        setContentView(root);
    }

    private Button createStyledButton(String text, String bgColor, String textColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(18);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setTextColor(Color.parseColor(textColor));

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor(bgColor));
        shape.setCornerRadius(24);
        btn.setBackground(shape);
        return btn;
    }

    private void launchGameInEmulator() {
        if (!isoFile.exists()) {
            Toast.makeText(this, "Taruh file game.iso dulu di Memori Internal/WE10DROID/", Toast.LENGTH_LONG).show();
            return;
        }

        // Paket NetherSX2 / AetherSX2
        String targetPkg = "xyz.aethersx2.android";
        PackageManager pm = getPackageManager();
        Intent launchIntent = new Intent(Intent.ACTION_VIEW);
        launchIntent.setPackage(targetPkg);
        launchIntent.setClassName(targetPkg, "xyz.aethersx2.android.EmulationActivity");
        launchIntent.putExtra("bootPath", isoFile.getAbsolutePath());
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(launchIntent);
        } catch (Exception e) {
            // Fallback: buka aplikasi NetherSX2/AetherSX2 langsung kalau EmulationActivity dibatasi
            Intent fallback = pm.getLaunchIntentForPackage(targetPkg);
            if (fallback != null) {
                startActivity(fallback);
                Toast.makeText(this, "Membuka NetherSX2/AetherSX2...", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "NetherSX2 / AetherSX2 belum terinstall di HP ini", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void copyAssetToFile(String assetName, File outFile) {
        try (InputStream in = getAssets().open(assetName);
             OutputStream out = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        } catch (IOException e) {
            Toast.makeText(this, "Gagal menyalin config: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
