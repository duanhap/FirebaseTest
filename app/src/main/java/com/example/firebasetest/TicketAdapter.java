package com.example.firebasetest;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    private final List<Ticket> ticketList;
    private final Context context;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public TicketAdapter(List<Ticket> ticketList, Context context) {
        this.ticketList = ticketList;
        this.context = context;
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        Ticket ticket = ticketList.get(position);
        holder.txtTicketMovie.setText(ticket.getMovieTitle());

        String showtime = ticket.getShowtime();
        String seats = ticket.getSeatCount() > 0 ? ticket.getSeatCount() + " ghế" : "1 ghế";
        holder.txtTicketStatus.setText(showtime != null ? showtime + " · " + seats : seats);

        // Short ticket ID
        String id = ticket.getId();
        holder.txtTicketId.setText(id != null ? "#" + id.substring(0, Math.min(6, id.length())).toUpperCase() : "#------");

        // Format date
        if (ticket.getTimestamp() > 0) {
            holder.txtTicketDate.setText(sdf.format(new Date(ticket.getTimestamp())));
        } else {
            holder.txtTicketDate.setText("--/--/----");
        }
    }

    @Override
    public int getItemCount() {
        return ticketList.size();
    }

    static class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView txtTicketMovie, txtTicketStatus, txtTicketId, txtTicketDate;

        TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTicketMovie = itemView.findViewById(R.id.txtTicketMovie);
            txtTicketStatus = itemView.findViewById(R.id.txtTicketStatus);
            txtTicketId = itemView.findViewById(R.id.txtTicketId);
            txtTicketDate = itemView.findViewById(R.id.txtTicketDate);
        }
    }
}
