package com.example.cinefast;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class SnackAdapter extends ArrayAdapter<Snack> {

    private final Context context;
    private final List<Snack> snackList;
    private OnQuantityChangedListener listener;

    public interface OnQuantityChangedListener {
        void onQuantityChanged();
    }

    public void setOnQuantityChangedListener(OnQuantityChangedListener listener) {
        this.listener = listener;
    }

    public SnackAdapter(Context context, List<Snack> snackList) {
        super(context, 0, snackList);
        this.context = context;
        this.snackList = snackList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_snack, parent, false);
        }

        Snack snack = snackList.get(position);

        ShapeableImageView imgSnack       = convertView.findViewById(R.id.imgSnack);
        TextView tvName                   = convertView.findViewById(R.id.tvSnackName);
        TextView tvDescription            = convertView.findViewById(R.id.tvSnackDescription);
        TextView tvPrice                  = convertView.findViewById(R.id.tvSnackPrice);
        TextView tvQuantity               = convertView.findViewById(R.id.tvQuantity);
        MaterialButton btnIncrease        = convertView.findViewById(R.id.btnIncrease);
        MaterialButton btnDecrease        = convertView.findViewById(R.id.btnDecrease);

        // Set data
        int resId = context.getResources().getIdentifier(
                snack.getPosterLink(), "drawable", context.getPackageName());
        imgSnack.setImageResource(resId);
        tvName.setText(snack.getName());
        tvDescription.setText(snack.getDescription());
        tvPrice.setText(snack.getPrice() + " PKR");
        tvQuantity.setText(String.valueOf(snack.getQuantity()));

        btnIncrease.setOnClickListener(v -> {
            if (snack.getQuantity() < 99) {
                snack.setQuantity(snack.getQuantity() + 1);
                tvQuantity.setText(String.valueOf(snack.getQuantity()));
                if (listener != null) listener.onQuantityChanged();
            }
        });

        btnDecrease.setOnClickListener(v -> {
            if (snack.getQuantity() > 0) {
                snack.setQuantity(snack.getQuantity() - 1);
                tvQuantity.setText(String.valueOf(snack.getQuantity()));
                if (listener != null) listener.onQuantityChanged();
            }
        });

        return convertView;
    }
}