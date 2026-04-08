package com.example.waterapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WaterAdapter extends RecyclerView.Adapter<WaterAdapter.ViewHolder> {
    private List<WaterIntake> intakes = new ArrayList<>();
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());
    private final SimpleDateFormat timeOnlyFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private OnDeleteClickListener deleteListener;
    private boolean showDate = true;

    public interface OnDeleteClickListener {
        void onDeleteClick(WaterIntake intake);
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    public void setShowDate(boolean showDate) {
        this.showDate = showDate;
    }

    public void setIntakes(List<WaterIntake> intakes) {
        this.intakes = intakes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WaterIntake intake = intakes.get(position);
        
        String icon = "💦";
        if (intake.amountMl >= 500) icon = "🐳";
        else if (intake.amountMl <= 150) icon = "💧";

        holder.tvIcon.setText(icon);
        
        String formattedTime = showDate ? 
                dateTimeFormat.format(new Date(intake.timestamp)) : 
                timeOnlyFormat.format(new Date(intake.timestamp));
        
        holder.tvTime.setText(formattedTime);
        holder.tvAmount.setText(intake.amountMl + " мл");

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(intake);
            }
        });
    }

    @Override
    public int getItemCount() {
        return intakes.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTime, tvAmount;
        ImageButton btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tv_icon);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}