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
import com.duevia.app.model.DueItem;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindWelcomeHeader(view);

        List<DueItem> dashboardItems = getPreviewItems();
        bindStatistics(view, dashboardItems);
        bindQuickActions(view);
        bindUpcomingDeadlines(view, dashboardItems);
    }

    private void bindWelcomeHeader(@NonNull View view) {
        TextView greetingView = view.findViewById(R.id.text_welcome_greeting);
        TextView dateView = view.findViewById(R.id.text_today_date);

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int greetingRes;
        if (hour < 12) {
            greetingRes = R.string.greeting_morning;
        } else if (hour < 17) {
            greetingRes = R.string.greeting_afternoon;
        } else {
            greetingRes = R.string.greeting_evening;
        }
        greetingView.setText(greetingRes);

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault());
        dateView.setText(dateFormat.format(Calendar.getInstance().getTime()));
    }

    private void bindStatistics(@NonNull View view, @NonNull List<DueItem> items) {
        int dueSoon = 0;
        int overdue = 0;
        int paid = 0;
        int upcomingTotal = 0;

        for (DueItem item : items) {
            switch (item.getStatus()) {
                case DUE_SOON:
                    dueSoon++;
                    upcomingTotal++;
                    break;
                case UPCOMING:
                    upcomingTotal++;
                    break;
                case OVERDUE:
                    overdue++;
                    break;
                case PAID:
                    paid++;
                    break;
            }
        }

        TextView dueCountView = view.findViewById(R.id.text_due_count);
        TextView summarySubtitleView = view.findViewById(R.id.text_summary_subtitle);
        TextView statDueSoonView = view.findViewById(R.id.text_stat_due_soon);
        TextView statOverdueView = view.findViewById(R.id.text_stat_overdue);
        TextView statPaidView = view.findViewById(R.id.text_stat_paid);

        dueCountView.setText(String.valueOf(upcomingTotal));
        summarySubtitleView.setText(getString(R.string.summary_subtitle_upcoming, upcomingTotal));
        statDueSoonView.setText(String.valueOf(dueSoon));
        statOverdueView.setText(String.valueOf(overdue));
        statPaidView.setText(String.valueOf(paid));
    }

    private void bindQuickActions(@NonNull View view) {
        BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation);

        view.findViewById(R.id.action_add_due).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openAddDeadline();
            }
        });

        view.findViewById(R.id.action_explore).setOnClickListener(v -> {
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_explore);
            }
        });

        view.findViewById(R.id.action_deadlines).setOnClickListener(v -> {
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_deadlines);
            }
        });

        view.findViewById(R.id.action_alerts).setOnClickListener(v -> {
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_notifications);
            }
        });

        View headerView = view.findViewById(R.id.header_upcoming);
        TextView sectionTitle = headerView.findViewById(R.id.text_section_title);
        TextView sectionAction = headerView.findViewById(R.id.text_section_action);
        sectionTitle.setText(R.string.section_upcoming_deadlines);
        sectionAction.setOnClickListener(v -> {
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_deadlines);
            }
        });
    }

    private void bindUpcomingDeadlines(@NonNull View root, @NonNull List<DueItem> items) {
        LinearLayout container = root.findViewById(R.id.container_upcoming_deadlines);
        container.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int spacing = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);

        for (DueItem item : items) {
            View card = inflater.inflate(R.layout.view_due_item_card, container, false);

            ImageView iconView = card.findViewById(R.id.image_due_icon);
            TextView titleView = card.findViewById(R.id.text_due_title);
            TextView subtitleView = card.findViewById(R.id.text_due_subtitle);
            TextView amountView = card.findViewById(R.id.text_due_amount);
            TextView statusView = card.findViewById(R.id.text_due_status);

            iconView.setImageResource(item.getIconResId());
            titleView.setText(item.getTitle());
            subtitleView.setText(item.getDueDateLabel());
            amountView.setText(item.getAmount());
            applyStatusStyle(statusView, item.getStatus());

            card.setOnClickListener(v ->
                    Snackbar.make(root, getString(R.string.msg_deadline_selected, item.getTitle()), Snackbar.LENGTH_SHORT).show());

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = spacing;
            container.addView(card, params);
        }
    }

    private void applyStatusStyle(@NonNull TextView statusView, @NonNull DueItem.Status status) {
        int textRes;
        int textColorRes;
        int bgColorRes;

        switch (status) {
            case DUE_SOON:
                textRes = R.string.status_due_soon;
                textColorRes = R.color.duevia_status_due_soon;
                bgColorRes = R.color.duevia_status_due_soon_container;
                break;
            case OVERDUE:
                textRes = R.string.status_overdue;
                textColorRes = R.color.duevia_status_overdue;
                bgColorRes = R.color.duevia_status_overdue_container;
                break;
            case PAID:
                textRes = R.string.status_paid;
                textColorRes = R.color.duevia_status_paid;
                bgColorRes = R.color.duevia_status_paid_container;
                break;
            case UPCOMING:
            default:
                textRes = R.string.status_upcoming;
                textColorRes = R.color.duevia_status_upcoming;
                bgColorRes = R.color.duevia_status_upcoming_container;
                break;
        }

        statusView.setText(textRes);
        statusView.setTextColor(ContextCompat.getColor(requireContext(), textColorRes));
        statusView.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bgColorRes))
        );
    }

    private List<DueItem> getPreviewItems() {
        return Arrays.asList(
                new DueItem("Electricity Bill", "Due in 2 days", "$68.40", DueItem.Status.DUE_SOON, R.drawable.ic_wallet),
                new DueItem("Cloud Storage Plan", "Due in 6 days", "$9.99", DueItem.Status.UPCOMING, R.drawable.ic_calendar_due),
                new DueItem("Internet Service", "Paid yesterday", "$49.99", DueItem.Status.PAID, R.drawable.ic_check_circle)
        );
    }
}
