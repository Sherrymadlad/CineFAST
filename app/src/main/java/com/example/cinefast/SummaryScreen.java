package com.example.cinefast;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

public class SummaryScreen extends AppCompatActivity {

    TextView tvMovieName, tvTotalPrice;
    ImageView ivMoviePic;
    ImageButton btnBack2;
    LinearLayout layoutSeatsContainer, layoutSnacksContainer;
    MaterialButton btnSendTicket;
    ScrollView svTicket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_summary_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            return insets;
        });
        init();
        Intent intent = getIntent();
        String movieName = intent.getStringExtra("movie_name");
        ArrayList<Integer> selectedSeats = intent.getIntegerArrayListExtra("selected_seats");
        int item1 = intent.getIntExtra("item_1", 0);
        int item2 = intent.getIntExtra("item_2", 0);
        int item3 = intent.getIntExtra("item_3", 0);
        int item4 = intent.getIntExtra("item_4", 0);
        tvMovieName.setText(movieName);
        int totalPrice = (intent.getIntExtra("total_price", 0)) + (item1 * 750) + (item2 * 1200) + (item3 * 300) + (item4 * 1500);
        String temp = totalPrice + " pkr";
        tvTotalPrice.setText(temp);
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
        setSeatInfo(selectedSeats);
        setSnackInfo(item1, item2, item3, item4);
        btnBack2.setOnClickListener(v->{
            getOnBackPressedDispatcher().onBackPressed();
        });
        btnSendTicket.setOnClickListener(v -> {

            StringBuilder ticket = new StringBuilder();

            ticket.append("Movie Ticket\n\n");

            ticket.append("Movie: ").append(tvMovieName.getText().toString()).append("\n\n");

            if (selectedSeats != null && !selectedSeats.isEmpty()) {
                Collections.sort(selectedSeats);
                ticket.append("Seats:\n");

                for (int seatNumber : selectedSeats) {
                    String row = "";
                    int seatInRow = 0;

                    if (seatNumber >= 1 && seatNumber <= 6) {
                        row = "A";
                        seatInRow = seatNumber;
                    } else if (seatNumber >= 7 && seatNumber <= 56) {
                        int adjusted = seatNumber - 7;
                        int rowIndex = adjusted / 8;
                        seatInRow = (adjusted % 8) + 1;
                        row = String.valueOf((char) ('B' + rowIndex));
                    } else if (seatNumber >= 55 && seatNumber <= 60) {
                        row = "H";
                        seatInRow = seatNumber - 56;
                    }

                    ticket.append("  Row ").append(row)
                            .append(", Seat ").append(seatInRow)
                            .append(" - 1000 PKR\n");
                }
                ticket.append("\n");
            }

            boolean hasSnacks = false;
            if (item1 > 0) {
                ticket.append("x").append(item1).append(" Popcorn - ").append(item1 * 750).append(" PKR\n");
                hasSnacks = true;
            }
            if (item2 > 0) {
                ticket.append("x").append(item2).append(" Nachos - ").append(item2 * 1200).append(" PKR\n");
                hasSnacks = true;
            }
            if (item3 > 0) {
                ticket.append("x").append(item3).append(" Soft Drink - ").append(item3 * 300).append(" PKR\n");
                hasSnacks = true;
            }
            if (item4 > 0) {
                ticket.append("x").append(item4).append(" CandyMix - ").append(item4 * 1500).append(" PKR\n");
                hasSnacks = true;
            }

            if (!hasSnacks) {
                ticket.append("No snacks selected\n");
            }

            ticket.append("\n");

            ticket.append("Total Price: Rs").append(totalPrice).append("\n\n");

            ticket.append("🎟 Enjoy your movie!");

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, ticket.toString());

            startActivity(Intent.createChooser(shareIntent, "Share Ticket via"));
        });

        int maxHeightInDp = 360;
        float scale = getResources().getDisplayMetrics().density;
        int maxHeightInPx = (int) (maxHeightInDp * scale + 0.5f);

        svTicket.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                // Check if the current height exceeds our limit
                if (svTicket.getHeight() > maxHeightInPx) {
                    android.view.ViewGroup.LayoutParams params = svTicket.getLayoutParams();
                    params.height = maxHeightInPx;
                    svTicket.setLayoutParams(params);

                    // Remove the listener to prevent infinite loops when updating layout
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
                row = "A";
                seatInRow = seatNumber;
            }

            else if (seatNumber >= 7 && seatNumber <= 56) {

                int adjusted = seatNumber - 7;
                int rowIndex = adjusted / 8;
                seatInRow = (adjusted % 8) + 1;

                row = String.valueOf((char) ('B' + rowIndex));
            }

            else if (seatNumber >= 55 && seatNumber <= 60) {
                row = "H";
                seatInRow = seatNumber - 56;
            }

            LinearLayout rowLayout = new LinearLayout(this);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            rowParams.topMargin = (int) (4 * getResources().getDisplayMetrics().density);
            rowLayout.setLayoutParams(rowParams);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);

            TextView seatText = new TextView(this);
            seatText.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
            ));
            String temp = "Row " + row + ", Seat " + seatInRow;
            seatText.setText(temp);
            seatText.setTextColor(getResources().getColor(R.color.textgray));
            seatText.setTextSize(13);
            seatText.setTypeface(
                    ResourcesCompat.getFont(this, R.font.poppins)
            );

            TextView priceText = new TextView(this);
            priceText.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            priceText.setText(R.string._1000_pkr);
            priceText.setTextColor(getResources().getColor(R.color.white));
            priceText.setTextSize(13);
            priceText.setTypeface(
                    ResourcesCompat.getFont(this, R.font.poppins),
                    Typeface.BOLD
            );

            rowLayout.addView(seatText);
            rowLayout.addView(priceText);

            layoutSeatsContainer.addView(rowLayout);
        }
    }

    private void setSnackInfo(int item1, int item2, int item3, int item4) {

        boolean hasSnacks = false;

        if (item1 > 0) {
            addSnackRow("Popcorn", 750, item1);
            hasSnacks = true;
        }

        if (item2 > 0) {
            addSnackRow("Nachos", 1200, item2);
            hasSnacks = true;
        }

        if (item3 > 0) {
            addSnackRow("Soft Drink", 300, item3);
            hasSnacks = true;
        }

        if (item4 > 0) {
            addSnackRow("CandyMix", 1500, item4);
            hasSnacks = true;
        }

        if (!hasSnacks) {
            addNoSnacksRow();
        }
    }

    private void addSnackRow(String name, int pricePerItem, int quantity) {

        if (quantity <= 0) return;

        int totalPrice = quantity * pricePerItem;

        LinearLayout rowLayout = new LinearLayout(this);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.topMargin = (int) (4 * getResources().getDisplayMetrics().density);
        rowLayout.setLayoutParams(rowParams);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView nameText = new TextView(this);
        nameText.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        ));

        String temp = "x" + quantity + " " + name;
        nameText.setText(temp);
        nameText.setTextColor(getResources().getColor(R.color.textgray));
        nameText.setTextSize(13);
        nameText.setTypeface(
                ResourcesCompat.getFont(this, R.font.poppins)
        );

        TextView priceText = new TextView(this);
        priceText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        temp = totalPrice + " PKR";
        priceText.setText(temp);
        priceText.setTextColor(getResources().getColor(R.color.white));
        priceText.setTextSize(13);
        priceText.setTypeface(
                ResourcesCompat.getFont(this, R.font.poppins),
                Typeface.BOLD
        );

        rowLayout.addView(nameText);
        rowLayout.addView(priceText);

        layoutSnacksContainer.addView(rowLayout);
    }

    private void addNoSnacksRow() {

        LinearLayout rowLayout = new LinearLayout(this);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.topMargin = (int) (4 * getResources().getDisplayMetrics().density);
        rowLayout.setLayoutParams(rowParams);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);

        TextView noSnackText = new TextView(this);
        noSnackText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        noSnackText.setText(R.string.no_snacks_selected);
        noSnackText.setTextColor(getResources().getColor(R.color.textgray));
        noSnackText.setTextSize(13);
        noSnackText.setTypeface(
                ResourcesCompat.getFont(this, R.font.poppins)
        );

        rowLayout.addView(noSnackText);

        layoutSnacksContainer.addView(rowLayout);
    }
    private void init(){
        tvMovieName = findViewById(R.id.tvMovieName);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        ivMoviePic = findViewById(R.id.ivMoviePic);
        btnBack2 = findViewById(R.id.btnBack2);
        layoutSeatsContainer = findViewById(R.id.layoutSeatsContainer);
        layoutSnacksContainer = findViewById(R.id.layoutSnacksContainer);
        btnSendTicket = findViewById(R.id.btnSendTicket);
        svTicket = findViewById(R.id.svTicket);
    }
}