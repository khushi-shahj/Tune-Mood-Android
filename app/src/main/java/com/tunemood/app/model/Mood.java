package com.tunemood.app.model;

public class Mood {
    private String name;
    private String imageUrl;

    public Mood(String name, String imageUrl) {
        this.name = name;
        this.imageUrl = imageUrl;
    }

    public String getName() {
        return name;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
