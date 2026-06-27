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

public class RegisterFragment extends Fragment {
    private TextInputEditText etUser, etPass, etPass2;
    private UserRepository userRepo;

    public RegisterFragment() { super(R.layout.fragment_register); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userRepo = new UserRepository(requireContext());

        etUser = view.findViewById(R.id.etUser);
        etPass = view.findViewById(R.id.etPass);
        etPass2 = view.findViewById(R.id.etPass2);
        MaterialButton btnReg = view.findViewById(R.id.btnReg);
        TextView tvLogin = view.findViewById(R.id.tvLogin);

        btnReg.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.auth_container, new LoginFragment())
                        .addToBackStack(null)
                        .commit());
    }

    private void attemptRegister() {
        String u = etUser.getText()==null?"":etUser.getText().toString().trim();
        String p1= etPass.getText()==null?"":etPass.getText().toString();
        String p2= etPass2.getText()==null?"":etPass2.getText().toString();

        if (u.isEmpty()||p1.isEmpty()||p2.isEmpty()) { Toast.makeText(requireContext(),"Popuni sva polja.",Toast.LENGTH_SHORT).show(); return; }
        if (!p1.equals(p2)) { Toast.makeText(requireContext(),"Lozinke se ne poklapaju.",Toast.LENGTH_SHORT).show(); return; }

        long id = userRepo.register(u, p1);
        if (id>0) {
            Prefs.saveSession(requireContext(), id, u);
            startActivity(new Intent(requireContext(), MainActivity.class));
            requireActivity().finish();
        } else Toast.makeText(requireContext(),"Korisnik postoji ili greška.",Toast.LENGTH_SHORT).show();
    }
}
