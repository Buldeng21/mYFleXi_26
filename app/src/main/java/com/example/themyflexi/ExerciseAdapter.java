package com.example.themyflexi;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageButton;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private List<Exercise> exerciseList;
    private OnDeleteClickListener deleteListener;
    private OnItemClickListener itemClickListener;
    private boolean isEditMode; // New flag to control visibility

    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public interface OnItemClickListener {
        void onItemClick(Exercise exercise, int position);
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    // Modify the constructor to accept the boolean flag
    public ExerciseAdapter(List<Exercise> exerciseList, boolean isEditMode) {
        this.exerciseList = exerciseList;
        this.isEditMode = isEditMode;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exercise, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Exercise currentExercise = exerciseList.get(position);
        holder.exerciseNameTextView.setText(currentExercise.getName());
        String details = currentExercise.getSets() + " sets x " + currentExercise.getReps() + " reps";
        holder.exerciseDetailsTextView.setText(details);

        // Hide or show the delete button based on the isEditMode flag
        if (isEditMode) {
            holder.deleteButton.setVisibility(View.VISIBLE);
            holder.deleteButton.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteClick(holder.getAdapterPosition());
                }
            });
        } else {
            holder.deleteButton.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(currentExercise, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return exerciseList.size();
    }

    public void removeItem(int position) {
        exerciseList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, exerciseList.size());
    }

    public void modifyItem(int position, Exercise newExercise) {
        exerciseList.set(position, newExercise);
        notifyItemChanged(position);
    }

    public static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        public TextView exerciseNameTextView;
        public TextView exerciseDetailsTextView;
        public ImageButton deleteButton;

        public ExerciseViewHolder(View itemView) {
            super(itemView);
            exerciseNameTextView = itemView.findViewById(R.id.exercise_name_text_view);
            exerciseDetailsTextView = itemView.findViewById(R.id.exercise_details_text_view);
            deleteButton = itemView.findViewById(R.id.delete_exercise_button);
        }
    }
}