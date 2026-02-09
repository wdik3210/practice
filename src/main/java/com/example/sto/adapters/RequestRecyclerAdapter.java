package com.example.sto.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sto.R;
import com.example.sto.models.Request;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;

public class RequestRecyclerAdapter extends RecyclerView.Adapter<RequestRecyclerAdapter.ViewHolder> {
    private ArrayList<Request> list;
    private int currentUserId;
    private String userRole;
    private OnRequestClickListener listener;

    public interface OnRequestClickListener {
        void onItemClick(Request request);
    }

    public RequestRecyclerAdapter(ArrayList<Request> list, int currentUserId, String userRole, OnRequestClickListener listener) {
        this.list = list;
        this.currentUserId = currentUserId;
        this.userRole = userRole;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Request req = list.get(position);

        // Логика приватности
        boolean canSeeDetails = "admin".equals(userRole) || req.getUserId() == currentUserId;

        holder.tvClient.setText(canSeeDetails ? req.getClient() : "Занято (Бронь)");
        holder.tvCar.setText(canSeeDetails ? req.getCar() : "Данные скрыты");
        holder.tvService.setText(req.getService());
        holder.tvStatus.setText(req.getStatus());
        holder.tvPrice.setText(req.getPrice() + " ₽");
        holder.tvDateTime.setText(req.getVisitDate() + " " + req.getVisitTime());

        holder.card.setCardBackgroundColor(canSeeDetails ? Color.WHITE : Color.parseColor("#F5F5F5"));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(req));
    }

    @Override
    public int getItemCount() { return list.size(); }

    // МЕТОД ДЛЯ ПОИСКА (исправляет ошибку в Activity)
    public void filterList(ArrayList<Request> filtered) {
        this.list = filtered;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvClient, tvCar, tvService, tvStatus, tvPrice, tvDateTime;
        MaterialCardView card;

        public ViewHolder(View v) {
            super(v);
            tvClient = v.findViewById(R.id.tvClient);
            tvCar = v.findViewById(R.id.tvCar);
            tvService = v.findViewById(R.id.tvService);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvDateTime = v.findViewById(R.id.tvDateTime);
            card = v.findViewById(R.id.cardRequest);
        }
    }
}