package com.example.themyflexi;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class AddExerciseDialogFragment extends DialogFragment {

    public interface AddExerciseDialogListener {
        void onExerciseAdded(Exercise exercise);
    }

    private AddExerciseDialogListener listener;
    private Exercise exerciseToEdit;

    public static AddExerciseDialogFragment newInstance(Exercise exercise) {
        AddExerciseDialogFragment dialog = new AddExerciseDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable("EXERCISE_TO_EDIT", exercise);
        dialog.setArguments(args);
        return dialog;
    }

    public void setAddExerciseDialogListener(AddExerciseDialogListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_exercise, null);

        EditText exerciseNameEditText = view.findViewById(R.id.exercise_name_edit_text);
        EditText setsEditText = view.findViewById(R.id.sets_edit_text);
        EditText repsEditText = view.findViewById(R.id.reps_edit_text);

        String positiveButtonText = "Add";
        String dialogTitle = "Add Exercise";

        if (getArguments() != null && getArguments().containsKey("EXERCISE_TO_EDIT")) {
            exerciseToEdit = (Exercise) getArguments().getSerializable("EXERCISE_TO_EDIT");
            if (exerciseToEdit != null) {
                exerciseNameEditText.setText(exerciseToEdit.getName());
                setsEditText.setText(String.valueOf(exerciseToEdit.getSets()));
                repsEditText.setText(String.valueOf(exerciseToEdit.getReps()));
                positiveButtonText = "Update";
                dialogTitle = "Edit Exercise";
            }
        }

        builder.setView(view)
                .setTitle(dialogTitle)
                .setPositiveButton(positiveButtonText, (dialog, id) -> {
                    String name = exerciseNameEditText.getText().toString();
                    int sets = Integer.parseInt(setsEditText.getText().toString());
                    int reps = Integer.parseInt(repsEditText.getText().toString());

                    Exercise resultExercise;
                    if (exerciseToEdit != null) {
                        exerciseToEdit.setName(name);
                        exerciseToEdit.setSets(sets);
                        exerciseToEdit.setReps(reps);
                        resultExercise = exerciseToEdit;
                    } else {
                        resultExercise = new Exercise(name, sets, reps);
                    }

                    if (listener != null) {
                        listener.onExerciseAdded(resultExercise);
                    }
                })
                .setNegativeButton("Cancel", (dialog, id) -> {
                    if (getDialog() != null) {
                        getDialog().cancel();
                    }
                });
        return builder.create();
    }
}