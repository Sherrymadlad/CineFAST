package com.example.cinefast;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private final Context context;
    private final List<Movie> movieList;

    public MovieAdapter(Context context, List<Movie> movieList) {
        this.context = context;
        this.movieList = movieList;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.tvName.setText(movie.getName());
        holder.tvDescription.setText(movie.getDescription());

        // Load poster image from drawable by name
        int resId = context.getResources().getIdentifier(
                movie.getPosterLink(), "drawable", context.getPackageName()
        );
        holder.imgPoster.setImageResource(resId);

        holder.btnTrailer.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(movie.getTrailerLink()));
            context.startActivity(intent);
        });

        holder.btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(context, SeatSelectionScreen.class);
            intent.putExtra("movie_name", movie.getName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView imgPoster;
        TextView tvName, tvDescription;
        MaterialButton btnBook, btnTrailer;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPoster      = itemView.findViewById(R.id.imgPoster);
            tvName         = itemView.findViewById(R.id.tvMovieName);
            tvDescription  = itemView.findViewById(R.id.tvDescription);
            btnBook        = itemView.findViewById(R.id.btnBook);
            btnTrailer     = itemView.findViewById(R.id.btnTrailer);
        }
    }
}