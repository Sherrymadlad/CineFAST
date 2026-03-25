package com.example.cinefast;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SnacksFragment extends Fragment {

    MaterialButton btnConfirm;
    ListView snacksListView;
    List<Snack> snackList;
    SnackAdapter snackAdapter;

    private String movieName;
    private int totalPrice;
    private ArrayList<Integer> selectedSeats;

    public SnacksFragment() {}

    public void loadData(String movieName) {
        this.movieName = movieName;
        if (snackList != null) {
            for (Snack snack : snackList) snack.setQuantity(0);
            snackAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_snacks, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnConfirm    = view.findViewById(R.id.btnConfirm);
        snacksListView = view.findViewById(R.id.snacksListView);

        snackList = new ArrayList<>();
        snackList.add(new Snack("popcorn",  "Popcorn",    "Large Buttered",  750,  0));
        snackList.add(new Snack("nachos",   "Nachos",     "With Cheese Dip", 1200, 0));
        snackList.add(new Snack("softdrink","Soft Drink", "Large Any Flavor", 300, 0));
        snackList.add(new Snack("candymix", "Candy Mix",  "Assorted Candies", 1500, 0));

        snackAdapter = new SnackAdapter(requireContext(), snackList);
        snacksListView.setAdapter(snackAdapter);

        btnConfirm.setOnClickListener(v -> {
            ((MainActivity) requireActivity()).showTicketSummary(
                    new ArrayList<>(snackList)
            );
        });
    }
}