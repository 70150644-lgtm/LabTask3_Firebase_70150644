package com.example.uollabfaultdesk;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

public class FaultAdapter extends RecyclerView.Adapter<FaultAdapter.ViewHolder> {

    /** Item click callback (Lab Task 2). */
    public interface OnItemClickListener {
        void onItemClick(FaultReport report);
    }

    private final ArrayList<FaultReport> reports;
    private final OnItemClickListener listener;

    public FaultAdapter(ArrayList<FaultReport> reports, OnItemClickListener listener) {
        this.reports = reports;
        this.listener = listener;
    }

    // Static inner ViewHolder
    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardRoot;
        TextView tvLabPc, tvPriority, tvProblem, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardRoot = itemView.findViewById(R.id.cardRoot);
            tvLabPc = itemView.findViewById(R.id.tvLabPc);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvProblem = itemView.findViewById(R.id.tvProblem);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fault, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final FaultReport r = reports.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvLabPc.setText(r.getLabRoom() + " · " + r.getPcNumber());
        holder.tvProblem.setText("\uD83D\uDD27  " + r.getProblem());

        // Priority badge
        boolean high = "High".equalsIgnoreCase(r.getPriority());
        String pr = r.getPriority() == null ? "" : r.getPriority().toUpperCase(Locale.ROOT);
        holder.tvPriority.setText(pr);
        holder.tvPriority.setBackgroundResource(high ? R.drawable.bg_badge_high : R.drawable.bg_badge_normal);
        holder.tvPriority.setTextColor(ContextCompat.getColor(ctx, high ? R.color.high_text : R.color.normal_text));

        // Status + Fixed cards look different (grey card)
        boolean fixed = "Fixed".equalsIgnoreCase(r.getStatus());
        if (fixed) {
            holder.tvStatus.setText("\u2713 Fixed");
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.fixed_green));
            holder.cardRoot.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.fixed_card));
        } else {
            holder.tvStatus.setText("\u25CF Open");
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.open_orange));
            holder.cardRoot.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.white));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }
}
