package com.example.firebasetest;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MoviesFragment extends Fragment {

    private MovieAdapter adapter;
    private final List<Movie> movieList = new ArrayList<>();
    private View progressBar, txtEmpty;
    private FirebaseFirestore db;

    private final ActivityResultLauncher<Intent> bookingLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                if (getActivity() instanceof MovieActivity) {
                    ((MovieActivity) getActivity()).onTicketBooked();
                }
            }
        });

    // Launcher cho cả detail (detail có thể dẫn đến booking)
    private final ActivityResultLauncher<Intent> detailLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                if (getActivity() instanceof MovieActivity) {
                    ((MovieActivity) getActivity()).onTicketBooked();
                }
            }
        });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_movies, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        progressBar = view.findViewById(R.id.progressBar);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewMovies);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MovieAdapter(movieList, requireContext(), this::openBooking, this::openDetail);
        recyclerView.setAdapter(adapter);

        loadMovies();
    }

    private void openBooking(Movie movie, int posterIndex) {
        Intent intent = new Intent(requireContext(), BookingActivity.class);
        intent.putExtra(BookingActivity.EXTRA_MOVIE_ID,       movie.getId());
        intent.putExtra(BookingActivity.EXTRA_MOVIE_TITLE,    movie.getTitle());
        intent.putExtra(BookingActivity.EXTRA_MOVIE_GENRE,    movie.getGenre());
        intent.putExtra(BookingActivity.EXTRA_MOVIE_DURATION, movie.getDuration());
        intent.putExtra(BookingActivity.EXTRA_POSTER_INDEX,   posterIndex);
        bookingLauncher.launch(intent);
    }

    private void openDetail(Movie movie, int posterIndex) {
        Intent intent = new Intent(requireContext(), MovieDetailActivity.class);
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID,       movie.getId());
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_TITLE,    movie.getTitle());
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_GENRE,    movie.getGenre());
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_DURATION, movie.getDuration());
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_RATING,   movie.getRating());
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_DESC,     movie.getDescription());
        intent.putExtra(MovieDetailActivity.EXTRA_POSTER_INDEX,   posterIndex);
        detailLauncher.launch(intent);
    }

    private void loadMovies() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("movies").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().isEmpty()) {
                seedMovies();
            } else {
                progressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    movieList.clear();
                    for (QueryDocumentSnapshot doc : task.getResult()) {
                        Movie movie = doc.toObject(Movie.class);
                        movie.setId(doc.getId());
                        movieList.add(movie);
                    }
                    adapter.notifyDataSetChanged();
                    txtEmpty.setVisibility(movieList.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(requireContext(), "Lỗi tải phim", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void seedMovies() {
        List<Map<String, Object>> movies = new ArrayList<>();

        String[][] data = {
            {"Avengers: Endgame", "Hành động / Phiêu lưu", "149 phút", "8.4", "Sau sự kiện Thanos tiêu diệt một nửa vũ trụ, các Avengers còn lại tập hợp để đảo ngược hậu quả."},
            {"Inception", "Khoa học viễn tưởng / Hành động", "148 phút", "8.8", "Một tên trộm chuyên xâm nhập vào giấc mơ của người khác để đánh cắp bí mật."},
            {"Interstellar", "Khoa học viễn tưởng / Phiêu lưu", "169 phút", "8.6", "Một nhóm phi hành gia du hành qua lỗ sâu không gian để tìm kiếm ngôi nhà mới cho nhân loại."},
            {"The Dark Knight", "Hành động / Tội phạm", "152 phút", "9.0", "Batman đối mặt với Joker, kẻ phản diện hỗn loạn muốn đẩy Gotham vào vô chính phủ."},
            {"Spider-Man: No Way Home", "Hành động / Phiêu lưu", "148 phút", "8.2", "Peter Parker yêu cầu Doctor Strange xóa ký ức về danh tính của mình, mở ra đa vũ trụ."},
            {"Dune: Part Two", "Khoa học viễn tưởng / Sử thi", "166 phút", "8.5", "Paul Atreides hợp nhất với người Fremen để trả thù những kẻ đã phá hủy gia đình mình."},
            {"Oppenheimer", "Tiểu sử / Lịch sử", "180 phút", "8.3", "Câu chuyện về J. Robert Oppenheimer và quá trình phát triển bom nguyên tử trong Thế chiến II."},
            {"Guardians of the Galaxy Vol. 3", "Hành động / Hài hước", "150 phút", "7.9", "Nhóm Vệ binh Dải Ngân Hà thực hiện nhiệm vụ cuối cùng để bảo vệ Rocket khỏi quá khứ đau thương."}
        };

        com.google.firebase.firestore.WriteBatch batch = db.batch();
        for (String[] d : data) {
            Map<String, Object> movie = new HashMap<>();
            movie.put("title", d[0]);
            movie.put("genre", d[1]);
            movie.put("duration", d[2]);
            movie.put("rating", Double.parseDouble(d[3]));
            movie.put("description", d[4]);
            batch.set(db.collection("movies").document(), movie);
        }

        batch.commit().addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                loadMovies(); // reload after seed
            } else {
                Toast.makeText(requireContext(), "Lỗi seed dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showBookDialog(Movie movie) {
        // Replaced by BookingActivity - this method is no longer used
    }

    private void bookTicket(Movie movie, String showtime, int seatCount) {
        // Replaced by BookingActivity - this method is no longer used
    }
}
