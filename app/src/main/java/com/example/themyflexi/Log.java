package com.example.themyflexi;

import java.io.Serializable;

public class Log implements Serializable {
    private long id;
    private String workoutName;
    private String date;
    private long duration;

    public Log(String workoutName, String date, long duration) {
        this.workoutName = workoutName;
        this.date = date;
        this.duration = duration;
    }

    public Log(long id, String workoutName, String date, long duration) {
        this.id = id;
        this.workoutName = workoutName;
        this.date = date;
        this.duration = duration;
    }

    public long getId() {
        return id;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public String getDate() {
        return date;
    }

    public long getDuration() {
        return duration;
    }
}