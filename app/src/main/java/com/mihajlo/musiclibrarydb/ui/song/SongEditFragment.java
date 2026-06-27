package com.mihajlo.musiclibrarydb.ui.song;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mihajlo.musiclibrarydb.R;
import com.mihajlo.musiclibrarydb.data.model.Artist;
import com.mihajlo.musiclibrarydb.data.model.Genre;
import com.mihajlo.musiclibrarydb.data.model.Song;
import com.mihajlo.musiclibrarydb.data.repo.ArtistRepository;
import com.mihajlo.musiclibrarydb.data.repo.GenreRepository;
import com.mihajlo.musiclibrarydb.data.repo.SongRepository;

import java.util.ArrayList;
import java.util.List;

public class SongEditFragment extends Fragment {

    private static final String ARG_ID = "id";
    public static SongEditFragment newInstance(long id) {
        Bundle b = new Bundle(); b.putLong(ARG_ID, id);
        SongEditFragment f = new SongEditFragment(); f.setArguments(b); return f;
    }

    public SongEditFragment() { super(R.layout.fragment_song_edit); }

    private TextInputEditText etTitle, etYear, etDuration;
    private Spinner spArtist, spGenre;
    private MaterialButton btnSave, btnDelete;

    private SongRepository songRepo;
    private ArtistRepository artistRepo;
    private GenreRepository genreRepo;

    private List<Artist> artists = new ArrayList<>();
    private List<Genre>  genres  = new ArrayList<>();
    private Long editId = null;

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        songRepo = new SongRepository(requireContext());
        artistRepo = new ArtistRepository(requireContext());
        genreRepo  = new GenreRepository(requireContext());

        etTitle = view.findViewById(R.id.etTitle);
        etYear = view.findViewById(R.id.etYear);
        etDuration = view.findViewById(R.id.etDuration);
        spArtist = view.findViewById(R.id.spArtist);
        spGenre  = view.findViewById(R.id.spGenre);
        btnSave = view.findViewById(R.id.btnSave);
        btnDelete = view.findViewById(R.id.btnDelete);

        // napuni spinnere
        artists = artistRepo.getAll(null);
        genres  = genreRepo.getAll();
        ArrayAdapter<String> a1 = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, mapArtists(artists));
        ArrayAdapter<String> a2 = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, mapGenres(genres));
        spArtist.setAdapter(a1);
        spGenre.setAdapter(a2);

        // ako je edit
        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_ID)) {
            editId = args.getLong(ARG_ID);
            Song s = songRepo.getById(editId);
            if (s != null) {
                etTitle.setText(s.getTitle());
                if (s.getYear()!=null) etYear.setText(String.valueOf(s.getYear()));
                if (s.getDuration()!=null) etDuration.setText(String.valueOf(s.getDuration()));
                selectSpinnerById(spArtist, artists, s.getArtistId());
                selectSpinnerById(spGenre, genres, s.getGenreId());
                btnDelete.setVisibility(View.VISIBLE);
            }
        }

        btnSave.setOnClickListener(v -> onSave());
        btnDelete.setOnClickListener(v -> onDelete());
    }

    private List<String> mapArtists(List<Artist> list) {
        List<String> out = new ArrayList<>(); for (Artist a: list) out.add(a.getName()); return out;
    }
    private List<String> mapGenres(List<Genre> list) {
        List<String> out = new ArrayList<>(); for (Genre g: list) out.add(g.getName()); return out;
    }
    private <T> void selectSpinnerById(Spinner sp, List<?> list, long id) {
        int idx = 0;
        for (int i=0;i<list.size();i++) {
            Object o = list.get(i);
            long oid = (o instanceof Artist) ? ((Artist)o).getId() : ((Genre)o).getId();
            if (oid == id) { idx = i; break; }
        }
        sp.setSelection(idx);
    }

    private void onSave() {
        String title = etTitle.getText()==null?"":etTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) { Toast.makeText(requireContext(),"Unesi naslov.",Toast.LENGTH_SHORT).show(); return; }

        long artistId = artists.get(spArtist.getSelectedItemPosition()).getId();
        long genreId  = genres.get(spGenre.getSelectedItemPosition()).getId();

        Integer year = parseIntOrNull(etYear);
        Integer dur  = parseIntOrNull(etDuration);

        boolean ok;
        if (editId == null) {
            long id = songRepo.insert(new Song(title, artistId, genreId, year, dur));
            ok = id > 0;
        } else {
            ok = songRepo.update(new Song(editId, title, artistId, genreId, year, dur));
        }

        Toast.makeText(requireContext(), ok?"Sačuvano.":"Greška.", Toast.LENGTH_SHORT).show();
        if (ok) requireActivity().onBackPressed();
    }

    private void onDelete() {
        if (editId == null) return;
        boolean ok = songRepo.delete(editId);
        Toast.makeText(requireContext(), ok?"Obrisano.":"Greška.", Toast.LENGTH_SHORT).show();
        if (ok) requireActivity().onBackPressed();
    }

    private Integer parseIntOrNull(TextInputEditText et) {
        String t = et.getText()==null?"":et.getText().toString().trim();
        if (t.isEmpty()) return null;
        try { return Integer.parseInt(t); } catch (NumberFormatException e) { return null; }
    }
}
