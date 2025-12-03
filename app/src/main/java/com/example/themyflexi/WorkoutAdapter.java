package com.example.themyflexi;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    private List<Workout> workoutList;
    private OnItemClickListener listener;
    private OnLongItemClickListener longListener;
    private OnEditIconClickListener editListener;

    public interface OnItemClickListener {
        void onItemClick(Workout workout);
    }

    public interface OnLongItemClickListener {
        void onLongItemClick(Workout workout, int position);
    }

    public interface OnEditIconClickListener {
        void onEditIconClick(Workout workout);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnLongItemClickListener(OnLongItemClickListener longListener) {
        this.longListener = longListener;
    }

    public void setOnEditIconClickListener(OnEditIconClickListener editListener) {
        this.editListener = editListener;
    }

    // This constructor is used by WorkoutListFragment
    public WorkoutAdapter(List<Workout> workoutList) {
        this.workoutList = workoutList;
    }

    // This constructor is used by WorkoutsFragment
    public WorkoutAdapter(List<Workout> workoutList, Context context) {
        this.workoutList = workoutList;
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout currentWorkout = workoutList.get(position);
        holder.workoutNameTextView.setText(currentWorkout.getName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(currentWorkout);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onLongItemClick(currentWorkout, holder.getAdapterPosition());
                return true;
            }
            return false;
        });

        holder.editIcon.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onEditIconClick(currentWorkout);
            }
        });
    }

    @Override
    public int getItemCount() {
        return workoutList.size();
    }

    static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        TextView workoutNameTextView;
        ImageView editIcon;

        public WorkoutViewHolder(View itemView) {
            super(itemView);
            workoutNameTextView = itemView.findViewById(R.id.workout_name_text_view);
            editIcon = itemView.findViewById(R.id.edit_icon);
        }
    }

    public void updateData(List<Workout> newWorkouts) {
        this.workoutList.clear();
        this.workoutList.addAll(newWorkouts);
        notifyDataSetChanged();
    }

    public void removeWorkout(int position) {
        workoutList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, getItemCount());
    }
}