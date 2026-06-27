package com.mihajlo.musiclibrarydb.data.model;

public class Song {
    private long id;
    private String title;
    private long artistId;
    private long genreId;
    private Integer year;      // može biti null
    private Integer duration;  // sekunde, može biti null

    public Song() { }

    public Song(long id, String title, long artistId, long genreId, Integer year, Integer duration) {
        this.id = id;
        this.title = title;
        this.artistId = artistId;
        this.genreId = genreId;
        this.year = year;
        this.duration = duration;
    }

    public Song(String title, long artistId, long genreId, Integer year, Integer duration) {
        this.title = title;
        this.artistId = artistId;
        this.genreId = genreId;
        this.year = year;
        this.duration = duration;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public long getArtistId() { return artistId; }
    public long getGenreId() { return genreId; }
    public Integer getYear() { return year; }
    public Integer getDuration() { return duration; }

    public void setId(long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setArtistId(long artistId) { this.artistId = artistId; }
    public void setGenreId(long genreId) { this.genreId = genreId; }
    public void setYear(Integer year) { this.year = year; }
    public void setDuration(Integer duration) { this.duration = duration; }
}
