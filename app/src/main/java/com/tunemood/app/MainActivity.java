package com.tunemood.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tunemood.app.model.Mood;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMoods;
    private MoodAdapter moodAdapter;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rvMoods = findViewById(R.id.rvMoods);

        List<Mood> moods = new ArrayList<>();

        moods.add(new Mood("Happy", "https://images.unsplash.com/photo-1533738363-b7f9aef128ce?w=400"));
        moods.add(new Mood("Sad", "https://images.unsplash.com/photo-1517457373958-b7bdd4587205?w=800"));
        moods.add(new Mood("Energetic", "https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=800"));
        moods.add(new Mood("Chill", "https://images.unsplash.com/photo-1499364615650-ec38552f4f34?w=400"));
        moods.add(new Mood("Romantic", "https://images.unsplash.com/photo-1518621736915-f3b1c41bfd00?w=400"));
        moods.add(new Mood("Focus", "https://images.unsplash.com/photo-1484417894907-623942c8ee29?w=400"));
        moods.add(new Mood("Sleepy", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800"));
        moods.add(new Mood("Angry", "https://images.unsplash.com/photo-1519834785169-98be25ec3f84?w=800"));

        moodAdapter = new MoodAdapter(moods, mood -> {
            saveMoodHistory(mood.getName());

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            MoodSongsActivity.class
                    );

            intent.putExtra("MOOD", mood.getName());

            startActivity(intent);
        });

        rvMoods.setLayoutManager(
                new GridLayoutManager(this, 2)
        );

        rvMoods.setAdapter(moodAdapter);

        BottomNavigationView bottomNav =
                findViewById(R.id.bottomNavigation);

        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;
            }

            if (id == R.id.nav_playlist) {

                startActivity(
                        new Intent(
                                MainActivity.this,
                                PlaylistActivity.class
                        )
                );

                return true;
            }

            if (id == R.id.nav_profile) {

                startActivity(
                        new Intent(
                                MainActivity.this,
                                ProfileActivity.class
                        )
                );

                return true;
            }

            return false;
        });
    }

    private void saveMoodHistory(String moodName) {

        if (mAuth.getCurrentUser() == null)
            return;

        String userId =
                mAuth.getCurrentUser().getUid();

        Map<String, Object> historyItem =
                new HashMap<>();

        historyItem.put("mood", moodName);
        historyItem.put(
                "timestamp",
                com.google.firebase.Timestamp.now()
        );

        historyItem.put("userId", userId);

        db.collection("mood_history")
                .add(historyItem);
    }
}
