package com.tunemood.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tunemood.app.model.Song;

import java.util.List;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {

    public interface OnSongActionListener {
        void onSongClick(Song song);
        void onSaveSong(Song song);
    }

    private List<Song> songList;
    private List<Song> songListFull;
    private OnSongActionListener listener;

    public SongAdapter(List<Song> songList,
                       OnSongActionListener listener) {

        this.songList = songList;
        this.songListFull = new java.util.ArrayList<>(songList);
        this.listener = listener;
    }

    public void filter(String text) {

        songList.clear();

        if (text.isEmpty()) {
            songList.addAll(songListFull);
        } else {

            text = text.toLowerCase();

            for (Song song : songListFull) {

                if (song.title.toLowerCase().contains(text)
                        || song.artist.toLowerCase().contains(text)) {

                    songList.add(song);
                }
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_song,
                        parent,
                        false
                );

        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull SongViewHolder holder,
            int position) {

        Song song = songList.get(position);

        holder.tvTitle.setText(song.title);
        holder.tvArtist.setText(song.artist);

        Glide.with(holder.itemView.getContext())
                .load(song.artworkUrl)
                .into(holder.ivArtwork);

        holder.itemView.setOnClickListener(v ->
                listener.onSongClick(song));

        holder.btnSaveSong.setOnClickListener(v ->
                listener.onSaveSong(song));
    }

    @Override
    public int getItemCount() {
        return songList.size();
    }

    static class SongViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvArtist;
        ImageView ivArtwork;
        ImageButton btnSaveSong;

        public SongViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvSongTitle);
            tvArtist = itemView.findViewById(R.id.tvArtistName);
            ivArtwork = itemView.findViewById(R.id.ivArtwork);
            btnSaveSong = itemView.findViewById(R.id.btnSaveSong);
        }
    }
}