// putanja: ui/auth/AuthActivity.java
package com.mihajlo.musiclibrarydb.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.mihajlo.musiclibrarydb.R;
import com.mihajlo.musiclibrarydb.ui.main.MainActivity;
import com.mihajlo.musiclibrarydb.util.Prefs;

public class AuthActivity extends AppCompatActivity {
    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Prefs.isLoggedIn(this)) { startActivity(new Intent(this, MainActivity.class)); finish(); return; }
        setContentView(R.layout.activity_auth);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.auth_container, new LoginFragment())
                    .commit();
        }
    }
}
