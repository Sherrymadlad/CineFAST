package com.example.cinefast;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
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

        List<Movie> movies = getMoviesFromJSON();

        RecyclerView recyclerView = view.findViewById(R.id.moviesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(new MovieAdapter(getContext(), movies));
    }

    private List<Movie> getMoviesFromJSON() {

        List<Movie> movieList = new ArrayList<>();

        try {
            String json = loadJSONFromAssets();

            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);

                Movie movie = new Movie(
                        obj.getString("posterLink"),
                        obj.getString("name"),
                        obj.getString("description"),
                        obj.getString("trailerLink"),
                        obj.getBoolean("isComing")
                );

                movieList.add(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return movieList;
    }

    private String loadJSONFromAssets() {
        try {
            InputStream is = requireContext().getAssets().open("current_movies.json");
            int size = is.available();

            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            return new String(buffer, "UTF-8");

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}