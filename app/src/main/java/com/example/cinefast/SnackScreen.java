package com.example.cinefast;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class SnackScreen extends AppCompatActivity {

    MaterialButton btnDecrease1, btnDecrease2, btnDecrease3, btnDecrease4, btnIncrease1, btnIncrease2, btnIncrease3, btnIncrease4, btnConfirm;
    TextView quantity1, quantity2, quantity3, quantity4;
    private int count1 = 0, count2 = 0, count3 = 0, count4 = 0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_snack_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int left = v.getPaddingLeft();
            int right = v.getPaddingRight();

            v.setPadding(
                    left + systemBars.left,
                    systemBars.top,
                    right + systemBars.right,
                    0
            );
            return insets;
        });
        init();
        Intent i = getIntent();
        String name = i.getStringExtra("movie_name");
        int price = i.getIntExtra("total_price",0);
        ArrayList<Integer> selectedSeats = i.getIntegerArrayListExtra("selected_seats");

        btnConfirm.setOnClickListener(v->{
            Intent intent = new Intent(this, SummaryScreen.class);
            intent.putExtra("movie_name",name);
            intent.putExtra("total_price",price);
            intent.putExtra("selected_seats",selectedSeats);
            intent.putExtra("item_1",count1);
            intent.putExtra("item_2",count2);
            intent.putExtra("item_3",count3);
            intent.putExtra("item_4",count4);
            startActivity(intent);
        });

        updateQuantity(quantity1, count1);
        updateQuantity(quantity2, count2);
        updateQuantity(quantity3, count3);
        updateQuantity(quantity4, count4);

        btnIncrease1.setOnClickListener(v -> {
            if (count1 < 99) {
                count1++;
                updateQuantity(quantity1, count1);
            }
        });

        btnDecrease1.setOnClickListener(v -> {
            if (count1 > 0) {
                count1--;
                updateQuantity(quantity1, count1);
            }
        });

        btnIncrease2.setOnClickListener(v -> {
            if (count2 < 99) {
                count2++;
                updateQuantity(quantity2, count2);
            }
        });

        btnDecrease2.setOnClickListener(v -> {
            if (count2 > 0) {
                count2--;
                updateQuantity(quantity2, count2);
            }
        });

        btnIncrease3.setOnClickListener(v -> {
            if (count3 < 99) {
                count3++;
                updateQuantity(quantity3, count3);
            }
        });

        btnDecrease3.setOnClickListener(v -> {
            if (count3 > 0) {
                count3--;
                updateQuantity(quantity3, count3);
            }
        });

        btnIncrease4.setOnClickListener(v -> {
            if (count4 < 99) {
                count4++;
                updateQuantity(quantity4, count4);
            }
        });

        btnDecrease4.setOnClickListener(v -> {
            if (count4 > 0) {
                count4--;
                updateQuantity(quantity4, count4);
            }
        });
    }

    private void init(){

        btnDecrease1 = findViewById(R.id.btnDecrease1);
        btnIncrease1 = findViewById(R.id.btnIncrease1);
        quantity1 = findViewById(R.id.quantity1);

        btnDecrease2 = findViewById(R.id.btnDecrease2);
        btnIncrease2 = findViewById(R.id.btnIncrease2);
        quantity2 = findViewById(R.id.quantity2);

        btnDecrease3 = findViewById(R.id.btnDecrease3);
        btnIncrease3 = findViewById(R.id.btnIncrease3);
        quantity3 = findViewById(R.id.quantity3);

        btnDecrease4 = findViewById(R.id.btnDecrease4);
        btnIncrease4 = findViewById(R.id.btnIncrease4);
        quantity4 = findViewById(R.id.quantity4);

        btnConfirm = findViewById(R.id.btnConfirm);
    }

    private void updateQuantity(TextView textView, int value){
        textView.setText(String.valueOf(value));
    }
}