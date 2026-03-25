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

public class NowShowingFragment extends Fragment {

    public NowShowingFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_movie_list, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<Movie> movies = new ArrayList<>();
        movies.add(new Movie("thedarkknight", "The Dark Knight",         "Action • 152 min", "https://www.youtube.com/watch?v=EXeTwQWrcwY", false));
        movies.add(new Movie("inception",     "Inception",               "Sci-Fi • 148 min", "https://www.youtube.com/watch?v=YoHD9XEInc0", false));
        movies.add(new Movie("interstellar",  "Interstellar",            "Sci-Fi • 169 min", "https://www.youtube.com/watch?v=zSWdZVtXT7E", false));
        movies.add(new Movie("shawshank",     "The Shawshank Redemption","Drama • 142 min",  "https://www.youtube.com/watch?v=PLl99DlL6b4", false));

        RecyclerView recyclerView = view.findViewById(R.id.moviesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(new MovieAdapter(getContext(), movies));
    }
}