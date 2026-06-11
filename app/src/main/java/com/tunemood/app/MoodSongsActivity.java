package com.tunemood.app;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import com.tunemood.app.model.Song;
import com.tunemood.app.service.PlaybackService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class MoodSongsActivity extends AppCompatActivity {

    private String mood;
    private RecyclerView rvSongs;
    private SongAdapter songAdapter;
    private SearchView searchView;
    private TextView tvMoodTitle, tvNowPlaying, tvArtist;
    private ImageView ivNowPlayingArtwork;
    private LinearProgressIndicator miniPlayerProgress;
    private View playerControlPanel;
    private Button btnPlayPause;
    
    private MediaController mediaController;
    private ListenableFuture<MediaController> controllerFuture;
    private Handler handler = new Handler(android.os.Looper.getMainLooper());

    private List<Song> songList = new ArrayList<>();
    private Map<String, List<Song>> moodSongsMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_songs);

        mood = getIntent().getStringExtra("MOOD");
        if (mood == null) mood = "Happy";

        tvMoodTitle = findViewById(R.id.tvMoodTitle);
        rvSongs = findViewById(R.id.rvSongs);

        searchView = findViewById(R.id.searchView);
        android.widget.EditText searchText =
                searchView.findViewById(
                        androidx.appcompat.R.id.search_src_text
                );

        searchText.setTextColor(
                android.graphics.Color.WHITE
        );

        searchText.setHintTextColor(
                android.graphics.Color.parseColor("#9CA3AF")
        );

        searchText.setHighlightColor(
                android.graphics.Color.WHITE
        );

        android.widget.ImageView searchIcon =
                searchView.findViewById(
                        androidx.appcompat.R.id.search_mag_icon
                );

        searchIcon.setColorFilter(
                android.graphics.Color.WHITE
        );

        playerControlPanel = findViewById(R.id.playerControlPanel);
        tvNowPlaying = findViewById(R.id.tvNowPlaying);
        tvArtist = findViewById(R.id.tvArtist);
        ivNowPlayingArtwork = findViewById(R.id.ivNowPlayingArtwork);
        miniPlayerProgress = findViewById(R.id.miniPlayerProgress);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        BottomNavigationView bottomNav =
                findViewById(R.id.bottomNavigation);

        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {

                startActivity(
                        new Intent(
                                MoodSongsActivity.this,
                                MainActivity.class
                        )
                );

                return true;
            }

            if (id == R.id.nav_playlist) {

                startActivity(
                        new Intent(
                                MoodSongsActivity.this,
                                PlaylistActivity.class
                        )
                );

                return true;
            }

            if (id == R.id.nav_profile) {

                startActivity(
                        new Intent(
                                MoodSongsActivity.this,
                                ProfileActivity.class
                        )
                );

                return true;
            }

            return false;
        });

        tvMoodTitle.setText(mood + " Songs");

        initSongs();
        displaySongs();
        setupSearch();

        btnPlayPause.setOnClickListener(v -> {
            if (mediaController != null) {
                if (mediaController.isPlaying()) {
                    mediaController.pause();
                    btnPlayPause.setText("Play");
                } else {
                    mediaController.play();
                    btnPlayPause.setText("Pause");
                }
            }
        });

        playerControlPanel.setOnClickListener(v -> {
            startActivity(new Intent(this, PlayerActivity.class));
        });
    }

    private void initSongs() {
        // Hardcoded songs for demo (8-10 per mood)
        List<Song> happySongs = new ArrayList<>();
        happySongs.add(new Song("Summer Breeze", "Happy Artist", "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3", "https://picsum.photos/seed/happy1/200"));
        happySongs.add(new Song("Bright Day", "Sunshine", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", "https://picsum.photos/seed/happy2/200"));
        happySongs.add(new Song("Sunshine Ray", "Artist A", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3", "https://picsum.photos/seed/happy3/200"));
        happySongs.add(new Song("Good Vibes", "Artist B", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3", "https://picsum.photos/seed/happy4/200"));
        happySongs.add(new Song("Happy Dance", "Artist C", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3", "https://picsum.photos/seed/happy5/200"));
        happySongs.add(new Song("Morning Smile", "Artist D", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3", "https://picsum.photos/seed/happy6/200"));
        happySongs.add(new Song("Ocean Blue", "Artist E", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3", "https://picsum.photos/seed/happy7/200"));
        happySongs.add(new Song("Walk in Park", "Artist F", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3", "https://picsum.photos/seed/happy8/200"));

        List<Song> sadSongs = new ArrayList<>();
        sadSongs.add(new Song("Rainy Night", "Melancholy", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3", "https://picsum.photos/seed/sad1/200"));
        sadSongs.add(new Song("Lonely Road", "The Blues", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3", "https://picsum.photos/seed/sad2/200"));
        sadSongs.add(new Song("Missing You", "Artist G", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3", "https://picsum.photos/seed/sad3/200"));
        sadSongs.add(new Song("Shadows", "Artist H", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3", "https://picsum.photos/seed/sad4/200"));
        sadSongs.add(new Song("Last Goodbye", "Artist I", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3", "https://picsum.photos/seed/sad5/200"));
        sadSongs.add(new Song("Tears", "Artist J", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-17.mp3", "https://picsum.photos/seed/sad6/200"));
        sadSongs.add(new Song("Broken", "Artist K", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", "https://picsum.photos/seed/sad7/200"));
        sadSongs.add(new Song("Alone", "Artist L", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3", "https://picsum.photos/seed/sad8/200"));

        List<Song> chillSongs = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            chillSongs.add(new Song("Chill Track " + i, "Chill Artist", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-" + (i + 5) + ".mp3", "https://picsum.photos/seed/chill" + i + "/200"));
        }

        List<Song> energeticSongs = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            energeticSongs.add(new Song("Energy Hit " + i, "Power Band", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-" + (i + 10) + ".mp3", "https://picsum.photos/seed/energy" + i + "/200"));
        }

        moodSongsMap.put("Happy", happySongs);
        moodSongsMap.put("Sad", sadSongs);
        moodSongsMap.put("Chill", chillSongs);
        moodSongsMap.put("Energetic", energeticSongs);
        moodSongsMap.put("Romantic", chillSongs); // Reusing for demo
        moodSongsMap.put("Focus", energeticSongs);
        moodSongsMap.put("Sleepy", sadSongs);
        moodSongsMap.put("Angry", energeticSongs);

        songList = moodSongsMap.getOrDefault(mood, happySongs);
    }

    private void displaySongs() {
        songAdapter = new SongAdapter(
                songList,
                new SongAdapter.OnSongActionListener() {

                    @Override
                    public void onSongClick(Song song) {
                        playSong(song);
                    }

                    @Override
                    public void onSaveSong(Song song) {

                        if (com.google.firebase.auth.FirebaseAuth
                                .getInstance()
                                .getCurrentUser() == null)
                            return;

                        String uid =
                                com.google.firebase.auth.FirebaseAuth
                                        .getInstance()
                                        .getCurrentUser()
                                        .getUid();

                        com.google.firebase.firestore.FirebaseFirestore
                                .getInstance()
                                .collection("users")
                                .document(uid)
                                .collection("playlist")
                                .add(song)
                                .addOnSuccessListener(
                                        documentReference ->
                                                Toast.makeText(
                                                        MoodSongsActivity.this,
                                                        "Added To Playlist",
                                                        Toast.LENGTH_SHORT
                                                ).show()
                                );
                    }
                }
        );
        rvSongs.setLayoutManager(new LinearLayoutManager(this));
        rvSongs.setNestedScrollingEnabled(true);
        rvSongs.setAdapter(songAdapter);
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (songAdapter != null) {
                    songAdapter.filter(newText);
                }
                return true;
            }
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

    private void startProgressUpdate() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (mediaController != null && mediaController.isPlaying()) {
                    long duration = mediaController.getDuration();
                    long position = mediaController.getCurrentPosition();
                    if (duration > 0) {
                        int progress = (int) ((position * 100) / duration);
                        miniPlayerProgress.setProgress(progress);
                    }
                }
                handler.postDelayed(this, 1000);
            }
        });
    }

    private void initializeController() {
        SessionToken sessionToken = new SessionToken(this, new ComponentName(this, PlaybackService.class));
        controllerFuture = new MediaController.Builder(this, sessionToken).buildAsync();
        controllerFuture.addListener(() -> {
            try {
                mediaController = controllerFuture.get();
                mediaController.addListener(new Player.Listener() {
                    @Override
                    public void onMediaItemTransition(MediaItem mediaItem, int reason) {
                        if (mediaItem != null && mediaItem.mediaMetadata != null) {
                            tvNowPlaying.setText(mediaItem.mediaMetadata.title);
                            tvArtist.setText(mediaItem.mediaMetadata.artist);
                            Glide.with(MoodSongsActivity.this)
                                    .load(mediaItem.mediaMetadata.artworkUri)
                                    .into(ivNowPlayingArtwork);
                        }
                    }

                    @Override
                    public void onPlaybackStateChanged(int playbackState) {
                        if (playbackState == Player.STATE_READY) {
                            startProgressUpdate();
                        }
                    }

                    @Override
                    public void onIsPlayingChanged(boolean isPlaying) {
                        btnPlayPause.setText(isPlaying ? "Pause" : "Play");
                    }

                    @Override
                    public void onPlayerError(androidx.media3.common.PlaybackException error) {
                        Toast.makeText(MoodSongsActivity.this, "Playback Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Failed to connect to playback service", Toast.LENGTH_SHORT).show();
            }
        }, MoreExecutors.directExecutor());
    }

    private void playSong(Song song) {
        if (mediaController == null) return;

        List<MediaItem> mediaItems = new ArrayList<>();
        int startIndex = 0;
        for (int i = 0; i < songList.size(); i++) {
            Song s = songList.get(i);
            MediaItem item = new MediaItem.Builder()
                    .setUri(s.url)
                    .setMediaMetadata(new androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(s.title)
                            .setArtist(s.artist)
                            .setArtworkUri(android.net.Uri.parse(s.artworkUrl))
                            .build())
                    .build();
            mediaItems.add(item);
            if (s.url.equals(song.url)) {
                startIndex = i;
            }
        }

        mediaController.setMediaItems(mediaItems, startIndex, 0);
        mediaController.prepare();
        mediaController.play();

        playerControlPanel.setVisibility(View.VISIBLE);
        updateMiniPlayerUI(song);
    }

    private void updateMiniPlayerUI(Song song) {
        tvNowPlaying.setText(song.title);
        tvArtist.setText(song.artist);
        Glide.with(this).load(song.artworkUrl).into(ivNowPlayingArtwork);
        btnPlayPause.setText("Pause");
    }
}
