package com.example.firebasetest;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

public class MovieActivity extends AppCompatActivity {

    private TicketsFragment ticketsFragment;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);

        ticketsFragment = new TicketsFragment();
        MoviesFragment moviesFragment = new MoviesFragment();

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @Override
            public int getItemCount() { return 2; }

            @Override
            public Fragment createFragment(int position) {
                return position == 0 ? moviesFragment : ticketsFragment;
            }
        });

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(position == 0 ? "🎬  Đang chiếu" : "🎟️  Vé của tôi");
        }).attach();

        // Logout button
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Đăng xuất")
                    .setMessage("Bạn có chắc muốn đăng xuất?")
                    .setPositiveButton("Đăng xuất", (d, w) -> {
                        FirebaseAuth.getInstance().signOut();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        // My tickets shortcut button
        findViewById(R.id.btnMyTickets).setOnClickListener(v -> viewPager.setCurrentItem(1, true));
    }

    // Called from MoviesFragment after booking
    public void onTicketBooked() {
        // Switch to tickets tab and refresh
        viewPager.setCurrentItem(1, true);
        ticketsFragment.loadTickets();
    }
}
