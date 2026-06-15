package com.example.cinematicketbooking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.model.Movie;

import java.util.List;

public class AdminMovieAdapter extends RecyclerView.Adapter<AdminMovieAdapter.ViewHolder> {

    private List<Movie> movieList;
    private OnAdminMovieListener listener;

    public interface OnAdminMovieListener {
        void onEdit(Movie movie);
        void onDelete(Movie movie);
        void onEditShowtimes(Movie movie);
    }

    public AdminMovieAdapter(List<Movie> movieList, OnAdminMovieListener listener) {
        this.movieList = movieList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie_admin, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        holder.tvTitle.setText(movie.getTitle());
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(movie));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(movie));
        holder.btnEditShowtimes.setOnClickListener(v -> listener.onEditShowtimes(movie));
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        ImageButton btnEdit, btnDelete, btnEditShowtimes;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAdminMovieTitle);
            btnEdit = itemView.findViewById(R.id.btnEditMovie);
            btnDelete = itemView.findViewById(R.id.btnDeleteMovie);
            btnEditShowtimes = itemView.findViewById(R.id.btnEditShowtimes);
        }
    }
}