package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinematicketbooking.R;

import java.util.Locale;

public class PaymentActivity extends AppCompatActivity {

    private String selectedMethod = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Nhận dữ liệu
        String movieTitle = getIntent().getStringExtra("movie_title");
        String showTime   = getIntent().getStringExtra("show_time");
        String seats      = getIntent().getStringExtra("seats");
        int    total      = getIntent().getIntExtra("total", 0);
        String buyerName  = getIntent().getStringExtra("buyer_name");
        String buyerEmail = getIntent().getStringExtra("buyer_email");
        long   bookingId  = getIntent().getLongExtra("booking_id", -1);

        // Bind views
        ((ImageButton) findViewById(R.id.btnBack)).setOnClickListener(v -> finish());

        ((TextView) findViewById(R.id.tvPayMovieTitle)).setText(movieTitle);
        ((TextView) findViewById(R.id.tvPayShowTime)).setText(showTime);
        ((TextView) findViewById(R.id.tvPaySeats)).setText(seats);
        ((TextView) findViewById(R.id.tvPayBuyerName)).setText(buyerName);
        ((TextView) findViewById(R.id.tvPayBuyerEmail)).setText(buyerEmail);
        ((TextView) findViewById(R.id.tvPayTotal)).setText(formatPrice(total));

        // Phương thức thanh toán
        LinearLayout llMomo    = findViewById(R.id.llMomo);
        LinearLayout llVnpay   = findViewById(R.id.llVnpay);
        LinearLayout llZalopay = findViewById(R.id.llZalopay);

        View[] methods = {llMomo, llVnpay, llZalopay};
        String[] methodNames = {"MoMo", "VNPay", "ZaloPay"};

        for (int i = 0; i < methods.length; i++) {
            final String name = methodNames[i];
            final View method = methods[i];
            method.setOnClickListener(v -> {
                selectedMethod = name;
                for (View m : methods) m.setSelected(false);
                method.setSelected(true);
            });
        }

        Button btnPay = findViewById(R.id.btnConfirmPayment);
        btnPay.setOnClickListener(v -> {
            if (selectedMethod == null) {
                Toast.makeText(this, "Vui lòng chọn phương thức thanh toán!", Toast.LENGTH_SHORT).show();
                return;
            }
            // Giả lập thanh toán thành công → sang trang thành công
            Intent intent = new Intent(this, BookingSuccessActivity.class);
            intent.putExtra("movie_title",    movieTitle);
            intent.putExtra("show_time",      showTime);
            intent.putExtra("seats",          seats);
            intent.putExtra("total",          total);
            intent.putExtra("buyer_name",     buyerName);
            intent.putExtra("payment_method", selectedMethod);
            intent.putExtra("booking_id",     bookingId);
            startActivity(intent);
            finish();
        });
    }

    private String formatPrice(int price) {
        return String.format(Locale.getDefault(), "%,d", price).replace(",", ".") + "đ";
    }
}