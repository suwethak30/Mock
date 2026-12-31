package com.duevia.app.ui;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.duevia.app.DueviaApplication;
import com.duevia.app.HelpAboutActivity;
import com.duevia.app.R;
import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.duevia.app.reminder.DeadlineReminderScheduler;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ProfileFragment extends Fragment {

    private static final String KEY_USER_NAME = "key_user_name";
    private static final String KEY_USER_EMAIL = "key_user_email";

    private DeadlineDatabaseHelper dbHelper;
    private SharedPreferences prefs;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DeadlineDatabaseHelper(requireContext());
        prefs = requireContext().getSharedPreferences(DueviaApplication.PREFS_NAME, Context.MODE_PRIVATE);

        bindUserDetails(view);
        bindStats(view);
        bindSettings(view);
        bindHelpfulOptions(view);
        bindAppInfo(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null && dbHelper != null) {
            bindStats(getView());
        }
    }

    private void bindUserDetails(@NonNull View view) {
        TextView nameView = view.findViewById(R.id.text_profile_name);
        TextView emailView = view.findViewById(R.id.text_profile_email);

        String savedName = prefs.getString(KEY_USER_NAME, getString(R.string.profile_name_placeholder));
        String savedEmail = prefs.getString(KEY_USER_EMAIL, getString(R.string.profile_email_placeholder));
        nameView.setText(savedName);
        emailView.setText(savedEmail);

        View.OnClickListener openEditor = v -> showEditProfileDialog(view, nameView, emailView);
        view.findViewById(R.id.btn_edit_profile).setOnClickListener(openEditor);
        view.findViewById(R.id.card_profile_user).setOnClickListener(openEditor);
    }

    private void showEditProfileDialog(
            @NonNull View root,
            @NonNull TextView nameView,
            @NonNull TextView emailView
    ) {
        int pad = getResources().getDimensionPixelSize(R.dimen.duevia_space_lg);
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad, pad, pad, 0);

        TextInputLayout nameLayout = new TextInputLayout(requireContext());
        nameLayout.setHint(getString(R.string.hint_profile_name));
        TextInputEditText nameInput = new TextInputEditText(requireContext());
        nameInput.setText(nameView.getText());
        nameLayout.addView(nameInput);

        TextInputLayout emailLayout = new TextInputLayout(requireContext());
        emailLayout.setHint(getString(R.string.hint_profile_email));
        LinearLayout.LayoutParams emailParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        emailParams.topMargin = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);
        TextInputEditText emailInput = new TextInputEditText(requireContext());
        emailInput.setText(emailView.getText());
        emailLayout.addView(emailInput);

        container.addView(nameLayout);
        container.addView(emailLayout, emailParams);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_edit_profile_title)
                .setView(container)
                .setNegativeButton(R.string.action_close, null)
                .setPositiveButton(R.string.action_edit_profile, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String newName = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
                    String newEmail = emailInput.getText() == null ? "" : emailInput.getText().toString().trim();

                    if (TextUtils.isEmpty(newName)) {
                        nameLayout.setError(getString(R.string.error_profile_name_required));
                        return;
                    }
                    nameLayout.setError(null);
                    if (TextUtils.isEmpty(newEmail)) {
                        newEmail = getString(R.string.profile_email_placeholder);
                    }

                    prefs.edit()
                            .putString(KEY_USER_NAME, newName)
                            .putString(KEY_USER_EMAIL, newEmail)
                            .apply();

                    nameView.setText(newName);
                    emailView.setText(newEmail);
                    Snackbar.make(root, R.string.msg_profile_saved, Snackbar.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));

        dialog.show();
    }

    private void bindStats(@NonNull View view) {
        DueviaApplication.runInBackground(() -> {
            List<DeadlineRecord> records = dbHelper.getAllDeadlines();
            int activeCount = 0;
            int completedCount = 0;

            for (DeadlineRecord record : records) {
                if (DeadlineRecord.STATUS_PAID.equals(record.getStatus())) {
                    completedCount++;
                } else {
                    activeCount++;
                }
            }

            final int active = activeCount;
            final int completed = completedCount;
            DueviaApplication.runOnMain(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                TextView activeView = view.findViewById(R.id.text_profile_active);
                TextView completedView = view.findViewById(R.id.text_profile_completed);
                TextView alertsView = view.findViewById(R.id.text_profile_alerts);

                activeView.setText(String.valueOf(active));
                completedView.setText(String.valueOf(completed));
                alertsView.setText(String.valueOf(active));
            });
        });
    }

    private void bindSettings(@NonNull View view) {
        MaterialSwitch reminderSwitch = view.findViewById(R.id.switch_reminders);
        boolean enabled = prefs.getBoolean(DueviaApplication.KEY_REMINDERS_ENABLED, true);
        reminderSwitch.setChecked(enabled);

        view.findViewById(R.id.row_pref_reminders).setOnClickListener(v -> reminderSwitch.toggle());

        reminderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(DueviaApplication.KEY_REMINDERS_ENABLED, isChecked).apply();
            List<DeadlineRecord> records = dbHelper.getAllDeadlines();
            if (isChecked) {
                DeadlineReminderScheduler.scheduleAllActive(requireContext(), records);
                Snackbar.make(view, R.string.msg_reminders_enabled, Snackbar.LENGTH_SHORT).show();
            } else {
                for (DeadlineRecord record : records) {
                    DeadlineReminderScheduler.cancelReminder(requireContext(), record.getId());
                }
                Snackbar.make(view, R.string.msg_reminders_disabled, Snackbar.LENGTH_SHORT).show();
            }
        });

        TextView appearanceValueView = view.findViewById(R.id.text_appearance_value);
        updateAppearanceLabel(appearanceValueView);

        view.findViewById(R.id.row_pref_appearance).setOnClickListener(v ->
                showAppearanceDialog(appearanceValueView));
    }

    private void showAppearanceDialog(@NonNull TextView appearanceValueView) {
        final String[] labels = new String[]{
                getString(R.string.pref_appearance_system),
                getString(R.string.pref_appearance_light),
                getString(R.string.pref_appearance_dark)
        };
        final int[] modes = new int[]{
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
                AppCompatDelegate.MODE_NIGHT_NO,
                AppCompatDelegate.MODE_NIGHT_YES
        };

        int currentMode = prefs.getInt(DueviaApplication.KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        int checkedIndex = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i] == currentMode) {
                checkedIndex = i;
                break;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pref_appearance)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    int chosenMode = modes[which];
                    prefs.edit().putInt(DueviaApplication.KEY_NIGHT_MODE, chosenMode).apply();
                    AppCompatDelegate.setDefaultNightMode(chosenMode);
                    updateAppearanceLabel(appearanceValueView);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.action_close, null)
                .show();
    }

    private void updateAppearanceLabel(@NonNull TextView labelView) {
        int currentMode = prefs.getInt(DueviaApplication.KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (currentMode == AppCompatDelegate.MODE_NIGHT_NO) {
            labelView.setText(R.string.pref_appearance_light);
        } else if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            labelView.setText(R.string.pref_appearance_dark);
        } else {
            labelView.setText(R.string.pref_appearance_system);
        }
    }

    private void bindHelpfulOptions(@NonNull View view) {
        view.findViewById(R.id.row_help_faq).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), HelpAboutActivity.class)));

        view.findViewById(R.id.row_help_share).setOnClickListener(v -> shareDeadlinesSummary());

        view.findViewById(R.id.row_help_privacy).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.help_privacy_title)
                        .setMessage(R.string.help_privacy_message)
                        .setPositiveButton(R.string.action_close, null)
                        .show());
    }

    private void shareDeadlinesSummary() {
        List<DeadlineRecord> records = dbHelper.getAllDeadlines();
        if (records.isEmpty()) {
            if (getView() != null) {
                Snackbar.make(getView(), R.string.error_no_deadlines_to_share, Snackbar.LENGTH_SHORT).show();
            }
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(getString(R.string.share_summary_header)).append("\n\n");
        for (DeadlineRecord record : records) {
            builder.append("• ")
                    .append(record.getTitle())
                    .append(" (")
                    .append(record.getDueDate())
                    .append(") - ")
                    .append(record.getStatus())
                    .append(" [")
                    .append(record.getPriority())
                    .append("]\n");
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_summary_header));
        shareIntent.putExtra(Intent.EXTRA_TEXT, builder.toString().trim());
        try {
            startActivity(Intent.createChooser(shareIntent, getString(R.string.help_share_summary)));
        } catch (ActivityNotFoundException e) {
            if (getView() != null) {
                Snackbar.make(getView(), R.string.error_no_share_app, Snackbar.LENGTH_SHORT).show();
            }
        }
    }

    private void bindAppInfo(@NonNull View view) {
        view.findViewById(R.id.row_pref_about).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), HelpAboutActivity.class)));
    }
}
