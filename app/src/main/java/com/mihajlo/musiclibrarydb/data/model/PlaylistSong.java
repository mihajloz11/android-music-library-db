package com.mihajlo.musiclibrarydb.data.model;

/** Veza M-N između Playlist i Song; ključ je (playlistId, songId). */
public class PlaylistSong {
    private long playlistId;
    private long songId;

    public PlaylistSong() {}

    public PlaylistSong(long playlistId, long songId) {
        this.playlistId = playlistId;
        this.songId = songId;
    }

    public long getPlaylistId() { return playlistId; }
    public long getSongId() { return songId; }

    public void setPlaylistId(long playlistId) { this.playlistId = playlistId; }
    public void setSongId(long songId) { this.songId = songId; }
}
