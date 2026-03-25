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
        movies.add(new Movie("movie5", "Movie Title 5", "Genre / 120 min", "https://youtube.com/..."));
        movies.add(new Movie("movie6", "Movie Title 6", "Genre / 130 min", "https://youtube.com/..."));
        movies.add(new Movie("movie7", "Movie Title 7", "Genre / 115 min", "https://youtube.com/..."));
        movies.add(new Movie("movie8", "Movie Title 8", "Genre / 140 min", "https://youtube.com/..."));

        RecyclerView recyclerView = view.findViewById(R.id.moviesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(new MovieAdapter(getContext(), movies));
    }
}