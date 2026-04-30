package com.example.cinefast;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class SeatSelectionFragment extends Fragment {

    TextView tvMovieName, tvSeatCount, tvPrice;
    ImageButton btnBack;
    MaterialButton btnBookSeats, btnProceedSnacks, btnComingSoon, btnWatchTrailer;
    private final Set<Integer> selectedSeats = new HashSet<>();
    private Movie currentMovie;
    RelativeLayout rlSeats;

    public SeatSelectionFragment() {
    }

    public void loadMovie(Movie movie) {
        if (currentMovie != null && currentMovie.getName().equals(movie.getName())) {
            return;
        }

        currentMovie = movie;
        selectedSeats.clear();

        if (tvMovieName != null) tvMovieName.setText(movie.getName());
        if (tvSeatCount != null) tvSeatCount.setText(R.string.seats_0);
        if (tvPrice != null)     tvPrice.setText(R.string.price_0_pkr);
        if (btnBookSeats != null)     btnBookSeats.setEnabled(false);
        if (btnProceedSnacks != null) btnProceedSnacks.setEnabled(false);

        applyMovieMode(movie);
        resetSeatButtons(movie);
    }

    public void resetState() {
        currentMovie = null;
        selectedSeats.clear();
        if (tvSeatCount != null) tvSeatCount.setText(R.string.seats_0);
        if (tvPrice != null)     tvPrice.setText(R.string.price_0_pkr);
        if (btnBookSeats != null)     btnBookSeats.setEnabled(false);
        if (btnProceedSnacks != null) btnProceedSnacks.setEnabled(false);
    }

    private void resetSeatButtons(Movie movie) {
        if (getView() == null) return;

        ProgressBar progressBar = requireView().findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);
        rlSeats.setVisibility(View.GONE);

        ((MainActivity) requireActivity())
                .getBookedSeatsForMovie(movie.getName(), bookedSeats -> {

                    if (getView() == null) return;

                    progressBar.setVisibility(View.GONE);
                    rlSeats.setVisibility(View.VISIBLE);

                    for (int i = 1; i <= 60; i++) {

                        int seatId = getResources().getIdentifier(
                                "seat_" + i,
                                "id",
                                requireActivity().getPackageName()
                        );

                        MaterialButton seatButton = requireView().findViewById(seatId);
                        if (seatButton == null) continue;

                        if (bookedSeats.contains(i)) {
                            seatButton.setBackgroundResource(R.drawable.seat_booked);
                            seatButton.setEnabled(false);
                        } else {
                            seatButton.setBackgroundResource(R.drawable.seat_available);
                            seatButton.setEnabled(!movie.getComing());
                        }
                    }
                });
    }

    private void applyMovieMode(Movie movie) {
        if (movie.getComing()) {
            btnBookSeats.setVisibility(View.GONE);
            btnProceedSnacks.setVisibility(View.GONE);
            btnComingSoon.setVisibility(View.VISIBLE);
            btnWatchTrailer.setVisibility(View.VISIBLE);

            btnComingSoon.setEnabled(false);
            btnWatchTrailer.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(movie.getTrailerLink()));
                startActivity(intent);
            });
        } else {
            btnBookSeats.setVisibility(View.VISIBLE);
            btnProceedSnacks.setVisibility(View.VISIBLE);
            btnComingSoon.setVisibility(View.GONE);
            btnWatchTrailer.setVisibility(View.GONE);

            btnBookSeats.setEnabled(false);
            btnProceedSnacks.setEnabled(false);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_seat_selection, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        init(view);
        setupSeats();

        tvSeatCount.setText(R.string.seats_0);
        tvPrice.setText(R.string.price_0_pkr);
        btnBookSeats.setEnabled(false);
        btnProceedSnacks.setEnabled(false);
        btnComingSoon.setVisibility(View.GONE);
        btnWatchTrailer.setVisibility(View.GONE);

        btnBack.setOnClickListener(v ->
                ((MainActivity) requireActivity()).getOnBackPressedDispatcher().onBackPressed()
        );

        btnBookSeats.setOnClickListener(v -> {
            ((MainActivity) requireActivity()).showTicketSummaryDirect(
                    Integer.parseInt(tvPrice.getText().toString().replace("Price: ", "").replace("pkr", "").trim()),
                    new ArrayList<>(selectedSeats)
            );
        });

        btnProceedSnacks.setOnClickListener(v -> {
            ((MainActivity) requireActivity()).showSnacks(
                    Integer.parseInt(tvPrice.getText().toString().replace("Price: ", "").replace("pkr", "").trim()),
                    new ArrayList<>(selectedSeats)
            );
        });
    }

    private void init(View view) {
        tvMovieName = view.findViewById(R.id.tvMovieName);
        btnBack = view.findViewById(R.id.btnBack);
        btnBookSeats = view.findViewById(R.id.btnBookSeats);
        btnProceedSnacks = view.findViewById(R.id.btnProceedSnacks);
        btnComingSoon = view.findViewById(R.id.btnComingSoon);
        btnWatchTrailer = view.findViewById(R.id.btnWatchTrailer);
        tvSeatCount = view.findViewById(R.id.tvSeatCount);
        tvPrice = view.findViewById(R.id.tvPrice);
        rlSeats = view.findViewById(R.id.rlSeats);
    }

    private void setupSeats() {
        for (int i = 1; i <= 60; i++) {
            int seatId = getResources().getIdentifier("seat_" + i, "id", requireActivity().getPackageName());
            MaterialButton seatButton = requireView().findViewById(seatId);
            if (seatButton == null) continue;

            int finalI = i;

            seatButton.setOnClickListener(v -> {
                if (selectedSeats.contains(finalI)) {
                    selectedSeats.remove(finalI);
                    seatButton.setBackgroundResource(R.drawable.seat_available);
                    int count = Integer.parseInt(tvSeatCount.getText().toString().replace("Seats: ", "").trim()) - 1;
                    tvSeatCount.setText("Seats: " + count);
                    tvPrice.setText("Price: " + (Integer.parseInt(
                            tvPrice.getText().toString().replace("Price: ", "").replace("pkr", "").trim()
                    ) - 1000));
                    if (count == 0) {
                        btnBookSeats.setEnabled(false);
                        btnProceedSnacks.setEnabled(false);
                    }
                } else {
                    selectedSeats.add(finalI);
                    seatButton.setBackgroundResource(R.drawable.seat_selected);
                    int count = Integer.parseInt(tvSeatCount.getText().toString().replace("Seats: ", "").trim()) + 1;
                    tvSeatCount.setText("Seats: " + count);
                    tvPrice.setText("Price: " + (Integer.parseInt(
                            tvPrice.getText().toString().replace("Price: ", "").replace("pkr", "").trim()
                    ) + 1000));
                    if (count == 1) {
                        btnBookSeats.setEnabled(true);
                        btnProceedSnacks.setEnabled(true);
                    }
                }
            });
        }
    }
}