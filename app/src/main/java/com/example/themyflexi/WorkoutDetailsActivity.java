package com.example.themyflexi;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WorkoutDetailsActivity extends AppCompatActivity {

    private TextView workoutTitleTextView;
    private RecyclerView exerciseListRecyclerView;
    private Button logWorkoutButton;
    private DatabaseManager databaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_details);

        databaseManager = new DatabaseManager(this);

        workoutTitleTextView = findViewById(R.id.workout_details_title_text_view);
        exerciseListRecyclerView = findViewById(R.id.exercise_list_recycler_view);

        Workout selectedWorkout = (Workout) getIntent().getSerializableExtra("WORKOUT_OBJECT");

        if (selectedWorkout != null) {
            workoutTitleTextView.setText(selectedWorkout.getName());
            exerciseListRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            ExerciseAdapter exerciseAdapter = new ExerciseAdapter(selectedWorkout.getExercises(), false);
            exerciseListRecyclerView.setAdapter(exerciseAdapter);
        }

        logWorkoutButton = findViewById(R.id.log_workout_button);
        logWorkoutButton.setOnClickListener(v -> {
            if (selectedWorkout != null) {
                Intent intent = new Intent(WorkoutDetailsActivity.this, TimerActivity.class);
                intent.putExtra("WORKOUT_TO_START", selectedWorkout);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Could not start workout.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}