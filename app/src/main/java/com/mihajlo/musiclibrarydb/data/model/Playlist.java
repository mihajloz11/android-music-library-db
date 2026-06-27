package com.mihajlo.musiclibrarydb.data.model;

public class Playlist {
    private long id;
    private String name;
    private String description;

    public Playlist() {}

    public Playlist(long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Playlist(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
}
