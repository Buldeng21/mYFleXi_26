package com.example.themyflexi;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TimerActivity extends AppCompatActivity {

    private Workout workoutToStart;
    private TextView timerTextView;
    private Button startStopButton;
    private Button endWorkoutButton;
    private Handler handler;
    private long startTime = 0L;
    private long timeInMilliseconds = 0L;
    private boolean isTimerRunning = false;
    private boolean isResting = false; // New flag for rest mode

    private DatabaseManager databaseManager;

    private TextView currentExerciseNameTextView;
    private TextView currentExerciseDetailsTextView;
    private Button previousButton;
    private Button nextButton;
    private int currentExerciseIndex = 0;

    // New UI and variables for the rest timer
    private TextView restTimerTextView;
    private Button skipRestButton;
    private CountDownTimer restCountDownTimer;
    private static final long REST_TIME_IN_SECONDS = 60;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        databaseManager = new DatabaseManager(this);

        timerTextView = findViewById(R.id.timer_text_view);
        startStopButton = findViewById(R.id.start_stop_button);
        endWorkoutButton = findViewById(R.id.end_workout_button);
        currentExerciseNameTextView = findViewById(R.id.current_exercise_name_text_view);
        currentExerciseDetailsTextView = findViewById(R.id.current_exercise_details_text_view);
        previousButton = findViewById(R.id.previous_button);
        nextButton = findViewById(R.id.next_button);
        restTimerTextView = findViewById(R.id.rest_timer_text_view);
        skipRestButton = findViewById(R.id.skip_rest_button);

        workoutToStart = (Workout) getIntent().getSerializableExtra("WORKOUT_TO_START");

        if (workoutToStart == null || workoutToStart.getExercises().isEmpty()) {
            Toast.makeText(this, "Workout not found or has no exercises.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        handler = new Handler();

        startStopButton.setOnClickListener(v -> {
            if (isTimerRunning) {
                handler.removeCallbacks(timerRunnable);
                startStopButton.setText("Resume");
            } else {
                if (startTime == 0L) {
                    startTime = System.currentTimeMillis();
                } else {
                    startTime = System.currentTimeMillis() - timeInMilliseconds;
                }
                handler.postDelayed(timerRunnable, 0);
                startStopButton.setText("Pause");
            }
            isTimerRunning = !isTimerRunning;
        });

        endWorkoutButton.setOnClickListener(v -> {
            if (isTimerRunning) {
                handler.removeCallbacks(timerRunnable);
                isTimerRunning = false;
            }
            if (restCountDownTimer != null) {
                restCountDownTimer.cancel();
            }
            logWorkout();
            finish();
        });

        previousButton.setOnClickListener(v -> {
            if (currentExerciseIndex > 0) {
                currentExerciseIndex--;
                updateExerciseDisplay();
            }
        });

        nextButton.setOnClickListener(v -> {
            // Check if it's the last exercise
            if (currentExerciseIndex < workoutToStart.getExercises().size() - 1) {
                startRestTimer();
            } else {
                // If it's the last exercise, just update the display to show "Workout Complete"
                updateExerciseDisplay();
            }
        });

        skipRestButton.setOnClickListener(v -> {
            if (restCountDownTimer != null) {
                restCountDownTimer.cancel();
            }
            isResting = false;
            currentExerciseIndex++;
            updateExerciseDisplay();
            setupUIMode(false);
        });

        updateExerciseDisplay();
        setupUIMode(false); // Initial setup, not in rest mode
    }

    private void startRestTimer() {
        isResting = true;
        setupUIMode(true);

        restCountDownTimer = new CountDownTimer(REST_TIME_IN_SECONDS * 1000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = millisUntilFinished / 1000;
                long minutes = secondsLeft / 60;
                long seconds = secondsLeft % 60;
                restTimerTextView.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                isResting = false;
                currentExerciseIndex++;
                updateExerciseDisplay();
                setupUIMode(false);
            }
        }.start();
    }

    private void setupUIMode(boolean isRestMode) {
        if (isRestMode) {
            timerTextView.setVisibility(View.GONE);
            startStopButton.setVisibility(View.GONE);
            restTimerTextView.setVisibility(View.VISIBLE);
            skipRestButton.setVisibility(View.VISIBLE);
            previousButton.setVisibility(View.GONE);
            nextButton.setVisibility(View.GONE);
        } else {
            timerTextView.setVisibility(View.VISIBLE);
            startStopButton.setVisibility(View.VISIBLE);
            restTimerTextView.setVisibility(View.GONE);
            skipRestButton.setVisibility(View.GONE);
            previousButton.setVisibility(View.VISIBLE);
            nextButton.setVisibility(View.VISIBLE);
        }
    }

    private void updateExerciseDisplay() {
        List<Exercise> exercises = workoutToStart.getExercises();
        if (currentExerciseIndex >= 0 && currentExerciseIndex < exercises.size()) {
            Exercise currentExercise = exercises.get(currentExerciseIndex);
            currentExerciseNameTextView.setText(currentExercise.getName());
            String details = currentExercise.getSets() + " sets x " + currentExercise.getReps() + " reps";
            currentExerciseDetailsTextView.setText(details);
        } else {
            currentExerciseNameTextView.setText("Workout Complete!");
            currentExerciseDetailsTextView.setText("");
        }

        previousButton.setEnabled(currentExerciseIndex > 0);
        nextButton.setEnabled(currentExerciseIndex < exercises.size());
    }

    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            timeInMilliseconds = System.currentTimeMillis() - startTime;
            int seconds = (int) (timeInMilliseconds / 1000);
            int minutes = seconds / 60;
            seconds = seconds % 60;
            timerTextView.setText(String.format("%02d:%02d", minutes, seconds));
            handler.postDelayed(this, 1000);
        }
    };

    private void logWorkout() {
        if (workoutToStart != null) {
            databaseManager.open();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            String currentDate = sdf.format(new Date());
            Log newLog = new Log(workoutToStart.getName(), currentDate, timeInMilliseconds);
            databaseManager.addLog(newLog);
            databaseManager.close();
            Toast.makeText(this, "Workout logged successfully!", Toast.LENGTH_SHORT).show();
        }
    }
}