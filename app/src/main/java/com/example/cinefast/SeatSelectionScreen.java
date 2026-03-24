package com.example.cinefast;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class SeatSelectionScreen extends AppCompatActivity {

    TextView tvMovieName,tvSeatCount,tvPrice;
    ImageButton btnBack;
    MaterialButton btnBookSeats,btnProceedSnacks;
    private final Set<Integer> selectedSeats = new HashSet<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_seat_selection_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            return insets;
        });
        init();
        setupSeats();
        tvSeatCount.setText(R.string.seats_0);
        tvPrice.setText(R.string.price_0_pkr);
        Intent myintent = getIntent();
        tvMovieName.setText(myintent.getStringExtra("movie_name"));
        btnBack.setOnClickListener(v->{
            getOnBackPressedDispatcher().onBackPressed();
        });
        btnBookSeats.setOnClickListener(v->{
            Intent intent = new Intent(this, SummaryScreen.class);
            intent.putIntegerArrayListExtra(
                    "selected_seats",
                    new ArrayList<>(selectedSeats)
            );
            intent.putExtra("total_price",Integer.parseInt(tvPrice.getText().toString().replace("Price: ","")));
            intent.putExtra("movie_name",tvMovieName.getText().toString());
            startActivity(intent);
        });
        btnProceedSnacks.setOnClickListener(v->{
            Intent intent = new Intent(this, SnackScreen.class);
            intent.putIntegerArrayListExtra(
                    "selected_seats",
                    new ArrayList<>(selectedSeats)
            );
            intent.putExtra("total_price",Integer.parseInt(tvPrice.getText().toString().replace("Price: ","")));
            intent.putExtra("movie_name",tvMovieName.getText().toString());
            startActivity(intent);
        });
    }

    private void init(){
        tvMovieName = findViewById(R.id.tvMovieName);
        btnBack = findViewById(R.id.btnBack);
        btnBookSeats = findViewById(R.id.btnBookSeats);
        btnProceedSnacks = findViewById(R.id.btnProceedSnacks);
        tvSeatCount = findViewById(R.id.tvSeatCount);
        tvPrice = findViewById(R.id.tvPrice);
    }

    private void setupSeats() {
        for (int i = 1; i <= 60; i++) {
            int seatId = getResources().getIdentifier("seat_" + i, "id", getPackageName());
            MaterialButton seatButton = findViewById(seatId);
            if (seatButton == null) continue;

            int finalI = i;

            Object tag = seatButton.getTag();
            if (tag != null && tag.equals("booked")) {
                seatButton.setEnabled(false);
            }

            seatButton.setOnClickListener(v -> {
                if (selectedSeats.contains(finalI)) {
                    selectedSeats.remove(finalI);
                    seatButton.setBackgroundResource(R.drawable.seat_available);
                    int count = Integer.parseInt(tvSeatCount.getText().toString().replace("Seats: ", "").trim())-1;
                    String temp = "Seats: " + count;
                    tvSeatCount.setText(temp);
                    temp = "Price: " + (Integer.parseInt(tvPrice.getText().toString().replace("Price: ", "").replace("pkr", "").trim())-1000);
                    tvPrice.setText(temp);
                    if (count == 0) {
                        btnBookSeats.setEnabled(false);
                        btnProceedSnacks.setEnabled(false);
                    }
                } else {
                    selectedSeats.add(finalI);
                    seatButton.setBackgroundResource(R.drawable.seat_selected);
                    int count = Integer.parseInt(tvSeatCount.getText().toString().replace("Seats: ", "").trim())+1;
                    String temp = "Seats: " + count;
                    tvSeatCount.setText(temp);
                    temp = "Price: " + (Integer.parseInt(tvPrice.getText().toString().replace("Price: ", "").replace("pkr", "").trim())+1000);
                    tvPrice.setText(temp);
                    if (count == 1) {
                        btnBookSeats.setEnabled(true);
                        btnProceedSnacks.setEnabled(true);
                    }
                }
            });
        }
    }
}