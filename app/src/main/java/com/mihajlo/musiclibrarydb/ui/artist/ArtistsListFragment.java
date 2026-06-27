package com.mihajlo.musiclibrarydb.ui.artist;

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
import com.mihajlo.musiclibrarydb.data.model.Artist;
import com.mihajlo.musiclibrarydb.data.repo.ArtistRepository;
import com.mihajlo.musiclibrarydb.ui.common.adapter.SimpleListAdapter;

import java.util.ArrayList;
import java.util.List;

public class ArtistsListFragment extends Fragment {

    private ArtistRepository repo;
    private SimpleListAdapter adapter;
    private List<Artist> current = new ArrayList<>();

    public ArtistsListFragment() { super(R.layout.fragment_list_simple); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = new ArtistRepository(requireContext());
        adapter = new SimpleListAdapter();

        RecyclerView rv = view.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        rv.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(((View) view.getParent()).getId(), new ArtistEditFragment())
                        .addToBackStack(null)
                        .commit());

        adapter.setOnItemClick((pos, value) -> {
            Artist a = current.get(pos);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(((View) view.getParent()).getId(),
                            ArtistEditFragment.newInstance(a.getId(), a.getName()))
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override public void onResume() { super.onResume(); loadData(); }

    private void loadData() {
        current = repo.getAll(null);
        List<String> names = new ArrayList<>();
        for (Artist a : current) names.add(a.getName());
        adapter.setItems(names);
    }
}
