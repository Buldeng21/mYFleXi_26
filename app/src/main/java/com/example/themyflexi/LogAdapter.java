package com.example.themyflexi;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {

    private List<Log> logList;
    private OnItemLongClickListener longClickListener;

    public interface OnItemLongClickListener {
        void onItemLongClick(int position);
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    public LogAdapter(List<Log> logList) {
        this.logList = logList;
    }

    public void updateData(List<Log> newLogs) {
        this.logList.clear();
        this.logList.addAll(newLogs);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
        return new LogViewHolder(view, longClickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        Log log = logList.get(position);
        holder.workoutNameTextView.setText(log.getWorkoutName());
        holder.dateTextView.setText(log.getDate());
        long durationInSeconds = log.getDuration() / 1000;
        long minutes = durationInSeconds / 60;
        long seconds = durationInSeconds % 60;
        String formattedDuration = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        holder.durationTextView.setText(formattedDuration);
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView workoutNameTextView;
        TextView dateTextView;
        TextView durationTextView;

        LogViewHolder(View itemView, OnItemLongClickListener listener) {
            super(itemView);
            workoutNameTextView = itemView.findViewById(R.id.log_workout_name);
            dateTextView = itemView.findViewById(R.id.log_date);
            durationTextView = itemView.findViewById(R.id.log_duration);

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onItemLongClick(position);
                        return true;
                    }
                }
                return false;
            });
        }
    }
}