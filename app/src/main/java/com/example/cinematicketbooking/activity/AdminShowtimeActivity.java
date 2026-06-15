package com.example.cinematicketbooking.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.ShowtimeAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Movie;
import com.example.cinematicketbooking.model.Showtime;

import java.util.List;

public class AdminShowtimeActivity extends AppCompatActivity {

    private RecyclerView rvShowtimes;
    private ShowtimeAdapter adapter;
    private DatabaseHelper dbHelper;
    private Movie movie;
    private List<Showtime> showtimeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_showtime);

        dbHelper = DatabaseHelper.getInstance(this);
        movie = (Movie) getIntent().getSerializableExtra("movie");

        TextView tvTitle = findViewById(R.id.tvShowtimeMovieTitle);
        tvTitle.setText("Suất chiếu: " + movie.getTitle());

        rvShowtimes = findViewById(R.id.rvAdminShowtimes);
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));

        loadShowtimes();

        findViewById(R.id.btnAddShowtime).setOnClickListener(v -> showAddDialog());
    }

    private void loadShowtimes() {
        showtimeList = dbHelper.getShowtimeObjectsForMovie(movie.getId());
        adapter = new ShowtimeAdapter(showtimeList, st -> {
            new AlertDialog.Builder(this, R.style.DarkDialogTheme)
                    .setTitle("Xóa suất chiếu")
                    .setMessage("Xóa suất chiếu này?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        if (dbHelper.deleteShowtime(st.getId())) {
                            loadShowtimes();
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
        rvShowtimes.setAdapter(adapter);
    }

    private void showAddDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_showtime, null);
        EditText etTime = view.findViewById(R.id.etNewShowtime);

        new AlertDialog.Builder(this, R.style.DarkDialogTheme)
                .setTitle("Thêm suất chiếu")
                .setView(view)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String time = etTime.getText().toString();
                    if (!time.isEmpty()) {
                        dbHelper.addShowtime(movie.getId(), time);
                        loadShowtimes();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
