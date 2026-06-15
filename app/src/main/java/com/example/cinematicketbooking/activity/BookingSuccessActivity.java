package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.util.QRUtils;

import java.util.Locale;

public class BookingSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_success);

        String movieTitle     = getIntent().getStringExtra("movie_title");
        String showTime       = getIntent().getStringExtra("show_time");
        String seats          = getIntent().getStringExtra("seats");
        int    total          = getIntent().getIntExtra("total", 0);
        String buyerName      = getIntent().getStringExtra("buyer_name");
        String paymentMethod  = getIntent().getStringExtra("payment_method");
        long   bookingId      = getIntent().getLongExtra("booking_id", -1);

        ((TextView) findViewById(R.id.tvSuccessMovie)).setText(movieTitle);
        ((TextView) findViewById(R.id.tvSuccessShowTime)).setText(showTime);
        ((TextView) findViewById(R.id.tvSuccessSeats)).setText(seats);
        ((TextView) findViewById(R.id.tvSuccessTotal)).setText(formatPrice(total));
        ((TextView) findViewById(R.id.tvSuccessName)).setText(buyerName);
        ((TextView) findViewById(R.id.tvSuccessMethod)).setText(paymentMethod);
        ((TextView) findViewById(R.id.tvBookingId)).setText("#" + bookingId);

        // Hiển thị mã QR thật
        android.widget.ImageView ivQR = findViewById(R.id.ivSuccessQR);
        String qrContent = "BookingID: " + bookingId + "\nMovie: " + movieTitle + "\nSeats: " + seats;
        android.graphics.Bitmap qrBitmap = QRUtils.generateQRCode(qrContent, 400);
        if (qrBitmap != null) {
            ivQR.setImageBitmap(qrBitmap);
        }

        // Về trang chủ
        ((Button) findViewById(R.id.btnBackHome)).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private String formatPrice(int price) {
        return String.format(Locale.getDefault(), "%,d", price).replace(",", ".") + "đ";
    }
}