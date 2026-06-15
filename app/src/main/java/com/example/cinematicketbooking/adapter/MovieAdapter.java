package com.example.cinematicketbooking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinematicketbooking.model.Movie;

import com.example.cinematicketbooking.R;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private final List<Movie> movieList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Movie movie);
    }

    public MovieAdapter(List<Movie> movieList, OnItemClickListener listener) {
        this.movieList = movieList;
        this.listener = listener;
    }

    public void updateList(List<Movie> newList) {
        this.movieList.clear();
        this.movieList.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.tvMovieTitle.setText(movie.getTitle());
        holder.tvMovieGenre.setText(movie.getGenre());
        holder.ivMoviePoster.setImageResource(movie.getImageResId());

        if (movie.isComingSoon()) {
            holder.tvMovieRating.setVisibility(View.GONE);
            holder.tvComingSoon.setVisibility(View.VISIBLE);
        } else {
            holder.tvComingSoon.setVisibility(View.GONE);
            holder.tvMovieRating.setVisibility(View.VISIBLE);
            holder.tvMovieRating.setText(movie.getRating() + "");
        }

        holder.btnBookTicket.setOnClickListener(v -> listener.onItemClick(movie));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(movie));
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMoviePoster;
        TextView tvMovieTitle, tvMovieGenre, tvMovieRating, tvComingSoon;
        Button btnBookTicket;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMoviePoster = itemView.findViewById(R.id.moviePoster);
            tvMovieTitle = itemView.findViewById(R.id.movieTitle);
            tvMovieGenre = itemView.findViewById(R.id.movieGenre);
            tvMovieRating = itemView.findViewById(R.id.tvMovieRating);
            tvComingSoon = itemView.findViewById(R.id.tvComingSoon);
            btnBookTicket = itemView.findViewById(R.id.btnBookTicket);
        }
    }
}