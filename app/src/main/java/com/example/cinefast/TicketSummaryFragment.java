package com.example.cinefast;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class TicketSummaryFragment extends Fragment {

    TextView tvMovieName, tvTotalPrice;
    ImageView ivMoviePic;
    ImageButton btnBack2;
    LinearLayout layoutSeatsContainer, layoutSnacksContainer;
    MaterialButton btnSendTicket;
    ScrollView svTicket;

    private String movieName;
    private int totalPrice;
    private ArrayList<Integer> selectedSeats;
    ArrayList<Snack> snacks;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    public TicketSummaryFragment() {}

    public void loadData(String movieName, int totalSeatPrice,
                         ArrayList<Integer> selectedSeats, ArrayList<Snack> snacks) {
        this.movieName = movieName;
        this.selectedSeats = selectedSeats;
        this.totalPrice = totalSeatPrice;

        for (Snack snack : snacks) {
            this.totalPrice += snack.getPrice() * snack.getQuantity();
        }

        this.snacks = snacks;
        if (tvMovieName != null) populateData();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ticket_summary, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init(view);

        if (movieName != null) populateData();

        btnBack2.setOnClickListener(v ->
                ((MainActivity) requireActivity()).getOnBackPressedDispatcher().onBackPressed()
        );
    }

    private void populateData() {
        tvMovieName.setText(movieName);

        String temp = totalPrice + " pkr";
        tvTotalPrice.setText(temp);

        String userId = mAuth.getCurrentUser().getUid();
        String bookingId = mDatabase.child("bookings").child(userId).push().getKey();

        long now = System.currentTimeMillis();
        long pastLimit = now - (2L * 24 * 60 * 60 * 1000);
        long futureLimit = now + (4L * 24 * 60 * 60 * 1000);
        long randomTime = pastLimit + (long) (new Random().nextDouble() * (futureLimit - pastLimit));
        String dateTime = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm",
                Locale.getDefault()
        ).format(new Date(randomTime));

        BookingModel booking = new BookingModel(
                movieName,
                selectedSeats,
                totalPrice,
                dateTime,
                bookingId
        );

        if (bookingId != null) {
            mDatabase.child("bookings")
                    .child(userId)
                    .child(bookingId)
                    .setValue(booking);
        }

        switch (Objects.requireNonNull(movieName)) {
            case "The Dark Knight":
                ivMoviePic.setImageResource(R.drawable.thedarkknight);
                break;
            case "Inception":
                ivMoviePic.setImageResource(R.drawable.inception);
                break;
            case "Interstellar":
                ivMoviePic.setImageResource(R.drawable.interstellar);
                break;
            default:
                ivMoviePic.setImageResource(R.drawable.shawshank);
                break;
        }

        layoutSeatsContainer.removeAllViews();
        layoutSnacksContainer.removeAllViews();

        setSeatInfo(selectedSeats);
        setSnackInfo();

        btnSendTicket.setOnClickListener(v -> {
            StringBuilder ticket = new StringBuilder();
            ticket.append("Movie Ticket\n\n");
            ticket.append("Movie: ").append(movieName).append("\n\n");

            if (selectedSeats != null && !selectedSeats.isEmpty()) {
                Collections.sort(selectedSeats);
                ticket.append("Seats:\n");
                for (int seatNumber : selectedSeats) {
                    String row = "";
                    int seatInRow = 0;
                    if (seatNumber >= 1 && seatNumber <= 6) {
                        row = "A"; seatInRow = seatNumber;
                    } else if (seatNumber >= 7 && seatNumber <= 56) {
                        int adjusted = seatNumber - 7;
                        int rowIndex = adjusted / 8;
                        seatInRow = (adjusted % 8) + 1;
                        row = String.valueOf((char) ('B' + rowIndex));
                    } else if (seatNumber >= 55 && seatNumber <= 60) {
                        row = "H"; seatInRow = seatNumber - 56;
                    }
                    ticket.append("  Row ").append(row)
                            .append(", Seat ").append(seatInRow)
                            .append(" - 1000 PKR\n");
                }
                ticket.append("\n");
            }

            boolean hasSnacks = false;
            for (Snack snack : snacks) {
                if (snack.getQuantity() > 0) {
                    ticket.append("x").append(snack.getQuantity())
                            .append(" ").append(snack.getName())
                            .append(" - ").append(snack.getPrice() * snack.getQuantity())
                            .append(" PKR\n");
                    hasSnacks = true;
                }
            }
            if (!hasSnacks) ticket.append("No snacks selected\n");

            ticket.append("\nTotal Price: Rs").append(totalPrice).append("\n\n");
            ticket.append("🎟 Enjoy your movie!");

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, ticket.toString());
            startActivity(Intent.createChooser(shareIntent, "Share Ticket via"));
        });

        int maxHeightInPx = (int) (360 * requireContext().getResources().getDisplayMetrics().density + 0.5f);
        svTicket.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (svTicket.getHeight() > maxHeightInPx) {
                    ViewGroup.LayoutParams params = svTicket.getLayoutParams();
                    params.height = maxHeightInPx;
                    svTicket.setLayoutParams(params);
                    svTicket.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
            }
        });
    }

    private void setSeatInfo(ArrayList<Integer> selectedSeats) {
        if (selectedSeats == null || selectedSeats.isEmpty()) return;
        Collections.sort(selectedSeats);

        for (int seatNumber : selectedSeats) {
            String row = "";
            int seatInRow = 0;

            if (seatNumber >= 1 && seatNumber <= 6) {
                row = "A"; seatInRow = seatNumber;
            } else if (seatNumber >= 7 && seatNumber <= 56) {
                int adjusted = seatNumber - 7;
                int rowIndex = adjusted / 8;
                seatInRow = (adjusted % 8) + 1;
                row = String.valueOf((char) ('B' + rowIndex));
            } else if (seatNumber >= 55 && seatNumber <= 60) {
                row = "H"; seatInRow = seatNumber - 56;
            }

            LinearLayout rowLayout = new LinearLayout(requireContext());
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = (int) (4 * requireContext().getResources().getDisplayMetrics().density);
            rowLayout.setLayoutParams(rowParams);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);

            TextView seatText = new TextView(requireContext());
            seatText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            seatText.setText("Row " + row + ", Seat " + seatInRow);
            seatText.setTextColor(requireContext().getResources().getColor(R.color.textgray, null));
            seatText.setTextSize(13);
            seatText.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins));

            TextView priceText = new TextView(requireContext());
            priceText.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            priceText.setText(R.string._1000_pkr);
            priceText.setTextColor(requireContext().getResources().getColor(R.color.white, null));
            priceText.setTextSize(13);
            priceText.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins), Typeface.BOLD);

            rowLayout.addView(seatText);
            rowLayout.addView(priceText);
            layoutSeatsContainer.addView(rowLayout);
        }
    }

    private void setSnackInfo() {
        boolean hasSnacks = false;
        for (Snack snack : snacks) {
            if (snack.getQuantity() > 0) {
                addSnackRow(snack.getName(), snack.getPrice(), snack.getQuantity());
                hasSnacks = true;
            }
        }
        if (!hasSnacks) addNoSnacksRow();
    }

    private void addSnackRow(String name, int pricePerItem, int quantity) {
        LinearLayout rowLayout = new LinearLayout(requireContext());
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = (int) (4 * requireContext().getResources().getDisplayMetrics().density);
        rowLayout.setLayoutParams(rowParams);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView nameText = new TextView(requireContext());
        nameText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        nameText.setText("x" + quantity + " " + name);
        nameText.setTextColor(requireContext().getResources().getColor(R.color.textgray, null));
        nameText.setTextSize(13);
        nameText.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins));

        TextView priceText = new TextView(requireContext());
        priceText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        priceText.setText((quantity * pricePerItem) + " PKR");
        priceText.setTextColor(requireContext().getResources().getColor(R.color.white, null));
        priceText.setTextSize(13);
        priceText.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins), Typeface.BOLD);

        rowLayout.addView(nameText);
        rowLayout.addView(priceText);
        layoutSnacksContainer.addView(rowLayout);
    }

    private void addNoSnacksRow() {
        LinearLayout rowLayout = new LinearLayout(requireContext());
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = (int) (4 * requireContext().getResources().getDisplayMetrics().density);
        rowLayout.setLayoutParams(rowParams);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView noSnackText = new TextView(requireContext());
        noSnackText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        noSnackText.setText(R.string.no_snacks_selected);
        noSnackText.setTextColor(requireContext().getResources().getColor(R.color.textgray, null));
        noSnackText.setTextSize(13);
        noSnackText.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.poppins));

        rowLayout.addView(noSnackText);
        layoutSnacksContainer.addView(rowLayout);
    }

    private void init(View view) {
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        tvMovieName           = view.findViewById(R.id.tvMovieName);
        tvTotalPrice          = view.findViewById(R.id.tvTotalPrice);
        ivMoviePic            = view.findViewById(R.id.ivMoviePic);
        btnBack2              = view.findViewById(R.id.btnBack2);
        layoutSeatsContainer  = view.findViewById(R.id.layoutSeatsContainer);
        layoutSnacksContainer = view.findViewById(R.id.layoutSnacksContainer);
        btnSendTicket         = view.findViewById(R.id.btnSendTicket);
        svTicket              = view.findViewById(R.id.svTicket);
    }
}