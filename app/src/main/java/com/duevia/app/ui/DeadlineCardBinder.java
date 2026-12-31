package com.duevia.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.duevia.app.R;
import com.duevia.app.model.DeadlineRecord;

/**
 * Shared binder for rendering a {@link DeadlineRecord} into {@code view_due_item_card.xml}
 * with its due date, status badge, and priority badge.
 */
final class DeadlineCardBinder {

    private DeadlineCardBinder() {
    }

    static void bind(@NonNull Context context, @NonNull View card, @NonNull DeadlineRecord record) {
        ImageView iconView = card.findViewById(R.id.image_due_icon);
        TextView titleView = card.findViewById(R.id.text_due_title);
        TextView subtitleView = card.findViewById(R.id.text_due_subtitle);
        TextView dateView = card.findViewById(R.id.text_due_amount);
        TextView statusView = card.findViewById(R.id.text_due_status);
        TextView priorityView = card.findViewById(R.id.text_due_priority);

        iconView.setImageResource(resolveIcon(record.getStatus()));
        titleView.setText(record.getTitle());

        String description = record.getDescription();
        if (!TextUtils.isEmpty(description)) {
            subtitleView.setText(record.getCategory() + " • " + description);
        } else {
            subtitleView.setText(record.getCategory());
        }

        dateView.setText(record.getDueDate());
        applyStatusStyle(context, statusView, record.getStatus());
        applyPriorityStyle(context, priorityView, record.getPriority());
    }

    private static int resolveIcon(String status) {
        if (DeadlineRecord.STATUS_PAID.equals(status)) {
            return R.drawable.ic_check_circle;
        } else if (DeadlineRecord.STATUS_OVERDUE.equals(status)) {
            return R.drawable.ic_warning;
        }
        return R.drawable.ic_calendar_due;
    }

    private static void applyStatusStyle(@NonNull Context context, @NonNull TextView statusView, String status) {
        int textRes;
        int textColorRes;
        int bgColorRes;

        if (DeadlineRecord.STATUS_DUE_TODAY.equals(status)) {
            textRes = R.string.status_due_today;
            textColorRes = R.color.duevia_status_due_soon;
            bgColorRes = R.color.duevia_status_due_soon_container;
        } else if (DeadlineRecord.STATUS_DUE_SOON.equals(status)) {
            textRes = R.string.status_due_soon;
            textColorRes = R.color.duevia_status_due_soon;
            bgColorRes = R.color.duevia_status_due_soon_container;
        } else if (DeadlineRecord.STATUS_OVERDUE.equals(status)) {
            textRes = R.string.status_overdue;
            textColorRes = R.color.duevia_status_overdue;
            bgColorRes = R.color.duevia_status_overdue_container;
        } else if (DeadlineRecord.STATUS_PAID.equals(status)) {
            textRes = R.string.status_paid;
            textColorRes = R.color.duevia_status_paid;
            bgColorRes = R.color.duevia_status_paid_container;
        } else {
            textRes = R.string.status_upcoming;
            textColorRes = R.color.duevia_status_upcoming;
            bgColorRes = R.color.duevia_status_upcoming_container;
        }

        statusView.setText(textRes);
        statusView.setTextColor(ContextCompat.getColor(context, textColorRes));
        statusView.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, bgColorRes))
        );
    }

    private static void applyPriorityStyle(@NonNull Context context, @NonNull TextView priorityView, String priority) {
        String label = TextUtils.isEmpty(priority)
                ? context.getString(R.string.priority_medium)
                : priority;

        int textColorRes;
        int bgColorRes;
        if (context.getString(R.string.priority_high).equalsIgnoreCase(label)) {
            textColorRes = R.color.duevia_status_overdue;
            bgColorRes = R.color.duevia_status_overdue_container;
        } else if (context.getString(R.string.priority_low).equalsIgnoreCase(label)) {
            textColorRes = R.color.duevia_status_paid;
            bgColorRes = R.color.duevia_status_paid_container;
        } else {
            textColorRes = R.color.duevia_status_due_soon;
            bgColorRes = R.color.duevia_status_due_soon_container;
        }

        priorityView.setVisibility(View.VISIBLE);
        priorityView.setText(context.getString(R.string.label_priority_badge, label));
        priorityView.setTextColor(ContextCompat.getColor(context, textColorRes));
        priorityView.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, bgColorRes))
        );
    }
}
