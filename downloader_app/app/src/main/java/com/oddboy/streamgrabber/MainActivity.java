package com.oddboy.streamgrabber;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;

public class MainActivity extends AppCompatActivity {

    private TextView tvAudioPath;
    private TextView tvVideoPath;
    private MaterialSwitch switchDirect;
    private MaterialSwitch switchAutoDismiss;

    private final ActivityResultLauncher<Intent> audioFolderLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri treeUri = result.getData().getData();
                    if (treeUri != null) {
                        getContentResolver().takePersistableUriPermission(
                                treeUri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        );
                        Prefs.setAudioFolderUri(this, treeUri);
                        updateFolderLabels();
                        Toast.makeText(this, "Audio folder saved!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> videoFolderLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri treeUri = result.getData().getData();
                    if (treeUri != null) {
                        getContentResolver().takePersistableUriPermission(
                                treeUri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        );
                        Prefs.setVideoFolderUri(this, treeUri);
                        updateFolderLabels();
                        Toast.makeText(this, "Video folder saved!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvAudioPath = findViewById(R.id.tv_audio_path);
        tvVideoPath = findViewById(R.id.tv_video_path);
        switchDirect = findViewById(R.id.switch_direct_download);
        switchAutoDismiss = findViewById(R.id.switch_auto_dismiss);

        MaterialButton btnAudio = findViewById(R.id.btn_choose_audio_folder);
        MaterialButton btnVideo = findViewById(R.id.btn_choose_video_folder);

        updateFolderLabels();

        btnAudio.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION |
                    Intent.FLAG_GRANT_READ_URI_PERMISSION |
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            audioFolderLauncher.launch(intent);
        });

        btnVideo.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION |
                    Intent.FLAG_GRANT_READ_URI_PERMISSION |
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            videoFolderLauncher.launch(intent);
        });

        switchDirect.setChecked(Prefs.isDirectDownload(this));
        switchDirect.setOnCheckedChangeListener((btn, isChecked) -> {
            Prefs.setDirectDownload(this, isChecked);
            Toast.makeText(this, isChecked ? "Direct Download: ON (No pop-up)" : "Direct Download: OFF (Shows pop-up)", Toast.LENGTH_SHORT).show();
        });

        switchAutoDismiss.setChecked(Prefs.isAutoDismiss(this));
        switchAutoDismiss.setOnCheckedChangeListener((btn, isChecked) -> {
            Prefs.setAutoDismiss(this, isChecked);
        });
    }

    private void updateFolderLabels() {
        Uri audioUri = Prefs.getAudioFolderUri(this);
        if (audioUri != null) {
            tvAudioPath.setText("Selected: " + audioUri.getPath());
        } else {
            tvAudioPath.setText("Not selected (Default: /sdcard/Music/)");
        }

        Uri videoUri = Prefs.getVideoFolderUri(this);
        if (videoUri != null) {
            tvVideoPath.setText("Selected: " + videoUri.getPath());
        } else {
            tvVideoPath.setText("Not selected (Default: /sdcard/Movies/)");
        }
    }
}
