package com.example.firebasetest;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    public interface OnBookClickListener {
        void onBookClick(Movie movie, int posterIndex);
    }

    public interface OnItemClickListener {
        void onItemClick(Movie movie, int posterIndex);
    }

    private final List<Movie> movieList;
    private final Context context;
    private final OnBookClickListener bookListener;
    private final OnItemClickListener itemListener;

    private static final int[] POSTERS = {
        R.drawable.phim, R.drawable.phim1, R.drawable.phim2, R.drawable.phim3,
        R.drawable.phim4, R.drawable.phim5, R.drawable.phim6, R.drawable.phim7
    };

    public MovieAdapter(List<Movie> movieList, Context context,
                        OnBookClickListener bookListener, OnItemClickListener itemListener) {
        this.movieList    = movieList;
        this.context      = context;
        this.bookListener = bookListener;
        this.itemListener = itemListener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        int posterIdx = position % POSTERS.length;

        holder.txtTitle.setText(movie.getTitle());
        holder.txtGenre.setText(movie.getGenre() != null ? movie.getGenre() : "Phim chiếu rạp");

        String duration = movie.getDuration();
        holder.txtDuration.setText(duration != null && !duration.isEmpty() ? duration : "");

        double rating = movie.getRating();
        holder.txtRating.setText(rating > 0 ? String.format("%.1f", rating) : "N/A");

        holder.imgMovie.setImageResource(POSTERS[posterIdx]);

        // Tap card → detail
        holder.itemView.setOnClickListener(v -> itemListener.onItemClick(movie, posterIdx));

        // Tap button → booking trực tiếp
        holder.btnBook.setOnClickListener(v -> bookListener.onBookClick(movie, posterIdx));
    }

    @Override
    public int getItemCount() { return movieList.size(); }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtGenre, txtDuration, txtRating;
        ImageView imgMovie;
        MaterialButton btnBook;

        MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle    = itemView.findViewById(R.id.txtTitle);
            txtGenre    = itemView.findViewById(R.id.txtGenre);
            txtDuration = itemView.findViewById(R.id.txtDuration);
            txtRating   = itemView.findViewById(R.id.txtRating);
            imgMovie    = itemView.findViewById(R.id.imgMovie);
            btnBook     = itemView.findViewById(R.id.btnBook);
        }
    }
}
