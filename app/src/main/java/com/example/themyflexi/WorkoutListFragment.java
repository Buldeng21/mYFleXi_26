package com.example.themyflexi;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class WorkoutListFragment extends Fragment {

    private RecyclerView workoutListRecyclerView;
    private WorkoutAdapter workoutAdapter;
    private List<Workout> workoutList;

    public WorkoutListFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_workout_list, container, false);

        workoutListRecyclerView = view.findViewById(R.id.workout_list_recycler_view);
        workoutListRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        workoutList = new ArrayList<>();
        workoutList.add(new Workout("Full Body Blast", createFullBodyExercises()));
        workoutList.add(new Workout("Core Strength", createCoreExercises()));
        workoutList.add(new Workout("Quick Cardio", createCardioExercises()));

        workoutAdapter = new WorkoutAdapter(workoutList);
        workoutListRecyclerView.setAdapter(workoutAdapter);

        workoutAdapter.setOnItemClickListener(new WorkoutAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Workout workout) {
                Intent intent = new Intent(getContext(), WorkoutDetailsActivity.class);
                intent.putExtra("WORKOUT_OBJECT", workout);
                startActivity(intent);
            }
        });

        return view;
    }

    private List<Exercise> createFullBodyExercises() {
        List<Exercise> exercises = new ArrayList<>();
        exercises.add(new Exercise("Push-ups", 3, 10));
        exercises.add(new Exercise("Squats", 4, 12));
        exercises.add(new Exercise("Plank", 3, 60));
        return exercises;
    }

    private List<Exercise> createCoreExercises() {
        List<Exercise> exercises = new ArrayList<>();
        exercises.add(new Exercise("Crunches", 3, 15));
        exercises.add(new Exercise("Leg Raises", 3, 15));
        exercises.add(new Exercise("Russian Twists", 3, 20));
        return exercises;
    }

    private List<Exercise> createCardioExercises() {
        List<Exercise> exercises = new ArrayList<>();
        exercises.add(new Exercise("Jumping Jacks", 2, 60));
        exercises.add(new Exercise("High Knees", 2, 60));
        exercises.add(new Exercise("Burpees", 3, 8));
        return exercises;
    }
}