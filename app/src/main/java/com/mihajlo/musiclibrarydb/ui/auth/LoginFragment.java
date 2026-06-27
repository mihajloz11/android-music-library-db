package com.mihajlo.musiclibrarydb.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mihajlo.musiclibrarydb.R;
import com.mihajlo.musiclibrarydb.data.repo.UserRepository;
import com.mihajlo.musiclibrarydb.ui.main.MainActivity;
import com.mihajlo.musiclibrarydb.util.Prefs;

public class LoginFragment extends Fragment {
    private TextInputEditText etUser, etPass;
    private UserRepository userRepo;

    public LoginFragment() { super(R.layout.fragment_login); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userRepo = new UserRepository(requireContext());

        etUser = view.findViewById(R.id.etUser);
        etPass = view.findViewById(R.id.etPass);
        MaterialButton btnLogin = view.findViewById(R.id.btnLogin);
        TextView tvRegister = view.findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegister.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.auth_container, new RegisterFragment())
                        .addToBackStack(null)
                        .commit()
        );
    }

    private void attemptLogin() {
        String u = etUser.getText() == null ? "" : etUser.getText().toString().trim();
        String p = etPass.getText() == null ? "" : etPass.getText().toString();

        if (u.isEmpty() || p.isEmpty()) { Toast.makeText(requireContext(),"Unesi korisničko ime i lozinku.",Toast.LENGTH_SHORT).show(); return; }

        long userId = userRepo.login(u, p);
        if (userId > 0) {
            Prefs.saveSession(requireContext(), userId, u);
            startActivity(new Intent(requireContext(), MainActivity.class));
            requireActivity().finish();
        } else {
            Toast.makeText(requireContext(), "Neispravni kredencijali.", Toast.LENGTH_SHORT).show();
        }
    }
}
