package com.example.themyflexi;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class WorkoutsFragment extends Fragment {

    private RecyclerView workoutListRecyclerView;
    private FloatingActionButton addWorkoutFab;
    private DatabaseManager databaseManager;

    private ExecutorService executorService;
    private Future<?> workoutLoaderTask;
    private WorkoutAdapter workoutAdapter;
    private List<Workout> workoutList = new ArrayList<>();

    public WorkoutsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_workouts, container, false);

        workoutListRecyclerView = view.findViewById(R.id.workouts_recycler_view);
        workoutListRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        addWorkoutFab = view.findViewById(R.id.add_workout_fab);
        addWorkoutFab.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CreateWorkoutActivity.class);
            startActivity(intent);
        });

        databaseManager = new DatabaseManager(getContext());
        executorService = Executors.newSingleThreadExecutor();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadWorkouts();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (workoutLoaderTask != null) {
            workoutLoaderTask.cancel(true);
        }
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }

    private void loadWorkouts() {
        if (workoutLoaderTask != null && !workoutLoaderTask.isDone()) {
            workoutLoaderTask.cancel(true);
        }

        workoutLoaderTask = executorService.submit(() -> {
            databaseManager.open();
            List<Workout> customWorkouts = databaseManager.getAllWorkouts();
            databaseManager.close();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    workoutList.clear();
                    workoutList.addAll(getSampleWorkouts());
                    workoutList.addAll(customWorkouts);

                    if (workoutAdapter == null) {
                        workoutAdapter = new WorkoutAdapter(workoutList);
                        workoutListRecyclerView.setAdapter(workoutAdapter);
                    } else {
                        workoutAdapter.notifyDataSetChanged();
                    }

                    // Set all listeners here to ensure they are always active after loading data
                    workoutAdapter.setOnItemClickListener(workout -> {
                        Intent intent = new Intent(getActivity(), WorkoutDetailsActivity.class);
                        intent.putExtra("WORKOUT_OBJECT", workout);
                        startActivity(intent);
                    });

                    workoutAdapter.setOnLongItemClickListener((workout, position) -> {
                        showDeleteConfirmationDialog(workout, position);
                    });

                    workoutAdapter.setOnEditIconClickListener(workout -> {
                        Intent intent = new Intent(getActivity(), CreateWorkoutActivity.class);
                        intent.putExtra("WORKOUT_TO_EDIT", workout);
                        startActivity(intent);
                    });
                });
            }
        });
    }

    private List<Workout> getSampleWorkouts() {
        List<Workout> workouts = new ArrayList<>();
        return workouts;
    }

    private void showDeleteConfirmationDialog(Workout workout, int position) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Workout")
                .setMessage("Are you sure you want to delete this workout?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteWorkoutFromDatabase(workout, position);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteWorkoutFromDatabase(Workout workout, int position) {
        executorService.submit(() -> {
            databaseManager.open();
            databaseManager.deleteWorkout(workout.getId());
            databaseManager.close();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (workoutAdapter != null) {
                        workoutAdapter.removeWorkout(position);
                    }
                    Toast.makeText(getContext(), "Workout deleted!", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}