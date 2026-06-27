package com.mihajlo.musiclibrarydb.ui.song;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mihajlo.musiclibrarydb.R;
import com.mihajlo.musiclibrarydb.data.model.Song;
import com.mihajlo.musiclibrarydb.data.repo.SongRepository;
import com.mihajlo.musiclibrarydb.ui.common.adapter.SimpleListAdapter;

import java.util.ArrayList;
import java.util.List;

public class SongsListFragment extends Fragment {

    private SongRepository repo;
    private SimpleListAdapter adapter;
    private List<Song> current = new ArrayList<>();

    public SongsListFragment() { super(R.layout.fragment_list_simple); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = new SongRepository(requireContext());
        adapter = new SimpleListAdapter();

        RecyclerView rv = view.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        rv.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(((View) view.getParent()).getId(), new SongEditFragment())
                        .addToBackStack(null)
                        .commit());

        adapter.setOnItemClick((pos, value) -> {
            Song s = current.get(pos);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(((View) view.getParent()).getId(),
                            SongEditFragment.newInstance(s.getId()))
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override public void onResume() { super.onResume(); loadData(); }

    private void loadData() {
        current = repo.getAll(null);
        List<String> titles = new ArrayList<>();
        for (Song s : current) titles.add(s.getTitle());
        adapter.setItems(titles);
    }
}
