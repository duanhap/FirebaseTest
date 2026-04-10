package com.example.firebasetest;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class BookingActivity extends AppCompatActivity {

    public static final String EXTRA_MOVIE_ID    = "movie_id";
    public static final String EXTRA_MOVIE_TITLE = "movie_title";
    public static final String EXTRA_MOVIE_GENRE = "movie_genre";
    public static final String EXTRA_MOVIE_DURATION = "movie_duration";
    public static final String EXTRA_POSTER_INDEX = "poster_index";

    private static final int SEAT_PRICE = 85000; // VND per seat
    private static final int ROWS = 6;
    private static final int COLS = 8;
    // Pre-booked seats (simulate already sold)
    private static final Set<String> BOOKED_SEATS = new HashSet<>();
    static {
        BOOKED_SEATS.add("A3"); BOOKED_SEATS.add("A4");
        BOOKED_SEATS.add("B1"); BOOKED_SEATS.add("B7");
        BOOKED_SEATS.add("C3"); BOOKED_SEATS.add("C4"); BOOKED_SEATS.add("C5");
        BOOKED_SEATS.add("D6"); BOOKED_SEATS.add("E2"); BOOKED_SEATS.add("E3");
    }

    private final Set<String> selectedSeats = new HashSet<>();
    private String selectedShowtime = "";
    private String selectedDate = "";

    private TextView txtSelectedSeats, txtTotalPrice;
    private DateAdapter dateAdapter;
    private ShowtimeAdapter showtimeAdapter;

    private String movieId, movieTitle, movieGenre, movieDuration;
    private int posterIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        movieId       = getIntent().getStringExtra(EXTRA_MOVIE_ID);
        movieTitle    = getIntent().getStringExtra(EXTRA_MOVIE_TITLE);
        movieGenre    = getIntent().getStringExtra(EXTRA_MOVIE_GENRE);
        movieDuration = getIntent().getStringExtra(EXTRA_MOVIE_DURATION);
        posterIndex   = getIntent().getIntExtra(EXTRA_POSTER_INDEX, 0);

        setupToolbar();
        setupMovieInfo();
        setupDates();
        setupShowtimes();
        setupSeatGrid();
        setupBottomBar();
    }

    private void setupToolbar() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupMovieInfo() {
        ((TextView) findViewById(R.id.txtMovieTitle)).setText(movieTitle);
        ((TextView) findViewById(R.id.txtMovieGenre)).setText(movieGenre != null ? movieGenre : "");
        ((TextView) findViewById(R.id.txtMovieDuration)).setText(movieDuration != null ? movieDuration : "");

        int[] posters = {R.drawable.phim, R.drawable.phim1, R.drawable.phim2, R.drawable.phim3,
                         R.drawable.phim4, R.drawable.phim5, R.drawable.phim6, R.drawable.phim7};
        ((ImageView) findViewById(R.id.imgMoviePoster)).setImageResource(posters[posterIndex % posters.length]);
    }

    private void setupDates() {
        List<DateItem> dates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        String[] dayNames = {"CN", "T2", "T3", "T4", "T5", "T6", "T7"};
        String[] monthNames = {"Th1","Th2","Th3","Th4","Th5","Th6","Th7","Th8","Th9","Th10","Th11","Th12"};

        for (int i = 0; i < 7; i++) {
            int dow = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun
            dates.add(new DateItem(
                dayNames[dow],
                String.valueOf(cal.get(Calendar.DAY_OF_MONTH)),
                monthNames[cal.get(Calendar.MONTH)],
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime())
            ));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        dateAdapter = new DateAdapter(dates, 0, pos -> {
            selectedDate = dates.get(pos).fullDate;
            updateBottomBar();
        });
        selectedDate = dates.get(0).fullDate;

        RecyclerView rv = findViewById(R.id.recyclerDates);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(dateAdapter);
    }

    private void setupShowtimes() {
        String[][] times = {{"10:00","Phòng 1"},{"12:30","Phòng 2"},{"15:00","Phòng 1"},
                            {"17:45","Phòng 3"},{"20:00","Phòng 2"},{"22:30","Phòng 4"}};
        List<ShowtimeItem> list = new ArrayList<>();
        for (String[] t : times) list.add(new ShowtimeItem(t[0], t[1]));

        showtimeAdapter = new ShowtimeAdapter(list, -1, pos -> {
            selectedShowtime = list.get(pos).time;
            updateBottomBar();
        });

        RecyclerView rv = findViewById(R.id.recyclerShowtimes);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(showtimeAdapter);
    }

    private void setupSeatGrid() {
        LinearLayout grid = findViewById(R.id.seatGrid);
        String[] rowLabels = {"A","B","C","D","E","F"};

        for (int r = 0; r < ROWS; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);

            // Row label
            TextView label = new TextView(this);
            label.setText(rowLabels[r]);
            label.setTextColor(0xFF888888);
            label.setTextSize(12);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(28, ViewGroup.LayoutParams.WRAP_CONTENT);
            label.setLayoutParams(lp);

            row.addView(label);

            for (int c = 1; c <= COLS; c++) {
                String seatId = rowLabels[r] + c;
                View seat = createSeatView(seatId);
                row.addView(seat);
            }

            // Row label right
            TextView labelR = new TextView(this);
            labelR.setText(rowLabels[r]);
            labelR.setTextColor(0xFF888888);
            labelR.setTextSize(12);
            LinearLayout.LayoutParams lpR = new LinearLayout.LayoutParams(28, ViewGroup.LayoutParams.WRAP_CONTENT);
            labelR.setLayoutParams(lpR);
            row.addView(labelR);

            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.setMargins(0, 6, 0, 6);
            row.setLayoutParams(rowLp);
            grid.addView(row);
        }
    }

    private View createSeatView(String seatId) {
        View seat = new View(this);
        int sizePx = dpToPx(28);
        int marginPx = dpToPx(3);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sizePx, sizePx);
        lp.setMargins(marginPx, 0, marginPx, 0);
        seat.setLayoutParams(lp);

        if (BOOKED_SEATS.contains(seatId)) {
            seat.setBackgroundResource(R.drawable.seat_booked);
        } else {
            seat.setBackgroundResource(R.drawable.seat_available);
            seat.setOnClickListener(v -> toggleSeat(seat, seatId));
        }
        return seat;
    }

    private void toggleSeat(View seat, String seatId) {
        if (selectedSeats.contains(seatId)) {
            selectedSeats.remove(seatId);
            seat.setBackgroundResource(R.drawable.seat_available);
        } else {
            selectedSeats.add(seatId);
            seat.setBackgroundResource(R.drawable.seat_selected);
        }
        updateBottomBar();
    }

    private void setupBottomBar() {
        txtSelectedSeats = findViewById(R.id.txtSelectedSeats);
        txtTotalPrice    = findViewById(R.id.txtTotalPrice);

        findViewById(R.id.btnConfirmBook).setOnClickListener(v -> confirmBooking());
        updateBottomBar();
    }

    private void updateBottomBar() {
        int count = selectedSeats.size();
        if (count == 0) {
            txtSelectedSeats.setText("Chưa chọn ghế");
            txtTotalPrice.setText("0 đ");
        } else {
            List<String> sorted = new ArrayList<>(selectedSeats);
            java.util.Collections.sort(sorted);
            txtSelectedSeats.setText("Ghế: " + String.join(", ", sorted));
            txtTotalPrice.setText(formatPrice(count * SEAT_PRICE) + " đ");
        }
    }

    private void confirmBooking() {
        if (selectedSeats.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất 1 ghế", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedShowtime.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn suất chiếu", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "anonymous";

        List<String> seatList = new ArrayList<>(selectedSeats);
        java.util.Collections.sort(seatList);

        Map<String, Object> ticket = new HashMap<>();
        ticket.put("userId", userId);
        ticket.put("movieId", movieId);
        ticket.put("movieTitle", movieTitle);
        ticket.put("showtime", selectedDate + " · " + selectedShowtime);
        ticket.put("seatCount", seatList.size());
        ticket.put("seats", String.join(", ", seatList));
        ticket.put("totalPrice", seatList.size() * SEAT_PRICE);
        ticket.put("timestamp", System.currentTimeMillis());

        MaterialButton btn = findViewById(R.id.btnConfirmBook);
        btn.setEnabled(false);
        btn.setText("Đang xử lý...");

        FirebaseFirestore.getInstance().collection("tickets").add(ticket)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Đặt vé thành công! 🎉", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btn.setEnabled(true);
                    btn.setText("Đặt vé");
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private String formatPrice(int price) {
        return String.format(Locale.getDefault(), "%,d", price).replace(',', '.');
    }

    // ── Data models ──────────────────────────────────────────────────────────

    static class DateItem {
        String dayName, dayNum, month, fullDate;
        DateItem(String dayName, String dayNum, String month, String fullDate) {
            this.dayName = dayName; this.dayNum = dayNum;
            this.month = month; this.fullDate = fullDate;
        }
    }

    static class ShowtimeItem {
        String time, hall;
        ShowtimeItem(String time, String hall) { this.time = time; this.hall = hall; }
    }

    // ── Adapters ─────────────────────────────────────────────────────────────

    static class DateAdapter extends RecyclerView.Adapter<DateAdapter.VH> {
        interface OnSelect { void onSelect(int pos); }
        private final List<DateItem> items;
        private int selected;
        private final OnSelect listener;

        DateAdapter(List<DateItem> items, int selected, OnSelect listener) {
            this.items = items; this.selected = selected; this.listener = listener;
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_date, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            DateItem d = items.get(pos);
            h.dayName.setText(d.dayName);
            h.dayNum.setText(d.dayNum);
            h.month.setText(d.month);
            boolean sel = pos == selected;
            h.card.setBackgroundResource(sel ? R.drawable.bg_date_selected : R.drawable.bg_date_normal);
            h.dayName.setTextColor(sel ? 0xFFFFFFFF : 0xFF888888);
            h.dayNum.setTextColor(sel ? 0xFFFFFFFF : 0xFFFFFFFF);
            h.month.setTextColor(sel ? 0xFFFFFFFF : 0xFF888888);
            h.card.setOnClickListener(v -> {
                int old = selected; selected = h.getAdapterPosition();
                notifyItemChanged(old); notifyItemChanged(selected);
                listener.onSelect(selected);
            });
        }

        @Override public int getItemCount() { return items.size(); }

        static class VH extends RecyclerView.ViewHolder {
            View card; TextView dayName, dayNum, month;
            VH(View v) {
                super(v);
                card = v.findViewById(R.id.dateCard);
                dayName = v.findViewById(R.id.txtDayName);
                dayNum  = v.findViewById(R.id.txtDayNum);
                month   = v.findViewById(R.id.txtMonth);
            }
        }
    }

    static class ShowtimeAdapter extends RecyclerView.Adapter<ShowtimeAdapter.VH> {
        interface OnSelect { void onSelect(int pos); }
        private final List<ShowtimeItem> items;
        private int selected;
        private final OnSelect listener;

        ShowtimeAdapter(List<ShowtimeItem> items, int selected, OnSelect listener) {
            this.items = items; this.selected = selected; this.listener = listener;
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_showtime, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            ShowtimeItem s = items.get(pos);
            h.time.setText(s.time);
            h.hall.setText(s.hall);
            boolean sel = pos == selected;
            h.card.setBackgroundResource(sel ? R.drawable.bg_date_selected : R.drawable.bg_date_normal);
            h.time.setTextColor(sel ? 0xFFFFFFFF : 0xFFFFFFFF);
            h.hall.setTextColor(sel ? 0xFFFFFFFF : 0xFF888888);
            h.card.setOnClickListener(v -> {
                int old = selected; selected = h.getAdapterPosition();
                notifyItemChanged(old); notifyItemChanged(selected);
                listener.onSelect(selected);
            });
        }

        @Override public int getItemCount() { return items.size(); }

        static class VH extends RecyclerView.ViewHolder {
            View card; TextView time, hall;
            VH(View v) {
                super(v);
                card = v.findViewById(R.id.showtimeCard);
                time = v.findViewById(R.id.txtTime);
                hall = v.findViewById(R.id.txtHall);
            }
        }
    }
}
