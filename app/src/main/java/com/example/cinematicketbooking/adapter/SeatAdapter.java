package com.example.cinematicketbooking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.model.Seat;

import java.util.List;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private final List<Seat> seatList;
    private final OnSelectionChangedListener listener;

    // Interface để thông báo lên Activity khi ghế được chọn/bỏ chọn
    public interface OnSelectionChangedListener {
        void onSelectionChanged();
    }

    public SeatAdapter(List<Seat> seatList, OnSelectionChangedListener listener) {
        this.seatList = seatList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        Seat seat = seatList.get(position);
        holder.tvSeatLabel.setText(seat.getLabel());

        // Cập nhật màu sắc dựa vào trạng thái ghế
        updateSeatAppearance(holder, seat);

        holder.itemView.setOnClickListener(v -> {
            // Không cho chọn ghế đã đặt
            if (seat.isReserved()) return;

            // Toggle chọn/bỏ chọn
            seat.setSelected(!seat.isSelected());
            notifyItemChanged(position);

            // Thông báo lên Activity để tính lại giá
            if (listener != null) listener.onSelectionChanged();
        });
    }

    private void updateSeatAppearance(SeatViewHolder holder, Seat seat) {
        if (seat.isReserved()) {
            // Ghế đã đặt - màu xám, không click được
            holder.viewSeat.setBackgroundResource(R.drawable.seat_reserved);
            holder.tvSeatLabel.setAlpha(0.4f);
            holder.itemView.setClickable(false);
        } else if (seat.isSelected()) {
            // Ghế đang chọn - màu vàng gold
            holder.viewSeat.setBackgroundResource(R.drawable.seat_selected);
            holder.tvSeatLabel.setAlpha(1f);
            holder.itemView.setClickable(true);
        } else if (seat.isVip()) {
            // Ghế VIP trống - màu tím
            holder.viewSeat.setBackgroundResource(R.drawable.seat_vip);
            holder.tvSeatLabel.setAlpha(1f);
            holder.itemView.setClickable(true);
        } else {
            // Ghế thường trống - màu xanh đậm
            holder.viewSeat.setBackgroundResource(R.drawable.seat_available);
            holder.tvSeatLabel.setAlpha(1f);
            holder.itemView.setClickable(true);
        }
    }

    @Override
    public int getItemCount() {
        return seatList.size();
    }

    public static class SeatViewHolder extends RecyclerView.ViewHolder {
        View viewSeat;
        TextView tvSeatLabel;

        public SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            viewSeat = itemView.findViewById(R.id.viewSeat);
            tvSeatLabel = itemView.findViewById(R.id.tvSeatLabel);
        }
    }
}