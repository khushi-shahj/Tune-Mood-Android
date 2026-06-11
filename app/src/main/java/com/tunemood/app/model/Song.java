package com.tunemood.app.model;

public class Song {

    public String title;
    public String artist;
    public String url;
    public String artworkUrl;

    // Required by Firestore
    public Song() {
    }

    public Song(String title, String artist, String url, String artworkUrl) {
        this.title = title;
        this.artist = artist;
        this.url = url;
        this.artworkUrl = artworkUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getUrl() {
        return url;
    }

    public String getArtworkUrl() {
        return artworkUrl;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setArtworkUrl(String artworkUrl) {
        this.artworkUrl = artworkUrl;
    }
}