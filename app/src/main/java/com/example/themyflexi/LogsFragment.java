package com.example.themyflexi;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.app.AlertDialog;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class LogsFragment extends Fragment {

    private RecyclerView logRecyclerView;
    private TextView noLogsTextView;
    private DatabaseManager databaseManager;
    private LogAdapter logAdapter;
    private ExecutorService executorService;

    public LogsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_logs, container, false);

        logRecyclerView = view.findViewById(R.id.log_recycler_view);
        noLogsTextView = view.findViewById(R.id.no_logs_text_view);
        logRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        databaseManager = new DatabaseManager(getContext());
        executorService = Executors.newSingleThreadExecutor();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLogs();
    }

    private void loadLogs() {
        executorService.execute(() -> {
            databaseManager.open();
            List<Log> logList = databaseManager.getAllLogs();
            databaseManager.close();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (logList != null && !logList.isEmpty()) {
                        noLogsTextView.setVisibility(View.GONE);
                        logRecyclerView.setVisibility(View.VISIBLE);
                        if (logAdapter == null) {
                            logAdapter = new LogAdapter(logList);
                            // Set the long click listener here
                            logAdapter.setOnItemLongClickListener(position -> showDeleteConfirmationDialog(logList.get(position)));
                            logRecyclerView.setAdapter(logAdapter);
                        } else {
                            logAdapter.updateData(logList);
                        }
                    } else {
                        noLogsTextView.setVisibility(View.VISIBLE);
                        logRecyclerView.setVisibility(View.GONE);
                    }
                });
            }
        });
    }

    private void showDeleteConfirmationDialog(Log logToDelete) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Workout Log")
                .setMessage("Are you sure you want to delete this workout log?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteLog(logToDelete);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteLog(Log log) {
        executorService.execute(() -> {
            databaseManager.open();
            databaseManager.deleteLog(log.getId());
            databaseManager.close();
            loadLogs(); // Refresh the list
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdownNow();
    }
}