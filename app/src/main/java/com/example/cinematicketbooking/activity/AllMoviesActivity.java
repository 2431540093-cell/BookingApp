package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.MovieAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Movie;

import java.util.List;

public class AllMoviesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_movies);

        boolean isComingSoon = getIntent().getBooleanExtra("is_coming_soon", false);
        String title = isComingSoon ? "Phim Sắp Chiếu" : "Phim Đang Chiếu";

        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText(title);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvAllMovies);
        rv.setLayoutManager(new GridLayoutManager(this, 2));

        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        List<Movie> movies = isComingSoon ? dbHelper.getComingSoonMovies() : dbHelper.getNowShowingMovies();

        MovieAdapter adapter = new MovieAdapter(movies, this::openMovieDetail);
        rv.setAdapter(adapter);
    }

    private void openMovieDetail(Movie movie) {
        Intent intent = new Intent(this, MovieDetailActivity.class);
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
}