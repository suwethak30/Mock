package com.duevia.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.duevia.app.MainActivity;
import com.duevia.app.R;
import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private DeadlineDatabaseHelper dbHelper;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DeadlineDatabaseHelper(requireContext());
        bindWelcomeHeader(view);
        bindQuickActions(view);
        refreshDashboard(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null && dbHelper != null) {
            refreshDashboard(getView());
        }
    }

    private void refreshDashboard(@NonNull View view) {
        List<DeadlineRecord> records = dbHelper.getAllDeadlines();
        bindStatistics(view, records);
        bindAllSavedDeadlines(view, records);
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

    private void bindStatistics(@NonNull View view, @NonNull List<DeadlineRecord> records) {
        int dueSoon = 0;
        int overdue = 0;
        int paid = 0;
        int upcomingTotal = 0;

        for (DeadlineRecord record : records) {
            String status = record.getStatus();
            if (DeadlineRecord.STATUS_DUE_SOON.equals(status)) {
                dueSoon++;
                upcomingTotal++;
            } else if (DeadlineRecord.STATUS_UPCOMING.equals(status)) {
                upcomingTotal++;
            } else if (DeadlineRecord.STATUS_OVERDUE.equals(status)) {
                overdue++;
            } else if (DeadlineRecord.STATUS_PAID.equals(status)) {
                paid++;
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

    private void bindAllSavedDeadlines(@NonNull View root, @NonNull List<DeadlineRecord> records) {
        LinearLayout container = root.findViewById(R.id.container_upcoming_deadlines);
        View emptyState = root.findViewById(R.id.empty_home_deadlines);
        container.removeAllViews();

        if (records.isEmpty()) {
            container.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
            emptyState.findViewById(R.id.btn_empty_action).setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).openAddDeadline();
                }
            });
            return;
        }

        container.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int spacing = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);

        for (DeadlineRecord record : records) {
            View card = inflater.inflate(R.layout.view_due_item_card, container, false);
            DeadlineCardBinder.bind(requireContext(), card, record);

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
