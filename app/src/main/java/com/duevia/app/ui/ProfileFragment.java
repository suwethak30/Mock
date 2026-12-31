package com.duevia.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.duevia.app.R;
import com.google.android.material.snackbar.Snackbar;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView activeView = view.findViewById(R.id.text_profile_active);
        TextView completedView = view.findViewById(R.id.text_profile_completed);
        TextView alertsView = view.findViewById(R.id.text_profile_alerts);

        activeView.setText("4");
        completedView.setText("1");
        alertsView.setText("3");

        view.findViewById(R.id.row_pref_reminders).setOnClickListener(v ->
                Snackbar.make(view, getString(R.string.msg_pref_selected, getString(R.string.pref_reminders)), Snackbar.LENGTH_SHORT).show());

        view.findViewById(R.id.row_pref_appearance).setOnClickListener(v ->
                Snackbar.make(view, getString(R.string.msg_pref_selected, getString(R.string.pref_appearance)), Snackbar.LENGTH_SHORT).show());

        view.findViewById(R.id.row_pref_about).setOnClickListener(v ->
                Snackbar.make(view, R.string.pref_about_desc, Snackbar.LENGTH_SHORT).show());
    }
}
