package com.example.cinematicketbooking.activity;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.model.Booking;
import com.example.cinematicketbooking.util.QRUtils;

import java.util.Locale;

public class BookingDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_detail);

        Booking booking = (Booking) getIntent().getSerializableExtra("booking");
        if (booking == null) {
            finish();
            return;
        }

        ImageView ivQR = findViewById(R.id.ivQRCode);
        TextView tvMovie = findViewById(R.id.tvDetailMovie);
        TextView tvTime = findViewById(R.id.tvDetailTime);
        TextView tvSeats = findViewById(R.id.tvDetailSeats);
        TextView tvDate = findViewById(R.id.tvDetailBookingDate);
        TextView tvTotal = findViewById(R.id.tvDetailTotal);

        tvMovie.setText(booking.getMovieTitle());
        tvTime.setText(booking.getShowTime());
        tvSeats.setText("Ghế: " + booking.getSeats());
        tvDate.setText("Ngày đặt: " + booking.getBookingDate());
        tvTotal.setText(String.format(Locale.getDefault(), "Tổng tiền: %,dđ", booking.getTotalPrice()));

        // Generate QR content: Booking ID + Movie + Seats
        String qrContent = "BookingID: " + booking.getId() + "\nMovie: " + booking.getMovieTitle() + "\nSeats: " + booking.getSeats();
        Bitmap qrBitmap = QRUtils.generateQRCode(qrContent, 500);
        if (qrBitmap != null) {
            ivQR.setImageBitmap(qrBitmap);
        }
    }
}
