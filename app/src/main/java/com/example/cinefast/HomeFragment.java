package com.example.cinefast;

import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    MaterialRadioButton btnToday, btnTomorrow;
    private FirebaseAuth mAuth;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init(view);
    }

    private void showPopupMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenu().add(0, 0, 0, "View Last Booking");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 0) {
                showLastBookingDialog();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showLastBookingDialog() {
        SharedPreferences prefs = requireContext().getSharedPreferences("last_booking", Context.MODE_PRIVATE);
        String movieName = prefs.getString("movie_name", null);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Last Booking");

        if (movieName == null) {
            builder.setMessage("No previous booking found.");
        } else {
            int seatCount  = prefs.getInt("seat_count", 0);
            int totalPrice = prefs.getInt("total_price", 0);
            String message = "Movie: " + movieName + "\n" +
                    "Seats: " + seatCount  + "\n" +
                    "Total Price: " + totalPrice + " PKR";
            builder.setMessage(message);
        }

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    private void init(View view) {
        mAuth = FirebaseAuth.getInstance();
        btnToday    = view.findViewById(R.id.btnToday);
        btnTomorrow = view.findViewById(R.id.btnTomorrow);
        MaterialRadioButton btnToday    = view.findViewById(R.id.btnToday);
        MaterialRadioButton btnTomorrow = view.findViewById(R.id.btnTomorrow);

        btnToday.setOnClickListener(v -> {
            btnToday.setChecked(true);
            btnTomorrow.setChecked(false);
        });
        btnTomorrow.setOnClickListener(v -> {
            btnToday.setChecked(false);
            btnTomorrow.setChecked(true);
        });

        ViewPager2 viewPager = view.findViewById(R.id.viewPager);
        TabLayout tabLayout  = view.findViewById(R.id.tabLayout);

        viewPager.setAdapter(new MoviePagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("Now Showing"); break;
                case 1: tab.setText("Coming Soon"); break;
            }
        }).attach();

        ImageButton btnMenu = view.findViewById(R.id.btnMenu);
        btnMenu.setOnClickListener(v -> showPopupMenu(v));

        view.findViewById(R.id.ivClear).setOnClickListener(v->{
            SharedPreferences prefs = requireContext().getSharedPreferences("booked_seats", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();
            prefs = requireContext().getSharedPreferences("last_booking", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();

            ((MainActivity) requireContext()).resetBookedSeats();
            Toast.makeText(requireContext(), "All bookings cleared", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.ivLogout).setOnClickListener(v->{
            SharedPreferences prefs = requireContext().getSharedPreferences("cinefast_session_pref",Context.MODE_PRIVATE);
            prefs.edit().clear().apply();

            mAuth.signOut();

            Toast.makeText(requireContext(), "User logged out!", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });
    }
}