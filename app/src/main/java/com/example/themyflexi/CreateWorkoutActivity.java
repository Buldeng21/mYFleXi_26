package com.example.themyflexi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class CreateWorkoutActivity extends AppCompatActivity {

    private EditText workoutNameEditText;
    private RecyclerView exerciseListRecyclerView;
    private Button addExerciseButton;
    private Button saveWorkoutButton;

    private List<Exercise> exerciseList = new ArrayList<>();
    private ExerciseAdapter exerciseAdapter;
    private DatabaseManager databaseManager;

    private Workout workoutToEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_workout);

        workoutNameEditText = findViewById(R.id.workout_name_edit_text);
        exerciseListRecyclerView = findViewById(R.id.exercise_list_recycler_view_create);
        addExerciseButton = findViewById(R.id.add_exercise_button);
        saveWorkoutButton = findViewById(R.id.save_workout_button);

        databaseManager = new DatabaseManager(this);

        Intent intent = getIntent();
        if (intent.hasExtra("WORKOUT_TO_EDIT")) {
            workoutToEdit = (Workout) intent.getSerializableExtra("WORKOUT_TO_EDIT");
            if (workoutToEdit != null) {
                workoutNameEditText.setText(workoutToEdit.getName());
                saveWorkoutButton.setText("Update");
                exerciseList.clear();
                exerciseList.addAll(workoutToEdit.getExercises());
            }
        }

        // In CreateWorkoutActivity
        ExerciseAdapter exerciseAdapter = new ExerciseAdapter(exerciseList, true);
        exerciseListRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        exerciseListRecyclerView.setAdapter(exerciseAdapter);

        // Set the listener for deleting exercises
        exerciseAdapter.setOnDeleteClickListener(position -> {
            exerciseList.remove(position);
            exerciseAdapter.notifyItemRemoved(position);
            exerciseAdapter.notifyItemRangeChanged(position, exerciseList.size());
        });

        // Set the listener for modifying exercises
        exerciseAdapter.setOnItemClickListener((exercise, position) -> {
            // Create an instance of the dialog and pass the existing exercise
            AddExerciseDialogFragment dialog = AddExerciseDialogFragment.newInstance(exercise);

            dialog.setAddExerciseDialogListener(updatedExercise -> {
                // Update the exercise in the list with the new data
                exerciseList.set(position, updatedExercise);
                // Notify the adapter of the change at this specific position
                exerciseAdapter.notifyItemChanged(position);
            });

            dialog.show(getSupportFragmentManager(), "EditExerciseDialogFragment");
        });

        addExerciseButton.setOnClickListener(v -> {
            AddExerciseDialogFragment dialog = new AddExerciseDialogFragment();
            dialog.setAddExerciseDialogListener(exercise -> {
                exerciseList.add(exercise);
                exerciseAdapter.notifyItemInserted(exerciseList.size() - 1);
            });
            dialog.show(getSupportFragmentManager(), "AddExerciseDialogFragment");
        });

        saveWorkoutButton.setOnClickListener(v -> {
            String workoutName = workoutNameEditText.getText().toString();

            if (workoutName.isEmpty() || exerciseList.isEmpty()) {
                Toast.makeText(this, "Please enter a workout name and add at least one exercise.", Toast.LENGTH_SHORT).show();
            } else {
                databaseManager.open();
                if (workoutToEdit != null) {
                    workoutToEdit.setName(workoutName);
                    workoutToEdit.setExercises(exerciseList);
                    databaseManager.updateWorkout(workoutToEdit);
                    Toast.makeText(this, "Workout updated successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Workout newWorkout = new Workout(workoutName, exerciseList);
                    databaseManager.addWorkout(newWorkout);
                    Toast.makeText(this, "Workout saved successfully!", Toast.LENGTH_SHORT).show();
                }
                databaseManager.close();
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseManager != null) {
            databaseManager.close();
        }
    }
}