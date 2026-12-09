package com.bparvej.memorychess.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bparvej.memorychess.R;
import com.bparvej.memorychess.audio.SoundManager;
import com.google.android.material.button.MaterialButton;

public class SplashActivity extends AppCompatActivity {

    private ImageView btnSoundToggle;
    private SplashBoardView splashBoardView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View root = findViewById(R.id.root_splash);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
                Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
                v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
                return WindowInsetsCompat.CONSUMED;
            });
        }

        btnSoundToggle = findViewById(R.id.btn_sound_toggle);
        splashBoardView = findViewById(R.id.splash_board_view);
        MaterialButton btnPlay = findViewById(R.id.btn_play);

        updateSoundToggleUI();

        btnSoundToggle.setOnClickListener(v -> {
            SoundManager.getInstance().toggleMute();
            updateSoundToggleUI();
        });

        btnPlay.setOnClickListener(v -> {
            SoundManager.getInstance().playClickSound();
            Intent intent = new Intent(SplashActivity.this, GameActivity.class);
            startActivity(intent);
        });
    }

    private void updateSoundToggleUI() {
        boolean isMuted = SoundManager.getInstance().isMuted();
        btnSoundToggle.setImageResource(isMuted ? R.drawable.ic_volume_off : R.drawable.ic_volume_up);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (splashBoardView != null) {
            splashBoardView.startAnimation();
        }
        updateSoundToggleUI();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (splashBoardView != null) {
            splashBoardView.stopAnimation();
        }
    }
}
