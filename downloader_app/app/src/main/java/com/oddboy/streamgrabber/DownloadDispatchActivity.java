package com.oddboy.streamgrabber;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DownloadDispatchActivity extends AppCompatActivity {

    private String targetUrl = "";
    private String parsedTitle = "Resolving track...";
    private String parsedArtist = "YouTube Music";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        if (intent != null) {
            if (Intent.ACTION_SEND.equals(intent.getAction()) && "text/plain".equals(intent.getType())) {
                String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
                if (sharedText != null) {
                    targetUrl = extractUrl(sharedText);
                    parseTitleAndArtist(sharedText);
                }
            } else if (Intent.ACTION_VIEW.equals(intent.getAction())) {
                Uri data = intent.getData();
                if (data != null) {
                    targetUrl = data.toString();
                }
            }
        }

        if (targetUrl.isEmpty()) {
            Toast.makeText(this, "No valid media link found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 1. Direct Download Mode (Zero UI popup)
        if (Prefs.isDirectDownload(this)) {
            triggerDownload(Prefs.getDefaultFormat(this), Prefs.getAudioQuality(this));
            finish();
            return;
        }

        // 2. Interactive AMOLED Bottom Sheet
        setContentView(R.layout.dialog_download);

        TextView tvTitle = findViewById(R.id.dialog_song_title);
        TextView tvArtist = findViewById(R.id.dialog_artist_name);
        ChipGroup groupFormat = findViewById(R.id.chip_group_format);
        ChipGroup groupQuality = findViewById(R.id.chip_group_quality);
        MaterialButton btnDownload = findViewById(R.id.btn_start_download);

        tvTitle.setText(parsedTitle);
        tvArtist.setText(parsedArtist);

        // Format switch dynamic quality changes
        groupFormat.setOnCheckedStateChangeListener((group, checkedIds) -> {
            boolean isM4a = checkedIds.contains(R.id.chip_m4a);
            updateQualityChips(groupQuality, isM4a);
        });

        btnDownload.setOnClickListener(v -> {
            boolean isM4a = groupFormat.getCheckedChipId() == R.id.chip_m4a;
            String format = isM4a ? "m4a" : "mp4";
            String quality = getSelectedQuality(groupQuality, isM4a);
            triggerDownload(format, quality);
            finish();
        });
    }

    private void updateQualityChips(ChipGroup group, boolean isM4a) {
        Chip q1 = findViewById(R.id.chip_q1);
        Chip q2 = findViewById(R.id.chip_q2);
        Chip q3 = findViewById(R.id.chip_q3);

        if (isM4a) {
            q1.setText("320 kbps (Master)");
            q2.setText("256 kbps");
            q3.setText("128 kbps");
        } else {
            q1.setText("1080p (Full HD)");
            q2.setText("720p (HD)");
            q3.setText("480p");
        }
    }

    private String getSelectedQuality(ChipGroup group, boolean isM4a) {
        int id = group.getCheckedChipId();
        if (id == R.id.chip_q1) return isM4a ? "320k" : "1080p";
        if (id == R.id.chip_q2) return isM4a ? "256k" : "720p";
        return isM4a ? "128k" : "480p";
    }

    private void triggerDownload(String format, String quality) {
        Intent serviceIntent = new Intent(this, DownloadService.class);
        serviceIntent.putExtra("target_url", targetUrl);
        serviceIntent.putExtra("format", format);
        serviceIntent.putExtra("quality", quality);
        serviceIntent.putExtra("title_hint", parsedTitle);
        serviceIntent.putExtra("artist_hint", parsedArtist);
        startForegroundService(serviceIntent);
    }

    private String extractUrl(String text) {
        Pattern pattern = Pattern.compile("https?://\\S+");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return text.trim();
    }

    private void parseTitleAndArtist(String text) {
        String clean = text.replaceAll("https?://\\S+", "").trim();
        if (clean.contains(" - ")) {
            String[] parts = clean.split(" - ", 2);
            parsedTitle = parts[0].trim();
            parsedArtist = parts[1].trim();
        } else if (!clean.isEmpty()) {
            parsedTitle = clean;
            parsedArtist = "Audio";
        }
    }
}
