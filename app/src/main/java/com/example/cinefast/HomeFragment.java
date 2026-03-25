package com.example.cinefast;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    MaterialRadioButton btnToday, btnTomorrow;
    MaterialButton btnTrailer1, btnTrailer2, btnTrailer3, btnTrailer4,
            btnBook1, btnBook2, btnBook3, btnBook4;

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

        // Radio buttons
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
    }

    private void init(View view) {
        btnToday    = view.findViewById(R.id.btnToday);
        btnTomorrow = view.findViewById(R.id.btnTomorrow);
        btnTrailer1 = view.findViewById(R.id.btnTrailer1);
        btnTrailer2 = view.findViewById(R.id.btnTrailer2);
        btnTrailer3 = view.findViewById(R.id.btnTrailer3);
        btnTrailer4 = view.findViewById(R.id.btnTrailer4);
        btnBook1    = view.findViewById(R.id.btnBook1);
        btnBook2    = view.findViewById(R.id.btnBook2);
        btnBook3    = view.findViewById(R.id.btnBook3);
        btnBook4    = view.findViewById(R.id.btnBook4);
    }
}