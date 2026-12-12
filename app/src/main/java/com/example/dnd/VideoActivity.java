package com.example.dnd;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.VideoView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.BundleCompat;
import android.view.View;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
public class VideoActivity extends AppCompatActivity {

    private static final String EXTRA_VIDEO_URI = "video_uri";
    private static final String EXTRA_NEXT_INTENT = "next_intent";

    private boolean navigated = false;
    private Intent nextIntent;

    // Универсальный метод запуска видеопроигрывателя
    public static Intent createIntent(
            Context context,
            Uri videoUri,
            Intent nextIntent
    ) {
        Intent intent = new Intent(context, VideoActivity.class);

        intent.putExtra(EXTRA_VIDEO_URI, videoUri.toString());
        intent.putExtra(EXTRA_NEXT_INTENT, nextIntent);

        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Полноэкранный режим
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        controller.hide(WindowInsetsCompat.Type.systemBars());

        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
        // Останавливаем фоновую музыку
        MusicManager.pause();

        setContentView(R.layout.activity_video);

        VideoView videoView = findViewById(R.id.videoView);

        String videoUriString = getIntent().getStringExtra(EXTRA_VIDEO_URI);

        nextIntent = BundleCompat.getParcelable(
                getIntent().getExtras(),
                EXTRA_NEXT_INTENT,
                Intent.class
        );

        if (videoUriString == null || nextIntent == null) {
            resumeMusic();
            finish();
            return;
        }

        Uri videoUri = Uri.parse(videoUriString);

        videoView.setVideoURI(videoUri);

        videoView.setOnPreparedListener(mediaPlayer -> {
            mediaPlayer.setLooping(false);
            videoView.start();
        });

        videoView.setOnCompletionListener(mediaPlayer -> {
            openNextScreen();
        });

        videoView.setOnErrorListener((mediaPlayer, what, extra) -> {
            openNextScreen();
            return true;
        });
        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (!navigated) {
                            navigated = true;
                            resumeMusic();
                        }

                        finish();
                    }
                });
    }

    private void openNextScreen() {
        if (navigated) {
            return;
        }

        navigated = true;

        // Возобновляем фоновую музыку
        resumeMusic();

        if (nextIntent != null) {
            startActivity(nextIntent);
        }

        finish();
    }

    private void resumeMusic() {
        MusicManager.start(getApplicationContext());
    }


    @Override
    protected void onDestroy() {
        // Дополнительная страховка на случай закрытия Activity
        if (!navigated) {
            navigated = true;
            resumeMusic();
        }

        super.onDestroy();
    }

}