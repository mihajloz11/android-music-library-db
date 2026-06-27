package com.mihajlo.musiclibrarydb.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.mihajlo.musiclibrarydb.R;
import com.mihajlo.musiclibrarydb.ui.auth.AuthActivity;
import com.mihajlo.musiclibrarydb.ui.common.ListHostActivity;
import com.mihajlo.musiclibrarydb.util.Prefs;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!Prefs.isLoggedIn(this)) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        Button bArtists = findViewById(R.id.btnArtists);
        Button bGenres  = findViewById(R.id.btnGenres);
        Button bSongs   = findViewById(R.id.btnSongs);
        Button bLogout  = findViewById(R.id.btnLogout);

        bArtists.setOnClickListener(v -> startActivity(
                new Intent(this, ListHostActivity.class)
                        .putExtra(ListHostActivity.EXTRA_SCREEN, ListHostActivity.SCREEN_ARTISTS)));

        bGenres.setOnClickListener(v -> startActivity(
                new Intent(this, ListHostActivity.class)
                        .putExtra(ListHostActivity.EXTRA_SCREEN, ListHostActivity.SCREEN_GENRES)));

        bSongs.setOnClickListener(v -> startActivity(
                new Intent(this, ListHostActivity.class)
                        .putExtra(ListHostActivity.EXTRA_SCREEN, ListHostActivity.SCREEN_SONGS)));

        bLogout.setOnClickListener(v -> {
            Prefs.logout(this);
            startActivity(new Intent(this, AuthActivity.class));
            finish();
        });
    }
}
