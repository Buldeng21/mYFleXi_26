package com.example.themyflexi;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.Locale;

public class TimerFragment extends Fragment {

    private TextView stopwatchTextView;
    private Button startButton;
    private Button pauseButton;
    private Button resetButton;

    private long startTime = 0L;
    private long timeInMilliseconds = 0L;
    private long timeSwapBuff = 0L;
    private long updatedTime = 0L;
    private boolean isStopwatchRunning = false;

    private Handler handler = new Handler();

    private Runnable updateStopwatchThread = new Runnable() {
        public void run() {
            if (isStopwatchRunning) {
                timeInMilliseconds = SystemClock.uptimeMillis() - startTime;
                updatedTime = timeSwapBuff + timeInMilliseconds;

                int seconds = (int) (updatedTime / 1000);
                int minutes = seconds / 60;
                seconds = seconds % 60;
                int hours = minutes / 60;
                minutes = minutes % 60;

                String time = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
                stopwatchTextView.setText(time);

                handler.postDelayed(this, 1000);
            }
        }
    };


    private TextView restTimeTextView;
    private Button restStartButton;
    private Button restCancelButton;
    private CountDownTimer restCountDownTimer;
    private long restTimeLeftInMillis = 30000;
    private boolean isRestTimerRunning = false;

    public TimerFragment() {

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        stopwatchTextView = view.findViewById(R.id.stopwatch_text_view);
        startButton = view.findViewById(R.id.start_button);
        pauseButton = view.findViewById(R.id.pause_button);
        resetButton = view.findViewById(R.id.reset_button);


        restTimeTextView = view.findViewById(R.id.rest_time_text_view);
        restStartButton = view.findViewById(R.id.rest_start_button);
        restCancelButton = view.findViewById(R.id.rest_cancel_button);

        startButton.setOnClickListener(v -> {
            if (!isStopwatchRunning) {
                startTime = SystemClock.uptimeMillis();
                handler.post(updateStopwatchThread);
                isStopwatchRunning = true;
            }
        });

        pauseButton.setOnClickListener(v -> {
            if (isStopwatchRunning) {
                timeSwapBuff += timeInMilliseconds;
                handler.removeCallbacks(updateStopwatchThread);
                isStopwatchRunning = false;
            }
        });

        resetButton.setOnClickListener(v -> {
            startTime = 0L;
            timeInMilliseconds = 0L;
            timeSwapBuff = 0L;
            updatedTime = 0L;
            isStopwatchRunning = false;
            stopwatchTextView.setText("00:00:00");
            handler.removeCallbacks(updateStopwatchThread);
        });


        restStartButton.setOnClickListener(v -> {
            if (!isRestTimerRunning) {
                startRestTimer();
            }
        });

        restCancelButton.setOnClickListener(v -> {
            if (isRestTimerRunning) {
                cancelRestTimer();
            }
        });

        return view;
    }

    private void startRestTimer() {
        restCountDownTimer = new CountDownTimer(restTimeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                restTimeLeftInMillis = millisUntilFinished;
                updateRestTimerText();
            }

            @Override
            public void onFinish() {
                isRestTimerRunning = false;
                restStartButton.setText("Start Rest");

            }
        }.start();

        isRestTimerRunning = true;
        restStartButton.setText("Pause Rest");
    }

    private void cancelRestTimer() {
        if (restCountDownTimer != null) {
            restCountDownTimer.cancel();
        }
        isRestTimerRunning = false;
        restTimeLeftInMillis = 30000;
        updateRestTimerText();
        restStartButton.setText("Start Rest");
    }

    private void updateRestTimerText() {
        int minutes = (int) (restTimeLeftInMillis / 1000) / 60;
        int seconds = (int) (restTimeLeftInMillis / 1000) % 60;
        String timeLeftFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        restTimeTextView.setText(timeLeftFormatted);
    }
}