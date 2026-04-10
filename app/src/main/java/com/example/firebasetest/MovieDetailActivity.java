package com.example.firebasetest;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MovieDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MOVIE_ID       = "movie_id";
    public static final String EXTRA_MOVIE_TITLE    = "movie_title";
    public static final String EXTRA_MOVIE_GENRE    = "movie_genre";
    public static final String EXTRA_MOVIE_DURATION = "movie_duration";
    public static final String EXTRA_MOVIE_RATING   = "movie_rating";
    public static final String EXTRA_MOVIE_DESC     = "movie_desc";
    public static final String EXTRA_POSTER_INDEX   = "poster_index";

    private static final int[] POSTERS = {
        R.drawable.phim, R.drawable.phim1, R.drawable.phim2, R.drawable.phim3,
        R.drawable.phim4, R.drawable.phim5, R.drawable.phim6, R.drawable.phim7
    };

    private final ActivityResultLauncher<Intent> bookingLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                setResult(Activity.RESULT_OK); // bubble up to MoviesFragment
                finish();
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        String movieId    = getIntent().getStringExtra(EXTRA_MOVIE_ID);
        String title      = getIntent().getStringExtra(EXTRA_MOVIE_TITLE);
        String genre      = getIntent().getStringExtra(EXTRA_MOVIE_GENRE);
        String duration   = getIntent().getStringExtra(EXTRA_MOVIE_DURATION);
        double rating     = getIntent().getDoubleExtra(EXTRA_MOVIE_RATING, 0);
        String desc       = getIntent().getStringExtra(EXTRA_MOVIE_DESC);
        int posterIndex   = getIntent().getIntExtra(EXTRA_POSTER_INDEX, 0);

        // Toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Poster
        ((ImageView) findViewById(R.id.imgPoster))
            .setImageResource(POSTERS[posterIndex % POSTERS.length]);

        // Title & rating
        ((TextView) findViewById(R.id.txtTitle)).setText(title);
        String ratingStr = rating > 0 ? String.format("%.1f", rating) : "N/A";
        ((TextView) findViewById(R.id.txtRating)).setText(ratingStr);
        ((TextView) findViewById(R.id.txtStatRating)).setText(ratingStr);

        // Genre chip
        ((TextView) findViewById(R.id.chipGenre))
            .setText(genre != null && !genre.isEmpty() ? genre : "Phim chiếu rạp");

        // Duration chip + stat
        String dur = duration != null && !duration.isEmpty() ? duration : "--";
        ((TextView) findViewById(R.id.chipDuration)).setText("🕐 " + dur);
        // Extract just the number for stat (e.g. "149 phút" → "149'")
        String durShort = dur.replaceAll("[^0-9]", "");
        ((TextView) findViewById(R.id.txtStatDuration))
            .setText(durShort.isEmpty() ? dur : durShort + "'");

        // Description
        String description = (desc != null && !desc.isEmpty())
            ? desc : "Chưa có mô tả cho bộ phim này.";
        ((TextView) findViewById(R.id.txtDescription)).setText(description);

        // Đặt vé button
        findViewById(R.id.btnBookNow).setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra(BookingActivity.EXTRA_MOVIE_ID,       movieId);
            intent.putExtra(BookingActivity.EXTRA_MOVIE_TITLE,    title);
            intent.putExtra(BookingActivity.EXTRA_MOVIE_GENRE,    genre);
            intent.putExtra(BookingActivity.EXTRA_MOVIE_DURATION, duration);
            intent.putExtra(BookingActivity.EXTRA_POSTER_INDEX,   posterIndex);
            bookingLauncher.launch(intent);
        });
    }
}
