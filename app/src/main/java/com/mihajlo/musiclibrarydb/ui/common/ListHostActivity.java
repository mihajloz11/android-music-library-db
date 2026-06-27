package com.mihajlo.musiclibrarydb.ui.common;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.mihajlo.musiclibrarydb.ui.artist.ArtistsListFragment;
import com.mihajlo.musiclibrarydb.ui.genre.GenresListFragment;
import com.mihajlo.musiclibrarydb.ui.song.SongsListFragment;

public class ListHostActivity extends AppCompatActivity {

    public static final String EXTRA_SCREEN  = "screen";
    public static final String SCREEN_ARTISTS = "artists";
    public static final String SCREEN_GENRES  = "genres";
    public static final String SCREEN_SONGS   = "songs";   // NEW

    private int containerId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        containerId = ViewGroup.generateViewId();
        root.setId(containerId);
        setContentView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        if (savedInstanceState == null) {
            String screen = getIntent().getStringExtra(EXTRA_SCREEN);
            Fragment f;
            if (SCREEN_GENRES.equals(screen)) {
                f = new GenresListFragment();
            } else if (SCREEN_SONGS.equals(screen)) {
                f = new SongsListFragment();
            } else {
                f = new ArtistsListFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(containerId, f)
                    .commit();
        }
    }
}
