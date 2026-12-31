package com.we10droid.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    private static final String CONFIG_NAME = "we10_config.ini";
    private static final String ISO_NAME = "game.iso";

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

        // Otomatis salin konfigurasi optimal Snapdragon 680
        File configFile = new File(dataDir, CONFIG_NAME);
        if (!configFile.exists()) {
            copyAssetToFile(CONFIG_NAME, configFile);
        }

        // Cek keberadaan file ISO WE 10
        File isoFile = new File(dataDir, ISO_NAME);
        if (!isoFile.exists()) {
            Toast.makeText(
                this,
                "Taruh file game.iso di folder:\nMemori Internal/WE10DROID/",
                Toast.LENGTH_LONG
            ).show();
        } else {
            Toast.makeText(this, "WE10DROID siap! Memuat game...", Toast.LENGTH_SHORT).show();
            // Nanti di sini dihubungkan ke native engine boot / lib*.so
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
