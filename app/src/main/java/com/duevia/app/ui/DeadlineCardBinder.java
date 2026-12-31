package com.duevia.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.duevia.app.R;
import com.duevia.app.model.DeadlineRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared binder for rendering {@link DeadlineRecord} cards and grouped sections
 * (Due Today, Overdue, Upcoming, Completed) into {@code view_due_item_card.xml}.
 */
final class DeadlineCardBinder {

    interface OnDeadlineClickListener {
        void onDeadlineClick(@NonNull DeadlineRecord record);
    }

    private DeadlineCardBinder() {
    }

    static void renderGroupedSections(
            @NonNull Context context,
            @NonNull LinearLayout container,
            @NonNull List<DeadlineRecord> records,
            @NonNull OnDeadlineClickListener clickListener
    ) {
        container.removeAllViews();

        List<DeadlineRecord> dueToday = new ArrayList<>();
        List<DeadlineRecord> overdue = new ArrayList<>();
        List<DeadlineRecord> upcoming = new ArrayList<>();
        List<DeadlineRecord> completed = new ArrayList<>();

        for (DeadlineRecord record : records) {
            String status = record.getStatus();
            if (DeadlineRecord.STATUS_PAID.equals(status)) {
                completed.add(record);
            } else if (DeadlineRecord.STATUS_OVERDUE.equals(status)) {
                overdue.add(record);
            } else if (DeadlineRecord.STATUS_DUE_TODAY.equals(status)) {
                dueToday.add(record);
            } else {
                upcoming.add(record);
            }
        }

        LayoutInflater inflater = LayoutInflater.from(context);
        int cardSpacing = context.getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);
        int sectionTopSpacing = context.getResources().getDimensionPixelSize(R.dimen.duevia_space_md);

        boolean hasRenderedSection = false;
        hasRenderedSection |= appendSection(
                context, inflater, container,
                context.getString(R.string.section_due_today_count, dueToday.size()),
                dueToday, cardSpacing, hasRenderedSection ? sectionTopSpacing : 0, clickListener);
        hasRenderedSection |= appendSection(
                context, inflater, container,
                context.getString(R.string.section_overdue_count, overdue.size()),
                overdue, cardSpacing, hasRenderedSection ? sectionTopSpacing : 0, clickListener);
        hasRenderedSection |= appendSection(
                context, inflater, container,
                context.getString(R.string.section_upcoming_count, upcoming.size()),
                upcoming, cardSpacing, hasRenderedSection ? sectionTopSpacing : 0, clickListener);
        appendSection(
                context, inflater, container,
                context.getString(R.string.section_completed_count, completed.size()),
                completed, cardSpacing, hasRenderedSection ? sectionTopSpacing : 0, clickListener);
    }

    private static boolean appendSection(
            @NonNull Context context,
            @NonNull LayoutInflater inflater,
            @NonNull LinearLayout container,
            @NonNull String headerTitle,
            @NonNull List<DeadlineRecord> items,
            int cardSpacing,
            int topSpacing,
            @NonNull OnDeadlineClickListener clickListener
    ) {
        if (items.isEmpty()) {
            return false;
        }

        TextView header = new TextView(context);
        header.setText(headerTitle);
        header.setTextAppearance(R.style.TextAppearance_Duevia_SectionTitle);
        header.setTextColor(ContextCompat.getColor(context, R.color.duevia_on_surface));
        ViewCompat.setAccessibilityHeading(header, true);

        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        headerParams.topMargin = topSpacing;
        headerParams.bottomMargin = cardSpacing;
        container.addView(header, headerParams);

        for (DeadlineRecord record : items) {
            View card = inflater.inflate(R.layout.view_due_item_card, container, false);
            bind(context, card, record);
            card.setOnClickListener(v -> clickListener.onDeadlineClick(record));

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.bottomMargin = cardSpacing;
            container.addView(card, cardParams);
        }
        return true;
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
