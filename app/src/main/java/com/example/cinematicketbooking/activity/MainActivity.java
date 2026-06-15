package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.adapter.MovieAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Movie;
import com.example.cinematicketbooking.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvNowShowing, rvComingSoon;
    private MovieAdapter nowShowingAdapter, comingSoonAdapter;
    private TextView tvUserGreeting;
    private DatabaseHelper dbHelper;

    private List<Movie> fullNowShowingList = new ArrayList<>();
    private List<Movie> fullComingSoonList = new ArrayList<>();

    private LinearLayout llSearch;
    private EditText etSearch;
    private String currentGenre = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupData();
        setupNavigation();
    }

    private void initViews() {
        tvUserGreeting = findViewById(R.id.tvUserGreeting);
        llSearch = findViewById(R.id.llSearch);
        etSearch = findViewById(R.id.etSearch);

        SharedPreferences prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
        String email = prefs.getString("user_email", "");
        tvUserGreeting.setText(email.isEmpty() ? "Chưa đăng nhập" : email.split("@")[0]);

        findViewById(R.id.btnLogout).setOnClickListener(v -> showLogoutDialog());
        findViewById(R.id.btnSearch).setOnClickListener(v -> toggleSearch());
        findViewById(R.id.btnCloseSearch).setOnClickListener(v -> toggleSearch());
        findViewById(R.id.btnFilter).setOnClickListener(v -> showFilterDialog());

        findViewById(R.id.tvViewAllNowShowing).setOnClickListener(v -> {
            Intent intent = new Intent(this, AllMoviesActivity.class);
            intent.putExtra("is_coming_soon", false);
            startActivity(intent);
        });

        findViewById(R.id.tvViewAllComingSoon).setOnClickListener(v -> {
            Intent intent = new Intent(this, AllMoviesActivity.class);
            intent.putExtra("is_coming_soon", true);
            startActivity(intent);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterMovies(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupData() {
        rvNowShowing = findViewById(R.id.rvNowShowing);
        rvNowShowing.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        fullNowShowingList = dbHelper.getNowShowingMovies();
        nowShowingAdapter = new MovieAdapter(new ArrayList<>(fullNowShowingList), this::openMovieDetail);
        rvNowShowing.setAdapter(nowShowingAdapter);

        rvComingSoon = findViewById(R.id.rvComingSoon);
        rvComingSoon.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        fullComingSoonList = dbHelper.getComingSoonMovies();
        comingSoonAdapter = new MovieAdapter(new ArrayList<>(fullComingSoonList), this::openMovieDetail);
        rvComingSoon.setAdapter(comingSoonAdapter);
    }

    private void setupNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(this, UserBookingHistoryActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, UserDetailActivity.class));
                return true;
            }
            return false;
        });
    }

    private void toggleSearch() {
        if (llSearch.getVisibility() == View.VISIBLE) {
            llSearch.setVisibility(View.GONE);
            etSearch.setText("");
            filterMovies("");
        } else {
            llSearch.setVisibility(View.VISIBLE);
            etSearch.requestFocus();
        }
    }

    private void showFilterDialog() {
        String[] genres = {"Tất cả", "Hành Động", "Kinh Dị", "Hoạt Hình", "Hài", "Tâm Lý", "Gia Đình", "Âm Nhạc"};
        new AlertDialog.Builder(this, R.style.DarkDialogTheme)
                .setTitle("Lọc theo thể loại")
                .setItems(genres, (dialog, which) -> {
                    currentGenre = genres[which];
                    filterMovies(etSearch.getText().toString());
                    Toast.makeText(this, "Đang lọc: " + currentGenre, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void filterMovies(String query) {
        String finalQuery = query.toLowerCase().trim();

        List<Movie> filteredNow = fullNowShowingList.stream()
                .filter(m -> m.getTitle().toLowerCase().contains(finalQuery))
                .filter(m -> currentGenre.equals("Tất cả") || m.getGenre().contains(currentGenre))
                .collect(Collectors.toList());

        List<Movie> filteredSoon = fullComingSoonList.stream()
                .filter(m -> m.getTitle().toLowerCase().contains(finalQuery))
                .filter(m -> currentGenre.equals("Tất cả") || m.getGenre().contains(currentGenre))
                .collect(Collectors.toList());

        nowShowingAdapter.updateList(filteredNow);
        comingSoonAdapter.updateList(filteredSoon);
    }

    private void openMovieDetail(Movie movie) {
        Intent intent = new Intent(MainActivity.this, MovieDetailActivity.class);
        intent.putExtra("movie_id",   movie.getId());
        intent.putExtra("title",      movie.getTitle());
        intent.putExtra("genre",      movie.getGenre());
        intent.putExtra("rating",     movie.getRating());
        intent.putExtra("duration",   movie.getDuration());
        intent.putExtra("price",      movie.getPrice());
        intent.putExtra("imageResId", movie.getImageResId());
        intent.putExtra("isComingSoon", movie.isComingSoon());
        intent.putExtra("description", movie.getDescription());
        intent.putExtra("director",   movie.getDirector());
        intent.putExtra("cast",       movie.getCastList());
        startActivity(intent);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this, R.style.DarkDialogTheme)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất không?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
                    prefs.edit()
                            .putBoolean("is_logged_in", false)
                            .remove("user_id")
                            .remove("user_email")
                            .apply();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }
}