package com.example.cinefast;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    FragmentManager manager;
    HomeFragment homeFragment;
    SeatSelectionFragment seatSelectionFragment;
    SnacksFragment snacksFragment;
    TicketSummaryFragment ticketSummaryFragment;

    // MainActivity owns all booking data
    Movie selectedMovie;
    ArrayList<Integer> selectedSeats;
    int totalSeatPrice;
    ArrayList<Snack> selectedSnacks;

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

    // Called from MovieAdapter
    public void showSeatSelection(Movie movie) {
        selectedMovie = movie;
        seatSelectionFragment.loadMovie(movie);
        getSupportFragmentManager().beginTransaction()
                .hide(homeFragment)
                .show(seatSelectionFragment)
                .hide(snacksFragment)
                .hide(ticketSummaryFragment)
                .addToBackStack(null)
                .commit();
    }

    // Called from SeatSelectionFragment — stores seats and price, shows snacks
    public void showSnacks(int totalPrice, ArrayList<Integer> seats) {
        this.totalSeatPrice = totalPrice;
        this.selectedSeats = seats;
        snacksFragment.loadData(selectedMovie.getName());

        getSupportFragmentManager().beginTransaction()
                .hide(homeFragment)
                .hide(seatSelectionFragment)
                .show(snacksFragment)
                .hide(ticketSummaryFragment)
                .addToBackStack(null)
                .commit();
    }

    // Called from SnacksFragment — stores snack counts, shows summary
    public void showTicketSummary(ArrayList<Snack> snacks) {
        this.selectedSnacks = snacks;
        Toast.makeText(this, "Ticket booked!", Toast.LENGTH_SHORT).show();

        ticketSummaryFragment.loadData(
                selectedMovie.getName(),
                totalSeatPrice,
                selectedSeats,
                selectedSnacks
        );

        getSupportFragmentManager().beginTransaction()
                .hide(homeFragment)
                .hide(seatSelectionFragment)
                .hide(snacksFragment)
                .show(ticketSummaryFragment)
                .addToBackStack(null)
                .commit();
    }

    public void showTicketSummaryDirect(int totalPrice, ArrayList<Integer> seats) {
        this.totalSeatPrice = totalPrice;
        this.selectedSeats = seats;
        showTicketSummary(new ArrayList<>());
    }

    private void init() {
        manager = getSupportFragmentManager();
        homeFragment          = (HomeFragment)          manager.findFragmentById(R.id.home_frag);
        seatSelectionFragment = (SeatSelectionFragment) manager.findFragmentById(R.id.seat_select_frag);
        snacksFragment        = (SnacksFragment)        manager.findFragmentById(R.id.snacks_frag);
        ticketSummaryFragment = (TicketSummaryFragment) manager.findFragmentById(R.id.ticket_summary_frag);
        manager.beginTransaction()
                .show(homeFragment)
                .hide(seatSelectionFragment)
                .hide(snacksFragment)
                .hide(ticketSummaryFragment)
                .commit();
        selectedMovie = null;
        selectedSeats = null;
        totalSeatPrice = 0;
        selectedSnacks = null;
    }
}