package com.mihajlo.musiclibrarydb.ui.artist;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mihajlo.musiclibrarydb.R;
import com.mihajlo.musiclibrarydb.data.model.Artist;
import com.mihajlo.musiclibrarydb.data.repo.ArtistRepository;

public class ArtistEditFragment extends Fragment {

    private static final String ARG_ID = "id";
    private static final String ARG_NAME = "name";

    public static ArtistEditFragment newInstance(long id, String name) {
        Bundle b = new Bundle();
        b.putLong(ARG_ID, id);
        b.putString(ARG_NAME, name);
        ArtistEditFragment f = new ArtistEditFragment();
        f.setArguments(b);
        return f;
    }

    public ArtistEditFragment() { super(R.layout.fragment_artist_edit); }

    private TextInputEditText etName;
    private MaterialButton btnSave, btnDelete;
    private ArtistRepository repo;
    private Long editId = null;

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = new ArtistRepository(requireContext());

        etName = view.findViewById(R.id.etName);
        btnSave = view.findViewById(R.id.btnSave);
        btnDelete = view.findViewById(R.id.btnDelete);

        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_ID)) {
            editId = args.getLong(ARG_ID);
            etName.setText(args.getString(ARG_NAME,""));
            btnDelete.setVisibility(View.VISIBLE);
        }

        btnSave.setOnClickListener(v -> onSave());
        btnDelete.setOnClickListener(v -> onDelete());
    }

    private void onSave() {
        String name = etName.getText()==null?"":etName.getText().toString().trim();
        if (name.isEmpty()) { Toast.makeText(requireContext(),"Unesi naziv.",Toast.LENGTH_SHORT).show(); return; }
        boolean ok = (editId==null)
                ? repo.insert(new Artist(name))>0
                : repo.update(new Artist(editId, name));
        Toast.makeText(requireContext(), ok?"Sačuvano.":"Greška (duplikat?).", Toast.LENGTH_SHORT).show();
        if (ok) requireActivity().onBackPressed();
    }

    private void onDelete() {
        if (editId==null) return;
        boolean ok = repo.delete(editId);
        Toast.makeText(requireContext(), ok?"Obrisano.":"Brisanje onemogućeno (povezane pjesme?)", Toast.LENGTH_SHORT).show();
        if (ok) requireActivity().onBackPressed();
    }
}
