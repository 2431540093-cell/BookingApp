package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.AdminMovieAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Movie;

import java.util.List;

public class AdminMainActivity extends AppCompatActivity {

    private RecyclerView rvAdminMovies;
    private AdminMovieAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Movie> movieList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        rvAdminMovies = findViewById(R.id.rvAdminMovies);
        rvAdminMovies.setLayoutManager(new LinearLayoutManager(this));

        loadMovies();

        findViewById(R.id.btnAddMovie).setOnClickListener(v -> showMovieDialog(null));
        findViewById(R.id.btnManageBookings).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminBookingActivity.class));
        });
        findViewById(R.id.btnManageUsers).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminUserActivity.class));
        });
        findViewById(R.id.btnLogoutAdmin).setOnClickListener(v -> logout());
    }

    private void loadMovies() {
        movieList = dbHelper.getAllMovies();
        adapter = new AdminMovieAdapter(movieList, new AdminMovieAdapter.OnAdminMovieListener() {
            @Override
            public void onEdit(Movie movie) {
                showMovieDialog(movie);
            }

            @Override
            public void onDelete(Movie movie) {
                new AlertDialog.Builder(AdminMainActivity.this, R.style.DarkDialogTheme)
                        .setTitle("Xóa phim")
                        .setMessage("Bạn có chắc chắn muốn xóa phim này?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            if (dbHelper.deleteMovie(movie.getId())) {
                                Toast.makeText(AdminMainActivity.this, "Đã xóa", Toast.LENGTH_SHORT).show();
                                loadMovies();
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }

            @Override
            public void onEditShowtimes(Movie movie) {
                Intent intent = new Intent(AdminMainActivity.this, AdminShowtimeActivity.class);
                intent.putExtra("movie", movie);
                startActivity(intent);
            }
        });
        rvAdminMovies.setAdapter(adapter);
    }

    private void showMovieDialog(Movie movie) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_movie, null);
        EditText etTitle = view.findViewById(R.id.etAdminMovieTitle);
        EditText etGenre = view.findViewById(R.id.etAdminMovieGenre);
        EditText etPrice = view.findViewById(R.id.etAdminMoviePrice);
        EditText etImage = view.findViewById(R.id.etAdminMovieImage);

        if (movie != null) {
            etTitle.setText(movie.getTitle());
            etGenre.setText(movie.getGenre());
            etPrice.setText(movie.getPrice());
            // Lấy lại tên ảnh gốc (đây là ví dụ đơn giản)
        }

        new AlertDialog.Builder(this, R.style.DarkDialogTheme)
                .setTitle(movie == null ? "Thêm phim" : "Sửa phim")
                .setView(view)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String title = etTitle.getText().toString();
                    String genre = etGenre.getText().toString();
                    String price = etPrice.getText().toString();
                    String image = etImage.getText().toString();

                    if (movie == null) {
                        dbHelper.addMovie(title, genre, 0.0f, "2g", price, false, "Mô tả", "Đạo diễn", "Diễn viên", image);
                    } else {
                        dbHelper.updateMovie(movie.getId(), title, genre, movie.getRating(), movie.getDuration(), price, movie.isComingSoon(), movie.getDescription(), movie.getDirector(), movie.getCastList(), image);
                    }
                    loadMovies();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}