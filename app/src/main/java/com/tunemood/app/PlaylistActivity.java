package com.tunemood.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.tunemood.app.model.Song;

import java.util.ArrayList;
import java.util.List;

public class PlaylistActivity extends AppCompatActivity {

    private RecyclerView rvPlaylist;
    private TextView tvEmptyPlaylist;
    private TextView tvSongCount;
    private View emptyStateCard;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private PlaylistAdapter adapter;
    private final List<Song> playlistSongs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist);

        rvPlaylist = findViewById(R.id.rvPlaylist);
        tvEmptyPlaylist = findViewById(R.id.tvEmptyPlaylist);
        tvSongCount = findViewById(R.id.tvSongCount);
        emptyStateCard = findViewById(R.id.emptyStateCard);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        BottomNavigationView bottomNav =
                findViewById(R.id.bottomNavigation);

        bottomNav.setSelectedItemId(R.id.nav_playlist);

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(
                        new Intent(
                                PlaylistActivity.this,
                                MainActivity.class
                        )
                );
                return true;
            }

            if (id == R.id.nav_profile) {
                startActivity(
                        new Intent(
                                PlaylistActivity.this,
                                ProfileActivity.class
                        )
                );
                return true;
            }

            return id == R.id.nav_playlist;
        });

        adapter = new PlaylistAdapter(
                playlistSongs,
                new PlaylistAdapter.PlaylistListener() {

                    @Override
                    public void onSongClick(Song song) {
                        Toast.makeText(
                                PlaylistActivity.this,
                                song.title,
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onRemoveClick(Song song) {
                        removeSong(song);
                    }
                });

        rvPlaylist.setLayoutManager(
                new LinearLayoutManager(this));

        rvPlaylist.setAdapter(adapter);

        loadPlaylist();
    }

    private void loadPlaylist() {

        if (auth.getCurrentUser() == null)
            return;

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .collection("playlist")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    playlistSongs.clear();

                    for (QueryDocumentSnapshot doc :
                            queryDocumentSnapshots) {

                        Song song =
                                doc.toObject(Song.class);

                        playlistSongs.add(song);
                    }

                    adapter.notifyDataSetChanged();

                    tvSongCount.setText(
                            playlistSongs.size() +
                                    " songs saved"
                    );

                    if (playlistSongs.isEmpty()) {

                        emptyStateCard.setVisibility(
                                View.VISIBLE
                        );

                        rvPlaylist.setVisibility(
                                View.GONE
                        );

                    } else {

                        emptyStateCard.setVisibility(
                                View.GONE
                        );

                        rvPlaylist.setVisibility(
                                View.VISIBLE
                        );
                    }
                });
    }

    private void removeSong(
            @NonNull Song song
    ) {

        if (auth.getCurrentUser() == null)
            return;

        String uid =
                auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .collection("playlist")
                .whereEqualTo(
                        "url",
                        song.url
                )
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    querySnapshot
                            .getDocuments()
                            .forEach(doc ->
                                    doc.getReference()
                                            .delete());

                    loadPlaylist();

                    Toast.makeText(
                            this,
                            "Removed from Favorites",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
}