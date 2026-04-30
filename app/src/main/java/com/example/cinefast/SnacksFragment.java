package com.example.cinefast;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SnacksFragment extends Fragment {

    MaterialButton btnConfirm;
    ListView snacksListView;

    List<Snack> snackList;
    SnackAdapter snackAdapter;

    SnackDatabaseHelper dbHelper;

    public SnacksFragment() {}

    public void loadData() {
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

        btnConfirm = view.findViewById(R.id.btnConfirm);
        snacksListView = view.findViewById(R.id.snacksListView);

        dbHelper = new SnackDatabaseHelper(requireContext());

        snackList = dbHelper.getAllSnacks();

        snackAdapter = new SnackAdapter(requireContext(), snackList);
        snacksListView.setAdapter(snackAdapter);

        btnConfirm.setOnClickListener(v -> {
            ((MainActivity) requireActivity()).showTicketSummary(
                    new ArrayList<>(snackList)
            );
        });
    }
}