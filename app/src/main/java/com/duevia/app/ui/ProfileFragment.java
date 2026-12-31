package com.duevia.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.duevia.app.R;
import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class ProfileFragment extends Fragment {

    private DeadlineDatabaseHelper dbHelper;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DeadlineDatabaseHelper(requireContext());
        bindStats(view);

        view.findViewById(R.id.row_pref_reminders).setOnClickListener(v ->
                Snackbar.make(view, getString(R.string.msg_pref_selected, getString(R.string.pref_reminders)), Snackbar.LENGTH_SHORT).show());

        view.findViewById(R.id.row_pref_appearance).setOnClickListener(v ->
                Snackbar.make(view, getString(R.string.msg_pref_selected, getString(R.string.pref_appearance)), Snackbar.LENGTH_SHORT).show());

        view.findViewById(R.id.row_pref_about).setOnClickListener(v ->
                Snackbar.make(view, R.string.pref_about_desc, Snackbar.LENGTH_SHORT).show());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null && dbHelper != null) {
            bindStats(getView());
        }
    }

    private void bindStats(@NonNull View view) {
        List<DeadlineRecord> records = dbHelper.getAllDeadlines();
        int active = 0;
        int completed = 0;

        for (DeadlineRecord record : records) {
            if (DeadlineRecord.STATUS_PAID.equals(record.getStatus())) {
                completed++;
            } else {
                active++;
            }
        }

        TextView activeView = view.findViewById(R.id.text_profile_active);
        TextView completedView = view.findViewById(R.id.text_profile_completed);
        TextView alertsView = view.findViewById(R.id.text_profile_alerts);

        activeView.setText(String.valueOf(active));
        completedView.setText(String.valueOf(completed));
        alertsView.setText(String.valueOf(active));
    }
}
