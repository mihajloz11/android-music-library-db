package com.mihajlo.musiclibrarydb.data.model;

public class Artist {
    private long id;
    private String name;

    public Artist() { }

    public Artist(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Artist(String name) {
        this.name = name;
    }

    public long getId() { return id; }
    public String getName() { return name; }

    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
}
