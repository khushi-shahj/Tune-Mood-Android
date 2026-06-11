package com.tunemood.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tunemood.app.model.Mood;

import java.util.List;

public class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.MoodViewHolder> {

    private final List<Mood> moodList;
    private final OnMoodClickListener listener;

    public interface OnMoodClickListener {
        void onMoodClick(Mood mood);
    }

    public MoodAdapter(
            List<Mood> moodList,
            OnMoodClickListener listener
    ) {
        this.moodList = moodList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_mood,
                        parent,
                        false
                );

        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MoodViewHolder holder,
            int position
    ) {

        Mood mood = moodList.get(position);

        holder.tvMoodName.setText(
                mood.getName()
        );

        Glide.with(holder.itemView.getContext())
                .load(mood.getImageUrl())
                .into(holder.ivMoodImage);

        switch (mood.getName()) {

            case "Happy":
                holder.tvMoodEmoji.setText("😊");
                holder.tvMoodSubtitle.setText("Sunshine & smiles");
                break;

            case "Sad":
                holder.tvMoodEmoji.setText("😢");
                holder.tvMoodSubtitle.setText("Slow & reflective");
                break;

            case "Energetic":
                holder.tvMoodEmoji.setText("⚡");
                holder.tvMoodSubtitle.setText("Pump it up");
                break;

            case "Chill":
                holder.tvMoodEmoji.setText("🌊");
                holder.tvMoodSubtitle.setText("Laid back vibes");
                break;

            case "Romantic":
                holder.tvMoodEmoji.setText("💕");
                holder.tvMoodSubtitle.setText("Feel the love");
                break;

            case "Focus":
                holder.tvMoodEmoji.setText("🎯");
                holder.tvMoodSubtitle.setText("Deep work mode");
                break;

            case "Sleepy":
                holder.tvMoodEmoji.setText("🌙");
                holder.tvMoodSubtitle.setText("Drift away");
                break;

            case "Angry":
                holder.tvMoodEmoji.setText("🔥");
                holder.tvMoodSubtitle.setText("Let it out");
                break;
        }

        holder.itemView.setOnClickListener(
                v -> listener.onMoodClick(mood)
        );
    }

    @Override
    public int getItemCount() {
        return moodList.size();
    }

    static class MoodViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvMoodName;
        TextView tvMoodEmoji;
        TextView tvMoodSubtitle;
        ImageView ivMoodImage;

        public MoodViewHolder(
                @NonNull View itemView
        ) {
            super(itemView);

            tvMoodName =
                    itemView.findViewById(
                            R.id.tvMoodName
                    );

            tvMoodEmoji =
                    itemView.findViewById(
                            R.id.tvMoodEmoji
                    );

            tvMoodSubtitle =
                    itemView.findViewById(
                            R.id.tvMoodSubtitle
                    );

            ivMoodImage =
                    itemView.findViewById(
                            R.id.ivMoodImage
                    );
        }
    }
}