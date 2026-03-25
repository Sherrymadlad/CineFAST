package com.example.cinefast;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    FragmentManager manager;
    HomeFragment homeFragment;
    SeatSelectionFragment seatSelectionFragment;
    SnacksFragment snacksFragment;
    TicketSummaryFragment ticketSummaryFragment;

    Movie selectedMovie;
    ArrayList<Integer> selectedSeats;
    int totalSeatPrice;
    ArrayList<Snack> selectedSnacks;

    enum Screen { HOME, SEAT_SELECTION, SNACKS, SUMMARY }
    Screen currentScreen = Screen.HOME;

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

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                switch (currentScreen) {
                    case SEAT_SELECTION:
                        currentScreen = Screen.HOME;
                        showOnly(homeFragment);
                        break;

                    case SNACKS:
                        currentScreen = Screen.SEAT_SELECTION;
                        showOnly(seatSelectionFragment);
                        break;

                    case SUMMARY:
                        seatSelectionFragment.resetState();
                        currentScreen = Screen.HOME;
                        showOnly(homeFragment);
                        break;

                    case HOME:
                    default:
                        finish();
                        break;
                }
            }
        });
    }

    public void showSeatSelection(Movie movie) {
        selectedMovie = movie;
        seatSelectionFragment.loadMovie(movie);
        currentScreen = Screen.SEAT_SELECTION;
        showOnly(seatSelectionFragment);
    }

    public void showSnacks(int totalPrice, ArrayList<Integer> seats) {
        this.totalSeatPrice = totalPrice;
        this.selectedSeats = seats;
        snacksFragment.loadData();
        currentScreen = Screen.SNACKS;
        showOnly(snacksFragment);
    }

    public void showTicketSummary(ArrayList<Snack> snacks) {
        this.selectedSnacks = snacks;
        saveBookedSeats();
        ticketSummaryFragment.loadData(
                selectedMovie.getName(),
                totalSeatPrice,
                selectedSeats,
                selectedSnacks
        );
        currentScreen = Screen.SUMMARY;
        showOnly(ticketSummaryFragment);
    }

    public void showTicketSummaryDirect(int totalPrice, ArrayList<Integer> seats) {
        this.totalSeatPrice = totalPrice;
        this.selectedSeats = seats;
        showTicketSummary(new ArrayList<>());
    }

    private void saveBookedSeats() {
        if (selectedMovie == null || selectedSeats == null) return;
        SharedPreferences prefs = getSharedPreferences("booked_seats", Context.MODE_PRIVATE);
        String key = "seats_" + selectedMovie.getName();

        // Merge with existing booked seats for this movie
        Set<String> existing = prefs.getStringSet(key, new HashSet<>());
        Set<String> merged = new HashSet<>(existing);
        for (int seat : selectedSeats) merged.add(String.valueOf(seat));

        prefs.edit().putStringSet(key, merged).apply();

        Toast.makeText(this,"Seats booked successfully", Toast.LENGTH_SHORT).show();
    }

    public void resetBookedSeats(){
        seatSelectionFragment.resetState();
    }

    public Set<Integer> getBookedSeatsForMovie(String movieName) {
        SharedPreferences prefs = getSharedPreferences("booked_seats", Context.MODE_PRIVATE);
        Set<String> stored = prefs.getStringSet("seats_" + movieName, new HashSet<>());
        Set<Integer> result = new HashSet<>();
        for (String s : stored) result.add(Integer.parseInt(s));
        return result;
    }

    private void showOnly(androidx.fragment.app.Fragment target) {
        manager.beginTransaction()
                .hide(homeFragment)
                .hide(seatSelectionFragment)
                .hide(snacksFragment)
                .hide(ticketSummaryFragment)
                .show(target)
                .commit();
    }

    private void init() {
        manager = getSupportFragmentManager();
        homeFragment          = (HomeFragment)          manager.findFragmentById(R.id.home_frag);
        seatSelectionFragment = (SeatSelectionFragment) manager.findFragmentById(R.id.seat_select_frag);
        snacksFragment        = (SnacksFragment)        manager.findFragmentById(R.id.snacks_frag);
        ticketSummaryFragment = (TicketSummaryFragment) manager.findFragmentById(R.id.ticket_summary_frag);
        showOnly(homeFragment);
        selectedMovie = null;
        selectedSeats = null;
        totalSeatPrice = 0;
        selectedSnacks = null;
        currentScreen = Screen.HOME;
    }
}