package com.example.cinefast;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    private List<BookingModel> bookingList;
    public List<BookingModel> bookingListFull;
    private static final Map<String, Integer> posterMap = new HashMap<>();

    static {
        posterMap.put("The Dark Knight", R.drawable.thedarkknight);
        posterMap.put("Inception", R.drawable.inception);
        posterMap.put("Interstellar", R.drawable.interstellar);
        posterMap.put("The Shawshank Redemption", R.drawable.shawshank);

        posterMap.put("Barbie 2", R.drawable.barbie);
        posterMap.put("Minecraft Again", R.drawable.minecraft);
        posterMap.put("Ice Age 999", R.drawable.iceage);
        posterMap.put("Bombenheimer", R.drawable.bombenheimer);
    }

    public interface OnCancelClickListener {
        void onCancelClick(BookingModel booking);
    }
    private OnCancelClickListener cancelListener;
    public void setOnCancelClickListener(OnCancelClickListener listener) {
        this.cancelListener = listener;
    }

    public BookingAdapter(List<BookingModel> bookingList) {
        this.bookingList = bookingList;
        this.bookingListFull = new ArrayList<>(bookingList);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMovie, tvSeats, tvDate, btnDelete;
        ShapeableImageView imgPoster;


        public ViewHolder(View itemView) {
            super(itemView);
            tvMovie = itemView.findViewById(R.id.tvMoviex);
            tvSeats = itemView.findViewById(R.id.tvSeatsx);
            tvDate  = itemView.findViewById(R.id.tvDatex);
            imgPoster  = itemView.findViewById(R.id.imgPosterx);
            btnDelete = itemView.findViewById(R.id.btnDeletex);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        BookingModel booking = bookingList.get(position);

        holder.tvMovie.setText(booking.movieName);
        holder.tvDate.setText(booking.dateTime);
        if (booking.seats != null && !booking.seats.isEmpty()) {
            holder.tvSeats.setText(String.valueOf(booking.seats.size()) + " tickets");
        }

        Integer resId = posterMap.get(booking.movieName);
        holder.imgPoster.setImageResource(resId);
        holder.btnDelete.setOnClickListener(v -> {
            if (cancelListener != null) {
                cancelListener.onCancelClick(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public void filter(String query) {

        bookingList.clear();

        if (query.isEmpty()) {
            bookingList.addAll(bookingListFull);
        } else {
            query = query.toLowerCase();

            for (BookingModel booking : bookingListFull) {
                if (booking.movieName.toLowerCase().contains(query)
                        || booking.dateTime.toLowerCase().contains(query)) {
                    bookingList.add(booking);
                }
            }
        }

        notifyDataSetChanged();
    }
}
