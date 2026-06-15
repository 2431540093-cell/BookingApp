package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.database.DatabaseHelper;

import java.util.List;

public class MovieDetailActivity extends AppCompatActivity {

    private String selectedShowTime = null;
    private Button btnBookTicket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        ImageButton  btnBack      = findViewById(R.id.btnBack);
        ImageView    ivPoster     = findViewById(R.id.detailMoviePoster);
        TextView     tvTitle      = findViewById(R.id.detailMovieTitle);
        TextView     tvGenre      = findViewById(R.id.detailMovieGenre);
        TextView     tvRating     = findViewById(R.id.tvDetailRating);
        TextView     tvPrice      = findViewById(R.id.tvDetailPrice);
        LinearLayout llShowTimes  = findViewById(R.id.llShowTimes);
        btnBookTicket              = findViewById(R.id.btnBookTicket);

        int     movieId      = getIntent().getIntExtra("movie_id", -1);
        String  title        = getIntent().getStringExtra("title");
        String  genre        = getIntent().getStringExtra("genre");
        float   rating       = getIntent().getFloatExtra("rating", 0f);
        String  price        = getIntent().getStringExtra("price");
        int     imageResId   = getIntent().getIntExtra("imageResId", R.mipmap.ic_launcher);
        boolean isComingSoon = getIntent().getBooleanExtra("isComingSoon", false);

        tvTitle.setText(title);
        tvGenre.setText(genre);
        ivPoster.setImageResource(imageResId);
        tvRating.setText(rating > 0 ? String.valueOf(rating) : "--");
        if (price != null) tvPrice.setText(getString(R.string.price_from, price));

        if (isComingSoon) {
            btnBookTicket.setText(R.string.coming_soon_btn);
            btnBookTicket.setEnabled(false);
            btnBookTicket.setAlpha(0.5f);
            llShowTimes.setVisibility(View.GONE);
        } else {
            buildShowTimeButtons(llShowTimes, movieId);
        }

        btnBack.setOnClickListener(v -> finish());

        btnBookTicket.setEnabled(false);
        btnBookTicket.setAlpha(0.5f);
        btnBookTicket.setOnClickListener(v -> {
            // Kiểm tra đăng nhập
            SharedPreferences prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
            boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);

            if (!isLoggedIn) {
                Toast.makeText(this, "Vui lòng đăng nhập để đặt vé!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MovieDetailActivity.this, LoginActivity.class);
                startActivity(intent);
                return;
            }

            if (selectedShowTime == null) {
                Toast.makeText(this, "Vui lòng chọn suất chiếu!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(MovieDetailActivity.this, SeatSelectionActivity.class);
            intent.putExtra("movie_id",    movieId);
            intent.putExtra("movie_title", title);
            intent.putExtra("show_time",   selectedShowTime);
            startActivity(intent);
        });
    }

    private void buildShowTimeButtons(LinearLayout container, int movieId) {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        List<String> showTimes = db.getShowTimesForMovie(movieId);

        if (showTimes.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Chưa có suất chiếu.");
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tv.setTextSize(14f);
            container.addView(tv);
            return;
        }

        String currentDate = "";

        for (String fullLabel : showTimes) {
            // fullLabel dạng: "T6, 13/06 · 18:30 · IMAX"
            String[] parts = fullLabel.split(" · ");
            String date = parts.length > 0 ? parts[0] : "";
            String time = parts.length > 1 ? parts[1] : fullLabel;
            String type = parts.length > 2 ? parts[2] : "";

            // Thêm label ngày nếu là ngày mới
            if (!date.equals(currentDate)) {
                currentDate = date;

                TextView tvDate = new TextView(this);
                tvDate.setText(date);
                tvDate.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                tvDate.setTextSize(13f);
                LinearLayout.LayoutParams lpDate = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                lpDate.setMargins(0, 8, 0, 8);
                tvDate.setLayoutParams(lpDate);
                container.addView(tvDate);
            }

            View chip = LayoutInflater.from(this).inflate(R.layout.item_showtime_chip, container, false);
            TextView tvTime = chip.findViewById(R.id.tvTime);
            TextView tvType = chip.findViewById(R.id.tvType);
            tvTime.setText(time);
            tvType.setText(type);

            chip.setOnClickListener(v -> {
                selectedShowTime = fullLabel;
                highlightSelectedChip(container, v);
                btnBookTicket.setEnabled(true);
                btnBookTicket.setAlpha(1f);
            });

            container.addView(chip);
        }
    }

    private void highlightSelectedChip(LinearLayout root, View selected) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            // Reset tất cả chip (bỏ qua TextView là label ngày)
            if (!(child instanceof TextView)) {
                child.setSelected(false);
            }
        }
        selected.setSelected(true);
    }
}