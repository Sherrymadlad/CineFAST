package com.example.cinefast;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyBookingsFragment extends Fragment {

    RecyclerView rvBookings;
    BookingAdapter adapter;
    List<BookingModel> bookingList;

    FirebaseAuth mAuth;
    DatabaseReference mDatabase;
    ProgressBar progressBar;
    ValueEventListener bookingListener;

    public MyBookingsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_bookings, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton btnBack3 = view.findViewById(R.id.btnBack3);
        btnBack3.setOnClickListener(v->{

        });
        progressBar = view.findViewById(R.id.progressBar2);

        rvBookings = view.findViewById(R.id.rvBookings);
        rvBookings.setHasFixedSize(true);
        rvBookings.setLayoutManager(new LinearLayoutManager(getContext()));

        bookingList = new ArrayList<>();
        adapter = new BookingAdapter(bookingList);
        adapter.setOnCancelClickListener(booking -> {

            if (!canCancelBooking(booking.dateTime)) {
                Toast.makeText(getContext(),
                        "Cannot cancel past bookings",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            new androidx.appcompat.app.AlertDialog.Builder(getContext())
                    .setTitle("Cancel Booking")
                    .setMessage("Are you sure you want to cancel this booking?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        cancelBookingFromFirebase(booking);

                    })
                    .setNegativeButton("No", null)
                    .show();
        });
        rvBookings.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        loadBookings();

        EditText etSearch = view.findViewById(R.id.searchBar);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBookings();
    }

    @Override
    public void onPause() {
        super.onPause();

        String userId = mAuth.getCurrentUser().getUid();

        if (bookingListener != null) {
            mDatabase.child("bookings")
                    .child(userId)
                    .removeEventListener(bookingListener);
        }
    }

    private void loadBookings() {

        String userId = mAuth.getCurrentUser().getUid();

        progressBar.setVisibility(View.VISIBLE);

        if (bookingListener != null) {
            mDatabase.child("bookings")
                    .child(userId)
                    .removeEventListener(bookingListener);
        }

        bookingListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                bookingList.clear();

                for (DataSnapshot bookingSnap : snapshot.getChildren()) {
                    BookingModel booking = bookingSnap.getValue(BookingModel.class);
                    if (booking != null) {
                        booking.bookingId = bookingSnap.getKey();
                        bookingList.add(booking);
                    }
                }

                adapter.bookingListFull = new ArrayList<>(bookingList);
                adapter.notifyDataSetChanged();

                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {

                progressBar.setVisibility(View.GONE);
            }
        };

        mDatabase.child("bookings")
                .child(userId)
                .addValueEventListener(bookingListener);
    }

    private boolean canCancelBooking(String dateTime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

            Date bookingDate = sdf.parse(dateTime);
            return bookingDate != null && bookingDate.after(new Date());

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void cancelBookingFromFirebase(BookingModel booking) {

        String userId = mAuth.getCurrentUser().getUid();

        mDatabase.child("bookings")
                .child(userId)
                .child(booking.bookingId)
                .removeValue()
                .addOnSuccessListener(aVoid -> {

                    Toast.makeText(getContext(),
                            "Booking Cancelled Successfully",
                            Toast.LENGTH_SHORT).show();

                    // refresh UI locally
                    bookingList.remove(booking);
                    adapter.bookingListFull.remove(booking);
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(),
                            "Failed to cancel booking",
                            Toast.LENGTH_SHORT).show();
                });
    }
}