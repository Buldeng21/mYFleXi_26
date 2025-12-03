package com.example.themyflexi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private final DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public DatabaseManager(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() throws SQLException {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    //region Workout Methods
    public void addWorkout(Workout workout) {
        ContentValues workoutValues = new ContentValues();
        workoutValues.put(DatabaseHelper.COLUMN_WORKOUT_NAME, workout.getName());
        long workoutId = database.insert(DatabaseHelper.TABLE_WORKOUTS, null, workoutValues);

        if (workoutId != -1) {
            for (Exercise exercise : workout.getExercises()) {
                ContentValues exerciseValues = new ContentValues();
                exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_WORKOUT_ID, workoutId);
                exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_NAME, exercise.getName());
                exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_SETS, exercise.getSets());
                exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_REPS, exercise.getReps());
                database.insert(DatabaseHelper.TABLE_EXERCISES, null, exerciseValues);
            }
        }
    }

    public List<Workout> getAllWorkouts() {
        List<Workout> workouts = new ArrayList<>();
        Cursor workoutCursor = database.query(DatabaseHelper.TABLE_WORKOUTS, null, null, null, null, null, null);

        if (workoutCursor != null && workoutCursor.moveToFirst()) {
            do {
                long workoutId = workoutCursor.getLong(workoutCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WORKOUT_ID));
                String workoutName = workoutCursor.getString(workoutCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WORKOUT_NAME));
                List<Exercise> exercises = getExercisesForWorkout(workoutId);
                Workout workout = new Workout(workoutId, workoutName, exercises);
                workouts.add(workout);
            } while (workoutCursor.moveToNext());
        }
        if (workoutCursor != null) {
            workoutCursor.close();
        }
        return workouts;
    }

    public boolean updateWorkout(Workout workout) {
        ContentValues workoutValues = new ContentValues();
        workoutValues.put(DatabaseHelper.COLUMN_WORKOUT_NAME, workout.getName());
        int rowsAffected = database.update(DatabaseHelper.TABLE_WORKOUTS, workoutValues,
                DatabaseHelper.COLUMN_WORKOUT_ID + " = ?", new String[]{String.valueOf(workout.getId())});

        // Delete all exercises for the workout and re-add them
        database.delete(DatabaseHelper.TABLE_EXERCISES,
                DatabaseHelper.COLUMN_EXERCISE_WORKOUT_ID + " = ?", new String[]{String.valueOf(workout.getId())});
        for (Exercise exercise : workout.getExercises()) {
            addExercise(workout.getId(), exercise);
        }
        return rowsAffected > 0;
    }

    public boolean deleteWorkout(long workoutId) {
        database.delete(DatabaseHelper.TABLE_EXERCISES,
                DatabaseHelper.COLUMN_EXERCISE_WORKOUT_ID + " = ?", new String[]{String.valueOf(workoutId)});
        int rowsAffected = database.delete(DatabaseHelper.TABLE_WORKOUTS,
                DatabaseHelper.COLUMN_WORKOUT_ID + " = ?", new String[]{String.valueOf(workoutId)});
        return rowsAffected > 0;
    }
    //endregion

    //region Exercise Methods
    public long addExercise(long workoutId, Exercise exercise) {
        ContentValues exerciseValues = new ContentValues();
        exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_WORKOUT_ID, workoutId);
        exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_NAME, exercise.getName());
        exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_SETS, exercise.getSets());
        exerciseValues.put(DatabaseHelper.COLUMN_EXERCISE_REPS, exercise.getReps());
        return database.insert(DatabaseHelper.TABLE_EXERCISES, null, exerciseValues);
    }

    public List<Exercise> getExercisesForWorkout(long workoutId) {
        List<Exercise> exercises = new ArrayList<>();
        String[] selectionArgs = {String.valueOf(workoutId)};
        Cursor exerciseCursor = database.query(
                DatabaseHelper.TABLE_EXERCISES,
                null,
                DatabaseHelper.COLUMN_EXERCISE_WORKOUT_ID + " = ?",
                selectionArgs,
                null,
                null,
                null
        );

        if (exerciseCursor != null && exerciseCursor.moveToFirst()) {
            do {
                long id = exerciseCursor.getLong(exerciseCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXERCISE_ID));
                String name = exerciseCursor.getString(exerciseCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXERCISE_NAME));
                int sets = exerciseCursor.getInt(exerciseCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXERCISE_SETS));
                int reps = exerciseCursor.getInt(exerciseCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EXERCISE_REPS));
                exercises.add(new Exercise(id, name, sets, reps));
            } while (exerciseCursor.moveToNext());
        }
        if (exerciseCursor != null) {
            exerciseCursor.close();
        }
        return exercises;
    }

    public boolean updateExercise(Exercise exercise) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_EXERCISE_NAME, exercise.getName());
        values.put(DatabaseHelper.COLUMN_EXERCISE_SETS, exercise.getSets());
        values.put(DatabaseHelper.COLUMN_EXERCISE_REPS, exercise.getReps());
        int rowsAffected = database.update(DatabaseHelper.TABLE_EXERCISES, values,
                DatabaseHelper.COLUMN_EXERCISE_ID + " = ?", new String[]{String.valueOf(exercise.getId())});
        return rowsAffected > 0;
    }

    public boolean deleteExercise(long exerciseId) {
        int rowsAffected = database.delete(DatabaseHelper.TABLE_EXERCISES,
                DatabaseHelper.COLUMN_EXERCISE_ID + " = ?", new String[]{String.valueOf(exerciseId)});
        return rowsAffected > 0;
    }
    //endregion

    //region Log Methods
    public void addLog(Log log) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_LOG_WORKOUT_NAME, log.getWorkoutName());
        values.put(DatabaseHelper.COLUMN_LOG_DATE, log.getDate());
        values.put(DatabaseHelper.COLUMN_LOG_DURATION, log.getDuration());
        database.insert(DatabaseHelper.TABLE_LOGS, null, values);
    }

    public List<Log> getAllLogs() {
        List<Log> logs = new ArrayList<>();
        Cursor cursor = database.query(DatabaseHelper.TABLE_LOGS, null, null, null, null, null, DatabaseHelper.COLUMN_LOG_DATE + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long logId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_ID));
                String workoutName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_WORKOUT_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_DATE));
                long duration = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOG_DURATION));
                logs.add(new Log(logId, workoutName, date, duration));
            } while (cursor.moveToNext());
        }
        if (cursor != null) {
            cursor.close();
        }
        return logs;
    }

    public boolean deleteLog(long logId) {
        int rowsAffected = database.delete(DatabaseHelper.TABLE_LOGS,
                DatabaseHelper.COLUMN_LOG_ID + " = ?", new String[]{String.valueOf(logId)});
        return rowsAffected > 0;
    }

    //endregion
}