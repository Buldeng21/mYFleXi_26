package com.example.themyflexi;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddLogDialogFragment extends DialogFragment {

    private EditText workoutNameEditText;
    private EditText dateEditText;
    private EditText durationEditText;
    private DatabaseManager databaseManager;

    public interface AddLogListener {
        void onLogAdded();
    }

    private AddLogListener listener;

    public void setAddLogListener(AddLogListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_log, null);

        workoutNameEditText = view.findViewById(R.id.manual_log_workout_name_edit_text);
        dateEditText = view.findViewById(R.id.manual_log_date_edit_text);
        durationEditText = view.findViewById(R.id.manual_log_duration_edit_text);

        databaseManager = new DatabaseManager(getContext());

        builder.setView(view)
                .setTitle("Add Manual Log")
                .setPositiveButton("Add", (dialog, id) -> {
                    String workoutName = workoutNameEditText.getText().toString().trim();
                    String dateString = dateEditText.getText().toString().trim();
                    String durationString = durationEditText.getText().toString().trim();

                    if (workoutName.isEmpty() || dateString.isEmpty() || durationString.isEmpty()) {
                        Toast.makeText(getContext(), "Please fill all fields.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        Date date = sdf.parse(dateString);
                        long durationMinutes = Long.parseLong(durationString);
                        long durationMillis = durationMinutes * 60 * 1000;

                        databaseManager.open();
                        Log newLog = new Log(workoutName, new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(date), durationMillis);
                        databaseManager.addLog(newLog);
                        databaseManager.close();

                        if (listener != null) {
                            listener.onLogAdded();
                        }
                        Toast.makeText(getContext(), "Log added successfully!", Toast.LENGTH_SHORT).show();

                    } catch (NumberFormatException | ParseException e) {
                        Toast.makeText(getContext(), "Invalid date or duration format.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, id) -> {
                    // User cancelled the dialog
                });

        return builder.create();
    }
}