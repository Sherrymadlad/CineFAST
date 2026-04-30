package com.example.cinefast;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "CineFAST";
    private static final String PREF_NAME = "cinefast_session_pref_v3";

    // Drawer components
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    // Firebase
    private FirebaseAuth mAuth;
    private SharedPreferences sharedPreferences;

    // Existing fragments
    FragmentManager manager;
    HomeFragment homeFragment;
    SeatSelectionFragment seatSelectionFragment;
    SnacksFragment snacksFragment;
    TicketSummaryFragment ticketSummaryFragment;
    MyBookingsFragment myBookingsFragment;

    Movie selectedMovie;
    ArrayList<Integer> selectedSeats;
    int totalSeatPrice;
    ArrayList<Snack> selectedSnacks;

    enum Screen { HOME, SEAT_SELECTION, SNACKS, SUMMARY, MY_BOOKINGS }
    Screen currentScreen = Screen.HOME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Show toast with tag "CineFAST" when app launches
        Toast.makeText(this, "Welcome to CineFAST", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "MainActivity launched");

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        init();
        setupDrawer();
        setupUserEmail();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                    return;
                }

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

                    case MY_BOOKINGS:
                        currentScreen = Screen.HOME;
                        showOnly(homeFragment);
                        navigationView.setCheckedItem(R.id.nav_home);
                        break;

                    case HOME:
                    default:
                        finish();
                        break;
                }
            }
        });
    }

    private void init() {
        // Initialize drawer components
        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        setSupportActionBar(toolbar);

        // Initialize fragments
        manager = getSupportFragmentManager();
        homeFragment = (HomeFragment) manager.findFragmentById(R.id.home_frag);
        seatSelectionFragment = (SeatSelectionFragment) manager.findFragmentById(R.id.seat_select_frag);
        snacksFragment = (SnacksFragment) manager.findFragmentById(R.id.snacks_frag);
        ticketSummaryFragment = (TicketSummaryFragment) manager.findFragmentById(R.id.ticket_summary_frag);
        myBookingsFragment = (MyBookingsFragment) manager.findFragmentById(R.id.my_bookings_frag);

        showOnly(homeFragment);

        selectedMovie = null;
        selectedSeats = null;
        totalSeatPrice = 0;
        selectedSnacks = null;
        currentScreen = Screen.HOME;
    }

    private void setupDrawer() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.nav_home);
    }

    private void setupUserEmail() {
        // Set user email in navigation header
        TextView tvUserEmail = navigationView.getHeaderView(0).findViewById(R.id.tv_user_email);
        String userEmail = sharedPreferences.getString("user_email", "user@email.com");
        if (mAuth.getCurrentUser() != null) {
            userEmail = mAuth.getCurrentUser().getEmail();
        }
        tvUserEmail.setText(userEmail);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            currentScreen = Screen.HOME;
            showOnly(homeFragment);
            toolbar.setTitle("Dashboard");
        } else if (itemId == R.id.nav_my_bookings) {
            currentScreen = Screen.MY_BOOKINGS;
            showOnly(myBookingsFragment);
            toolbar.setTitle("My Bookings");
            if (myBookingsFragment != null) {
                //myBookingsFragment.loadBookings();
            }
        } else if (itemId == R.id.nav_logout) {
            performLogout();
            return true; // Don't close drawer yet
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void performLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Clear SharedPreferences session
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.clear();
                    editor.apply();

                    // Sign out from Firebase
                    mAuth.signOut();

                    // Show logout message
                    Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "User logged out");

                    // Navigate to LoginActivity
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", (dialog, which) -> {
                    dialog.dismiss();
                    drawerLayout.closeDrawer(GravityCompat.START);
                })
                .show();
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

        Set<String> existing = prefs.getStringSet(key, new HashSet<>());
        Set<String> merged = new HashSet<>(existing);
        for (int seat : selectedSeats) merged.add(String.valueOf(seat));

        prefs.edit().putStringSet(key, merged).apply();

        Toast.makeText(this, "Seats booked successfully", Toast.LENGTH_SHORT).show();
    }

    public void resetBookedSeats() {
        seatSelectionFragment.resetState();
    }

    public void getBookedSeatsForMovie(String movieName, SeatsCallback callback) {

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference();

        Set<Integer> result = new HashSet<>();

        ref.child("bookings")
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@androidx.annotation.NonNull com.google.firebase.database.DataSnapshot snapshot) {

                        for (com.google.firebase.database.DataSnapshot userSnap : snapshot.getChildren()) {
                            for (com.google.firebase.database.DataSnapshot bookingSnap : userSnap.getChildren()) {

                                String dbMovie = bookingSnap.child("movieName").getValue(String.class);

                                if (dbMovie != null && dbMovie.equals(movieName)) {

                                    com.google.firebase.database.DataSnapshot seatsSnap =
                                            bookingSnap.child("seats");

                                    for (com.google.firebase.database.DataSnapshot seat : seatsSnap.getChildren()) {
                                        Integer seatNo = seat.getValue(Integer.class);
                                        if (seatNo != null) {
                                            result.add(seatNo);
                                        }
                                    }
                                }
                            }
                        }

                        callback.onSeatsLoaded(result);
                    }

                    @Override
                    public void onCancelled(@androidx.annotation.NonNull com.google.firebase.database.DatabaseError error) {
                        callback.onSeatsLoaded(new HashSet<>());
                    }
                });
    }

    private void showOnly(androidx.fragment.app.Fragment target) {
        manager.beginTransaction()
                .hide(homeFragment)
                .hide(seatSelectionFragment)
                .hide(snacksFragment)
                .hide(ticketSummaryFragment)
                .hide(myBookingsFragment)
                .show(target)
                .commit();
    }

    public interface SeatsCallback {
        void onSeatsLoaded(Set<Integer> seats);
    }
}