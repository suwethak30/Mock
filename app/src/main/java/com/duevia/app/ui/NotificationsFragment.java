package com.duevia.app.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.duevia.app.DueviaApplication;
import com.duevia.app.MainActivity;
import com.duevia.app.R;
import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.duevia.app.reminder.DeadlineReminderScheduler;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class NotificationsFragment extends Fragment {

    private DeadlineDatabaseHelper dbHelper;
    private LinearLayout container;
    private View emptyStateView;
    private boolean showOnlyActive = true;

    public NotificationsFragment() {
        super(R.layout.fragment_notifications);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DeadlineDatabaseHelper(requireContext());
        container = view.findViewById(R.id.container_notifications);
        emptyStateView = view.findViewById(R.id.empty_notifications);

        TextView emptyTitle = emptyStateView.findViewById(R.id.text_empty_title);
        TextView emptySubtitle = emptyStateView.findViewById(R.id.text_empty_subtitle);
        View emptyAction = emptyStateView.findViewById(R.id.btn_empty_action);
        emptyTitle.setText(R.string.notifications_empty_title);
        emptySubtitle.setText(R.string.notifications_empty_subtitle);
        emptyAction.setVisibility(View.GONE);

        ChipGroup chipGroup = view.findViewById(R.id.chip_group_notifications);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? R.id.chip_notif_active : checkedIds.get(0);
            showOnlyActive = checkedId == R.id.chip_notif_active;
            renderReminders(view);
        });

        renderReminders(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null && dbHelper != null) {
            renderReminders(getView());
        }
    }

    private void renderReminders(@NonNull View root) {
        View progress = root.findViewById(R.id.progress_notifications_loading);
        if (progress != null) {
            progress.setVisibility(View.VISIBLE);
        }
        DueviaApplication.runInBackground(() -> {
            List<DeadlineRecord> allRecords = dbHelper.getAllDeadlines();
            List<DeadlineRecord> visible = new ArrayList<>();
            for (DeadlineRecord record : allRecords) {
                if (!showOnlyActive || !DeadlineRecord.STATUS_PAID.equals(record.getStatus())) {
                    visible.add(record);
                }
            }

            DueviaApplication.runOnMain(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                if (progress != null) {
                    progress.setVisibility(View.GONE);
                }
                bindNotificationCards(root, visible);
            });
        });
    }

    private void bindNotificationCards(@NonNull View root, @NonNull List<DeadlineRecord> visible) {
        container.removeAllViews();
        if (visible.isEmpty()) {
            container.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
            return;
        }

        container.setVisibility(View.VISIBLE);
        emptyStateView.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int spacing = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);

        for (DeadlineRecord record : visible) {
            View card = inflater.inflate(R.layout.view_notification_card, container, false);

            ImageView iconView = card.findViewById(R.id.image_notif_icon);
            TextView titleView = card.findViewById(R.id.text_notif_title);
            TextView metaView = card.findViewById(R.id.text_notif_meta);
            TextView scheduleView = card.findViewById(R.id.text_notif_schedule);
            TextView badgeView = card.findViewById(R.id.text_notif_badge);
            MaterialButton toggleButton = card.findViewById(R.id.btn_notif_toggle_complete);

            boolean isPaid = DeadlineRecord.STATUS_PAID.equals(record.getStatus());
            boolean isOverdue = DeadlineRecord.STATUS_OVERDUE.equals(record.getStatus());
            boolean isDueToday = DeadlineRecord.STATUS_DUE_TODAY.equals(record.getStatus());

            iconView.setImageResource(isPaid
                    ? R.drawable.ic_check_circle
                    : (isOverdue ? R.drawable.ic_warning : R.drawable.ic_notifications));

            titleView.setText(record.getTitle());
            metaView.setText(getString(
                    R.string.reminder_notification_summary,
                    record.getCategory(),
                    record.getDueDate(),
                    record.getPriority()
            ));
            scheduleView.setText(isPaid
                    ? getString(R.string.status_paid)
                    : getString(R.string.reminder_scheduled_label));

            int badgeRes;
            int textColorRes;
            int bgColorRes;
            if (isPaid) {
                badgeRes = R.string.notif_status_done;
                textColorRes = R.color.duevia_status_paid;
                bgColorRes = R.color.duevia_status_paid_container;
            } else if (isOverdue) {
                badgeRes = R.string.notif_status_new;
                textColorRes = R.color.duevia_status_overdue;
                bgColorRes = R.color.duevia_status_overdue_container;
            } else if (isDueToday) {
                badgeRes = R.string.notif_status_today;
                textColorRes = R.color.duevia_status_due_soon;
                bgColorRes = R.color.duevia_status_due_soon_container;
            } else {
                badgeRes = R.string.notif_status_info;
                textColorRes = R.color.duevia_status_upcoming;
                bgColorRes = R.color.duevia_status_upcoming_container;
            }

            badgeView.setText(badgeRes);
            badgeView.setTextColor(ContextCompat.getColor(requireContext(), textColorRes));
            badgeView.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bgColorRes))
            );

            toggleButton.setText(isPaid ? R.string.action_reopen : R.string.action_mark_completed);
            toggleButton.setOnClickListener(v -> toggleDeadlineCompletion(root, record));

            card.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).openEditDeadline(record.getId());
                }
            });

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = spacing;
            container.addView(card, params);
        }
    }

    private void toggleDeadlineCompletion(@NonNull View root, @NonNull DeadlineRecord record) {
        boolean wasPaid = DeadlineRecord.STATUS_PAID.equals(record.getStatus());
        if (wasPaid) {
            String restoredStatus = DeadlineDatabaseHelper.resolveAutomaticStatus(
                    record.getDueDate(),
                    DeadlineRecord.STATUS_UPCOMING
            );
            record.setStatus(restoredStatus);
            if (dbHelper.updateDeadline(record) <= 0) {
                Snackbar.make(root, R.string.error_database_action, Snackbar.LENGTH_SHORT).show();
                return;
            }
            DeadlineReminderScheduler.scheduleReminder(requireContext(), record);
            Snackbar.make(root, getString(R.string.msg_reopened_deadline, record.getTitle()), Snackbar.LENGTH_SHORT).show();
        } else {
            record.setStatus(DeadlineRecord.STATUS_PAID);
            if (dbHelper.updateDeadline(record) <= 0) {
                Snackbar.make(root, R.string.error_database_action, Snackbar.LENGTH_SHORT).show();
                return;
            }
            DeadlineReminderScheduler.cancelReminder(requireContext(), record.getId());
            Snackbar.make(root, getString(R.string.msg_marked_completed, record.getTitle()), Snackbar.LENGTH_SHORT).show();
        }
        renderReminders(root);
    }
}
