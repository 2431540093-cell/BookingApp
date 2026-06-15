package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.BookingAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Booking;
import com.example.cinematicketbooking.model.User;

import java.util.List;

public class UserDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        User user = (User) getIntent().getSerializableExtra("user");
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);

        if (user == null) {
            // Nếu không truyền user qua intent, lấy user hiện tại từ prefs
            android.content.SharedPreferences prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
            int userId = prefs.getInt("user_id", -1);
            if (userId != -1) {
                user = dbHelper.getUserById(userId);
            }
        }

        if (user == null) {
            finish();
            return;
        }

        TextView tvName = findViewById(R.id.tvUserDetailName);
        TextView tvEmail = findViewById(R.id.tvUserDetailEmail);
        TextView tvPhone = findViewById(R.id.tvUserDetailPhone);
        RecyclerView rvBookings = findViewById(R.id.rvUserBookings);

        tvName.setText(user.getFullName());
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhone());

        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        List<Booking> list = dbHelper.getBookingsByUserId(user.getId());
        BookingAdapter adapter = new BookingAdapter(list, booking -> {
            Intent intent = new Intent(this, BookingDetailActivity.class);
            intent.putExtra("booking", booking);
            startActivity(intent);
        });
        rvBookings.setAdapter(adapter);
    }
}
