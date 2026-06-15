package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.BookingAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Booking;

import java.util.List;

public class UserBookingHistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private BookingAdapter adapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_history);

        dbHelper = DatabaseHelper.getInstance(this);
        rvHistory = findViewById(R.id.rvUserHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        loadHistory();
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId != -1) {
            List<Booking> list = dbHelper.getBookingsByUserId(userId);
            adapter = new BookingAdapter(list, booking -> {
                Intent intent = new Intent(this, BookingDetailActivity.class);
                intent.putExtra("booking", booking);
                startActivity(intent);
            });
            rvHistory.setAdapter(adapter);
        }
    }
}
