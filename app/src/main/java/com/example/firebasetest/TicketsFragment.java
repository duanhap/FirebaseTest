package com.example.firebasetest;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class TicketsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TicketAdapter adapter;
    private final List<Ticket> ticketList = new ArrayList<>();
    private View progressBar, layoutEmpty;
    private FirebaseFirestore db;
    private boolean needsRefresh = false; // đặt true nếu loadTickets() gọi trước khi view sẵn sàng

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tickets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        progressBar  = view.findViewById(R.id.progressBar);
        layoutEmpty  = view.findViewById(R.id.layoutEmpty);
        recyclerView = view.findViewById(R.id.recyclerViewTickets);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new TicketAdapter(ticketList, requireContext());
        recyclerView.setAdapter(adapter);

        // Nếu đã được yêu cầu refresh trước khi view tạo xong thì load ngay
        if (needsRefresh) {
            needsRefresh = false;
            loadTickets();
        } else {
            loadTickets();
        }
    }

    public void loadTickets() {
        // View chưa sẵn sàng → đánh dấu để load sau khi onViewCreated
        if (progressBar == null || layoutEmpty == null) {
            needsRefresh = true;
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (userId.isEmpty()) return;

        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        db.collection("tickets")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (progressBar == null) return; // fragment detached
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        ticketList.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Ticket ticket = doc.toObject(Ticket.class);
                            ticket.setId(doc.getId());
                            ticketList.add(ticket);
                        }
                        ticketList.sort((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                        adapter.notifyDataSetChanged();
                        layoutEmpty.setVisibility(ticketList.isEmpty() ? View.VISIBLE : View.GONE);
                    } else {
                        if (isAdded()) Toast.makeText(requireContext(), "Lỗi tải vé", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Reset views để tránh leak và null pointer lần sau
        progressBar  = null;
        layoutEmpty  = null;
        recyclerView = null;
        adapter      = null;
    }
}
