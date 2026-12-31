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
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MyDeadlinesFragment extends Fragment {

    private List<DueItem> allDeadlines;
    private LinearLayout listContainer;
    private View emptyStateView;

    public MyDeadlinesFragment() {
        super(R.layout.fragment_my_deadlines);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        allDeadlines = Arrays.asList(
                new DueItem("Electricity Bill", "Due in 2 days", "$68.40", DueItem.Status.DUE_SOON, R.drawable.ic_wallet),
                new DueItem("Cloud Storage Plan", "Due in 6 days", "$9.99", DueItem.Status.UPCOMING, R.drawable.ic_calendar_due),
                new DueItem("Car Insurance Renewal", "Due in 14 days", "$112.00", DueItem.Status.UPCOMING, R.drawable.ic_calendar_due),
                new DueItem("Water Utility", "Overdue by 1 day", "$24.50", DueItem.Status.OVERDUE, R.drawable.ic_warning),
                new DueItem("Internet Service", "Paid yesterday", "$49.99", DueItem.Status.PAID, R.drawable.ic_check_circle)
        );

        listContainer = view.findViewById(R.id.container_deadlines_list);
        emptyStateView = view.findViewById(R.id.empty_deadlines);

        TextView emptyTitle = emptyStateView.findViewById(R.id.text_empty_title);
        TextView emptySubtitle = emptyStateView.findViewById(R.id.text_empty_subtitle);
        View emptyAction = emptyStateView.findViewById(R.id.btn_empty_action);
        emptyTitle.setText(R.string.deadlines_empty_filtered_title);
        emptySubtitle.setText(R.string.deadlines_empty_filtered_subtitle);
        emptyAction.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openAddDeadline();
            }
        });

        ChipGroup chipGroup = view.findViewById(R.id.chip_group_deadlines);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? R.id.chip_all : checkedIds.get(0);
            renderFilteredList(view, checkedId);
        });

        renderFilteredList(view, R.id.chip_all);
    }

    private void renderFilteredList(@NonNull View root, int filterId) {
        List<DueItem> filtered = new ArrayList<>();
        for (DueItem item : allDeadlines) {
            if (filterId == R.id.chip_all) {
                filtered.add(item);
            } else if (filterId == R.id.chip_upcoming
                    && (item.getStatus() == DueItem.Status.UPCOMING || item.getStatus() == DueItem.Status.DUE_SOON)) {
                filtered.add(item);
            } else if (filterId == R.id.chip_overdue && item.getStatus() == DueItem.Status.OVERDUE) {
                filtered.add(item);
            } else if (filterId == R.id.chip_paid && item.getStatus() == DueItem.Status.PAID) {
                filtered.add(item);
            }
        }

        listContainer.removeAllViews();
        if (filtered.isEmpty()) {
            listContainer.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
            return;
        }

        listContainer.setVisibility(View.VISIBLE);
        emptyStateView.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int spacing = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);

        for (DueItem item : filtered) {
            View card = inflater.inflate(R.layout.view_due_item_card, listContainer, false);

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
            listContainer.addView(card, params);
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
}
