package com.example.cinefast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MoviePagerAdapter extends FragmentStateAdapter {

    public MoviePagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new NowShowingFragment();
            case 1: return new ComingSoonFragment();
            default: return new NowShowingFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}