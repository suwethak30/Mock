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

import com.duevia.app.MainActivity;
import com.duevia.app.R;
import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;

import java.util.List;

public class NotificationsFragment extends Fragment {

    private DeadlineDatabaseHelper dbHelper;

    public NotificationsFragment() {
        super(R.layout.fragment_notifications);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DeadlineDatabaseHelper(requireContext());
        renderReminders(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null && dbHelper != null) {
            renderReminders(getView());
        }
    }

    private void renderReminders(@NonNull View view) {
        LinearLayout container = view.findViewById(R.id.container_notifications);
        container.removeAllViews();

        List<DeadlineRecord> records = dbHelper.getAllDeadlines();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int spacing = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);

        for (DeadlineRecord record : records) {
            View card = inflater.inflate(R.layout.view_due_item_card, container, false);

            ImageView iconView = card.findViewById(R.id.image_due_icon);
            TextView titleView = card.findViewById(R.id.text_due_title);
            TextView subtitleView = card.findViewById(R.id.text_due_subtitle);
            TextView timeView = card.findViewById(R.id.text_due_amount);
            TextView statusView = card.findViewById(R.id.text_due_status);

            boolean isPaid = DeadlineRecord.STATUS_PAID.equals(record.getStatus());
            boolean isOverdue = DeadlineRecord.STATUS_OVERDUE.equals(record.getStatus());

            iconView.setImageResource(isPaid
                    ? R.drawable.ic_check_circle
                    : (isOverdue ? R.drawable.ic_warning : R.drawable.ic_notifications));

            titleView.setText(record.getTitle());
            subtitleView.setText(isPaid
                    ? getString(R.string.status_paid)
                    : getString(R.string.reminder_notification_summary,
                    record.getCategory(), record.getDueDate(), record.getPriority()));
            timeView.setText(isPaid
                    ? record.getDueDate()
                    : getString(R.string.reminder_scheduled_label));

            int badgeRes = isPaid ? R.string.notif_status_done
                    : (isOverdue ? R.string.notif_status_new : R.string.notif_status_info);
            int textColorRes = isPaid ? R.color.duevia_status_paid
                    : (isOverdue ? R.color.duevia_status_overdue : R.color.duevia_status_upcoming);
            int bgColorRes = isPaid ? R.color.duevia_status_paid_container
                    : (isOverdue ? R.color.duevia_status_overdue_container : R.color.duevia_status_upcoming_container);

            statusView.setText(badgeRes);
            statusView.setTextColor(ContextCompat.getColor(requireContext(), textColorRes));
            statusView.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bgColorRes))
            );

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
}
