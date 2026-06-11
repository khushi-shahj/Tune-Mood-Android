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

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {

    public interface PlaylistListener {
        void onSongClick(Song song);
        void onRemoveClick(Song song);
    }

    private final List<Song> songs;
    private final PlaylistListener listener;

    public PlaylistAdapter(List<Song> songs, PlaylistListener listener) {
        this.songs = songs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_playlist_song, parent, false);

        return new PlaylistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {

        Song song = songs.get(position);

        holder.tvTitle.setText(song.title);
        holder.tvArtist.setText(song.artist);

        Glide.with(holder.itemView.getContext())
                .load(song.artworkUrl)
                .into(holder.ivArtwork);

        holder.itemView.setOnClickListener(v ->
                listener.onSongClick(song));

        holder.btnRemove.setOnClickListener(v ->
                listener.onRemoveClick(song));
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    static class PlaylistViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvArtist;
        ImageView ivArtwork;
        ImageButton btnRemove;

        public PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvPlaylistTitle);
            tvArtist = itemView.findViewById(R.id.tvPlaylistArtist);
            ivArtwork = itemView.findViewById(R.id.ivPlaylistArtwork);
            btnRemove = itemView.findViewById(R.id.btnRemoveSong);
        }
    }
}