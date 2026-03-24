package com.example.cinefast;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.radiobutton.MaterialRadioButton;

public class HomeScreen extends AppCompatActivity {
    MaterialRadioButton btnToday,btnTomorrow;
    MaterialButton btnTrailer1,btnTrailer2,btnTrailer3,btnTrailer4,btnBook1,btnBook2,btnBook3,btnBook4;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int left = v.getPaddingLeft();
            int right = v.getPaddingRight();

            v.setPadding(
                    left + systemBars.left,
                    systemBars.top,
                    right + systemBars.right,
                    systemBars.bottom
            );
            return insets;
        });
        init();
        btnToday.setOnClickListener(v->{
            btnToday.setChecked(true);
            btnTomorrow.setChecked(false);
        });
        btnTomorrow.setOnClickListener(v->{
            btnToday.setChecked(false);
            btnTomorrow.setChecked(true);
        });
        btnTrailer1.setOnClickListener(v->{
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://www.youtube.com/watch?v=EXeTwQWrcwY"));
            startActivity(intent);
        });
        btnTrailer2.setOnClickListener(v->{
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://www.youtube.com/watch?v=YoHD9XEInc0"));
            startActivity(intent);
        });
        btnTrailer3.setOnClickListener(v->{
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://www.youtube.com/watch?v=zSWdZVtXT7E"));
            startActivity(intent);
        });
        btnTrailer4.setOnClickListener(v->{
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://www.youtube.com/watch?v=PLl99DlL6b4"));
            startActivity(intent);
        });
        btnBook1.setOnClickListener(v->{
            Intent intent = new Intent(this, SeatSelectionScreen.class);
            intent.putExtra("movie_name","The Dark Knight");
            startActivity(intent);
        });
        btnBook2.setOnClickListener(v->{
            Intent intent = new Intent(this, SeatSelectionScreen.class);
            intent.putExtra("movie_name","Inception");
            startActivity(intent);
        });
        btnBook3.setOnClickListener(v->{
            Intent intent = new Intent(this, SeatSelectionScreen.class);
            intent.putExtra("movie_name","Interstellar");
            startActivity(intent);
        });
        btnBook4.setOnClickListener(v->{
            Intent intent = new Intent(this, SeatSelectionScreen.class);
            intent.putExtra("movie_name","The Shawshank Redemption");
            startActivity(intent);
        });
    }

    private void init(){
        btnToday = findViewById(R.id.btnToday);
        btnTomorrow = findViewById(R.id.btnTomorrow);
        btnTrailer1 = findViewById(R.id.btnTrailer1);
        btnTrailer2 = findViewById(R.id.btnTrailer2);
        btnTrailer3 = findViewById(R.id.btnTrailer3);
        btnTrailer4 = findViewById(R.id.btnTrailer4);
        btnBook1 = findViewById(R.id.btnBook1);
        btnBook2 = findViewById(R.id.btnBook2);
        btnBook3 = findViewById(R.id.btnBook3);
        btnBook4 = findViewById(R.id.btnBook4);
    }
}