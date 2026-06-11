package com.tunemood.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvEmail;
    private TextView tvSavedSongs;
    private TextView tvMoodHistory;
    private TextView tvAvatar;
    private Button btnLogout;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvEmail = findViewById(R.id.tvEmail);
        tvSavedSongs = findViewById(R.id.tvSavedSongs);
        tvMoodHistory = findViewById(R.id.tvMoodHistory);
        tvAvatar = findViewById(R.id.tvAvatar);
        btnLogout = findViewById(R.id.btnLogout);

        BottomNavigationView bottomNav =
                findViewById(R.id.bottomNavigation);

        bottomNav.setSelectedItemId(R.id.nav_profile);

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(
                        new Intent(
                                ProfileActivity.this,
                                MainActivity.class
                        )
                );
                return true;
            }

            if (id == R.id.nav_playlist) {
                startActivity(
                        new Intent(
                                ProfileActivity.this,
                                PlaylistActivity.class
                        )
                );
                return true;
            }

            return id == R.id.nav_profile;
        });

        if (auth.getCurrentUser() != null) {

            String uid = auth.getCurrentUser().getUid();

            String email =
                    auth.getCurrentUser().getEmail();

            tvEmail.setText(email);

            if (email != null && !email.isEmpty()) {
                tvAvatar.setText(
                        String.valueOf(
                                Character.toUpperCase(
                                        email.charAt(0)
                                )
                        )
                );
            }

            db.collection("users")
                    .document(uid)
                    .collection("playlist")
                    .get()
                    .addOnSuccessListener(snapshot ->
                            tvSavedSongs.setText(
                                    String.valueOf(snapshot.size())
                            ));

            db.collection("mood_history")
                    .whereEqualTo("userId", uid)
                    .get()
                    .addOnSuccessListener(snapshot ->
                            tvMoodHistory.setText(
                                    String.valueOf(snapshot.size())
                            ));
        }

        btnLogout.setOnClickListener(v -> {

            auth.signOut();

            startActivity(
                    new Intent(
                            ProfileActivity.this,
                            LoginActivity.class
                    )
            );

            finishAffinity();
        });
    }
}