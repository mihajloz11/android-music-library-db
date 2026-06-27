package com.mihajlo.musiclibrarydb.ui.genre;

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
import com.mihajlo.musiclibrarydb.data.model.Genre;
import com.mihajlo.musiclibrarydb.data.repo.GenreRepository;
import com.mihajlo.musiclibrarydb.ui.common.adapter.SimpleListAdapter;

import java.util.ArrayList;
import java.util.List;

public class GenresListFragment extends Fragment {

    private GenreRepository repo;
    private SimpleListAdapter adapter;
    private List<Genre> current = new ArrayList<>();

    public GenresListFragment() { super(R.layout.fragment_list_simple); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = new GenreRepository(requireContext());
        adapter = new SimpleListAdapter();

        RecyclerView rv = view.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        rv.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(((View) view.getParent()).getId(), new GenreEditFragment())
                        .addToBackStack(null)
                        .commit());

        adapter.setOnItemClick((pos, value) -> {
            Genre g = current.get(pos);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(((View) view.getParent()).getId(),
                            GenreEditFragment.newInstance(g.getId(), g.getName()))
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override public void onResume() { super.onResume(); loadData(); }

    private void loadData() {
        current = repo.getAll();
        List<String> names = new ArrayList<>();
        for (Genre g : current) names.add(g.getName());
        adapter.setItems(names);
    }
}
