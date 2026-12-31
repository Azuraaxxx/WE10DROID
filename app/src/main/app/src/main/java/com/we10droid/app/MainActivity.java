package com.we10droid.app;

import android.app.Activity;
import android.os.Bundle;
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

        File dataDir = getExternalFilesDir(null);
        if (dataDir == null) {
            Toast.makeText(this, "Gagal mengakses penyimpanan", Toast.LENGTH_LONG).show();
            return;
        }

        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // 1. Otomatis salin konfigurasi optimal Snapdragon 680 saat pertama dibuka
        File configFile = new File(dataDir, CONFIG_NAME);
        if (!configFile.exists()) {
            copyAssetToFile(CONFIG_NAME, configFile);
        }

        // 2. Cek keberadaan file ISO WE 10
        File isoFile = new File(dataDir, ISO_NAME);
        if (!isoFile.exists()) {
            Toast.makeText(
                this,
                "Taruh file game.iso di:\n" + dataDir.getAbsolutePath(),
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
