package com.mihajlo.musiclibrarydb.ui.genre;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mihajlo.musiclibrarydb.R;
import com.mihajlo.musiclibrarydb.data.model.Genre;
import com.mihajlo.musiclibrarydb.data.repo.GenreRepository;

public class GenreEditFragment extends Fragment {

    private static final String ARG_ID = "id";
    private static final String ARG_NAME = "name";

    public static GenreEditFragment newInstance(long id, String name) {
        Bundle b = new Bundle();
        b.putLong(ARG_ID, id);
        b.putString(ARG_NAME, name);
        GenreEditFragment f = new GenreEditFragment();
        f.setArguments(b);
        return f;
    }

    public GenreEditFragment() { super(R.layout.fragment_genre_edit); }

    private TextInputEditText etName;
    private MaterialButton btnSave, btnDelete;
    private GenreRepository repo;
    private Long editId = null;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = new GenreRepository(requireContext());

        etName   = view.findViewById(R.id.etName);
        btnSave  = view.findViewById(R.id.btnSave);
        btnDelete= view.findViewById(R.id.btnDelete);

        // Ako smo došli u režimu izmjene, popuni polja
        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_ID)) {
            editId = args.getLong(ARG_ID);
            etName.setText(args.getString(ARG_NAME, ""));
            btnDelete.setVisibility(View.VISIBLE);
        }

        btnSave.setOnClickListener(v -> onSave());
        btnDelete.setOnClickListener(v -> onDelete());
    }

    private void onSave() {
        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Unesi naziv žanra.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok;
        if (editId == null) {
            ok = repo.insert(new Genre(name)) > 0;
        } else {
            ok = repo.update(new Genre(editId, name));
        }

        Toast.makeText(requireContext(), ok ? "Sačuvano." : "Greška (duplikat?)", Toast.LENGTH_SHORT).show();
        if (ok) requireActivity().onBackPressed();
    }

    private void onDelete() {
        if (editId == null) return;
        boolean ok = repo.delete(editId);
        Toast.makeText(requireContext(), ok ? "Obrisano." : "Brisanje onemogućeno (povezane pjesme?)", Toast.LENGTH_SHORT).show();
        if (ok) requireActivity().onBackPressed();
    }
}
