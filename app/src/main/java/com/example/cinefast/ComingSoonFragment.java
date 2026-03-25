package com.example.cinefast;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ComingSoonFragment extends Fragment {

    public ComingSoonFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_movie_list, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<Movie> movies = new ArrayList<>();
        movies.add(new Movie("barbie", "Barbie 2", "Drama / 120 min", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", true));
        movies.add(new Movie("minecraft", "Minecraft Again", "Fantasy / 130 min", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", true));
        movies.add(new Movie("iceage", "Ice Age 999", "\uD83E\uDD76 / 115 min", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", true));
        movies.add(new Movie("bombenheimer", "Bombenheimer", "Boom / 140 min", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", true));

        RecyclerView recyclerView = view.findViewById(R.id.moviesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(new MovieAdapter(getContext(), movies));
    }
}