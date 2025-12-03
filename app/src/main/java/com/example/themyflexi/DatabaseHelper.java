package com.example.themyflexi;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "myflexi.db";
    private static final int DATABASE_VERSION = 2;

    // Table and Column names for Workouts
    public static final String TABLE_WORKOUTS = "workouts";
    public static final String COLUMN_WORKOUT_ID = "id";
    public static final String COLUMN_WORKOUT_NAME = "name";

    // Table and Column names for Exercises
    public static final String TABLE_EXERCISES = "exercises";
    public static final String COLUMN_EXERCISE_ID = "id";
    public static final String COLUMN_EXERCISE_WORKOUT_ID = "workout_id";
    public static final String COLUMN_EXERCISE_NAME = "name";
    public static final String COLUMN_EXERCISE_SETS = "sets";
    public static final String COLUMN_EXERCISE_REPS = "reps";

    // Table and Column names for Logs
    public static final String TABLE_LOGS = "logs";
    public static final String COLUMN_LOG_ID = "id";
    public static final String COLUMN_LOG_WORKOUT_NAME = "workout_name";
    public static final String COLUMN_LOG_DATE = "date";
    public static final String COLUMN_LOG_DURATION = "duration";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_WORKOUTS_TABLE = "CREATE TABLE " + TABLE_WORKOUTS + " (" +
                COLUMN_WORKOUT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_WORKOUT_NAME + " TEXT NOT NULL" +
                ");";
        db.execSQL(CREATE_WORKOUTS_TABLE);

        String CREATE_EXERCISES_TABLE = "CREATE TABLE " + TABLE_EXERCISES + " (" +
                COLUMN_EXERCISE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_EXERCISE_WORKOUT_ID + " INTEGER NOT NULL," +
                COLUMN_EXERCISE_NAME + " TEXT NOT NULL," +
                COLUMN_EXERCISE_SETS + " INTEGER," +
                COLUMN_EXERCISE_REPS + " INTEGER," +
                "FOREIGN KEY(" + COLUMN_EXERCISE_WORKOUT_ID + ") REFERENCES " + TABLE_WORKOUTS + "(" + COLUMN_WORKOUT_ID + ") ON DELETE CASCADE" +
                ");";
        db.execSQL(CREATE_EXERCISES_TABLE);

        String CREATE_LOGS_TABLE = "CREATE TABLE " + TABLE_LOGS + " (" +
                COLUMN_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_LOG_WORKOUT_NAME + " TEXT NOT NULL," +
                COLUMN_LOG_DATE + " TEXT NOT NULL," +
                COLUMN_LOG_DURATION + " INTEGER" +
                ");";
        db.execSQL(CREATE_LOGS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXERCISES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORKOUTS);
        onCreate(db);
    }
}