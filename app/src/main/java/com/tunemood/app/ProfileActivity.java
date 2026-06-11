package com.tunemood.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvEmail;
    private TextView tvSavedSongs;
    private TextView tvMoodHistory;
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
        btnLogout = findViewById(R.id.btnLogout);

        if (auth.getCurrentUser() != null) {

            String uid = auth.getCurrentUser().getUid();

            tvEmail.setText(auth.getCurrentUser().getEmail());

            db.collection("users")
                    .document(uid)
                    .collection("playlist")
                    .get()
                    .addOnSuccessListener(snapshot ->
                            tvSavedSongs.setText(
                                    "Saved Songs: " + snapshot.size()
                            ));

            db.collection("mood_history")
                    .whereEqualTo("userId", uid)
                    .get()
                    .addOnSuccessListener(snapshot ->
                            tvMoodHistory.setText(
                                    "Mood Searches: " + snapshot.size()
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