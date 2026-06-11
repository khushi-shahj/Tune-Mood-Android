package com.tunemood.app;

import android.content.ComponentName;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;

import com.bumptech.glide.Glide;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import com.tunemood.app.service.PlaybackService;

import java.util.concurrent.ExecutionException;

public class PlayerActivity extends AppCompatActivity {

    private ImageView ivBigAlbumArt;
    private TextView tvPlayerSongTitle, tvPlayerArtist, tvCurrentTime, tvTotalTime;
    private SeekBar playerSeekBar;
    private ImageButton btnBack, btnSkipPrevious, btnBigPlayPause, btnSkipNext;

    private MediaController mediaController;
    private ListenableFuture<MediaController> controllerFuture;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        initViews();
        setupListeners();
    }

    private void initViews() {
        ivBigAlbumArt = findViewById(R.id.ivBigAlbumArt);
        tvPlayerSongTitle = findViewById(R.id.tvPlayerSongTitle);
        tvPlayerArtist = findViewById(R.id.tvPlayerArtist);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        playerSeekBar = findViewById(R.id.playerSeekBar);
        btnBack = findViewById(R.id.btnBack);
        btnSkipPrevious = findViewById(R.id.btnSkipPrevious);
        btnBigPlayPause = findViewById(R.id.btnBigPlayPause);
        btnSkipNext = findViewById(R.id.btnSkipNext);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnBigPlayPause.setOnClickListener(v -> {
            if (mediaController != null) {
                if (mediaController.isPlaying()) {
                    mediaController.pause();
                } else {
                    mediaController.play();
                }
            }
        });

        btnSkipNext.setOnClickListener(v -> {
            if (mediaController != null) mediaController.seekToNext();
        });

        btnSkipPrevious.setOnClickListener(v -> {
            if (mediaController != null) mediaController.seekToPrevious();
        });

        playerSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaController != null) {
                    mediaController.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        initializeController();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (controllerFuture != null) {
            MediaController.releaseFuture(controllerFuture);
        }
        handler.removeCallbacksAndMessages(null);
    }

    private void initializeController() {
        SessionToken sessionToken = new SessionToken(this, new ComponentName(this, PlaybackService.class));
        controllerFuture = new MediaController.Builder(this, sessionToken).buildAsync();
        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                updateUI();
                mediaController.addListener(new Player.Listener() {
                    @Override
                    public void onMediaItemTransition(MediaItem mediaItem, int reason) {
                        updateUI();
                    }

                    @Override
                    public void onIsPlayingChanged(boolean isPlaying) {
                        btnBigPlayPause.setImageResource(isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
                    }

                    @Override
                    public void onPlaybackStateChanged(int playbackState) {
                        if (playbackState == Player.STATE_READY) {
                            playerSeekBar.setMax((int) mediaController.getDuration());
                            tvTotalTime.setText(formatTime(mediaController.getDuration()));
                        }
                    }
                });
                startProgressUpdate();
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Error connecting to player", Toast.LENGTH_SHORT).show();
            }
        }, MoreExecutors.directExecutor());
    }

    private void updateUI() {
        if (mediaController == null || mediaController.getCurrentMediaItem() == null) return;
        MediaItem item = mediaController.getCurrentMediaItem();
        tvPlayerSongTitle.setText(item.mediaMetadata.title);
        tvPlayerArtist.setText(item.mediaMetadata.artist);
        
        // Artwork from metadata extras or just assuming it's passed somehow? 
        // Media3 doesn't easily store artwork URL in basic metadata, but we can set it as URI.
        if (item.mediaMetadata.artworkUri != null) {
            Glide.with(this).load(item.mediaMetadata.artworkUri).into(ivBigAlbumArt);
        }

        btnBigPlayPause.setImageResource(mediaController.isPlaying() ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
    }

    private void startProgressUpdate() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (mediaController != null && mediaController.isPlaying()) {
                    int currentPos = (int) mediaController.getCurrentPosition();
                    playerSeekBar.setProgress(currentPos);
                    tvCurrentTime.setText(formatTime(currentPos));
                }
                handler.postDelayed(this, 1000);
            }
        });
    }

    private String formatTime(long millis) {
        int seconds = (int) (millis / 1000) % 60;
        int minutes = (int) ((millis / (1000 * 60)) % 60);
        return String.format("%d:%02d", minutes, seconds);
    }
}
