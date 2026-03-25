package com.example.cinefast;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

public class MainActivity extends AppCompatActivity {
    FragmentManager manager;
    HomeFragment homeFragment;
    SeatSelectionFragment seatSelectionFragment;
    SnacksFragment snacksFragment;
    TicketSummaryFragment ticketSummaryFragment;
    Movie selectedMovie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            return insets;
        });
        init();
    }

    public void showSeatSelection(Movie movie) {
        seatSelectionFragment.loadMovie(movie);
        selectedMovie = movie;
        getSupportFragmentManager().beginTransaction()
                .hide(homeFragment)
                .show(seatSelectionFragment)
                .hide(snacksFragment)
                .hide(ticketSummaryFragment)
                .addToBackStack(null)
                .commit();
    }

    private void init(){
        manager = getSupportFragmentManager();
        homeFragment = (HomeFragment) manager.findFragmentById(R.id.home_frag);
        seatSelectionFragment = (SeatSelectionFragment) manager.findFragmentById(R.id.seat_select_frag);
        snacksFragment = (SnacksFragment) manager.findFragmentById(R.id.snacks_frag);
        ticketSummaryFragment = (TicketSummaryFragment) manager.findFragmentById(R.id.ticket_summary_frag);
        manager.beginTransaction()
                .show(homeFragment)
                .hide(seatSelectionFragment)
                .hide(snacksFragment)
                .hide(ticketSummaryFragment)
                .commit();
        selectedMovie = null;
    }
}