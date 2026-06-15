package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.BookingAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Booking;

import java.util.List;

public class AdminBookingActivity extends AppCompatActivity {

    private RecyclerView rvBookings;
    private BookingAdapter adapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_booking);

        dbHelper = DatabaseHelper.getInstance(this);
        rvBookings = findViewById(R.id.rvAdminBookings);
        rvBookings.setLayoutManager(new LinearLayoutManager(this));

        loadBookings();
    }

    private void loadBookings() {
        List<Booking> list = dbHelper.getAllBookings();
        adapter = new BookingAdapter(list, booking -> {
            Intent intent = new Intent(this, BookingDetailActivity.class);
            intent.putExtra("booking", booking);
            startActivity(intent);
        });
        rvBookings.setAdapter(adapter);
    }
}
