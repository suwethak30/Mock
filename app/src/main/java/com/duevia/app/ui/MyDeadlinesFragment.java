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
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class MyDeadlinesFragment extends Fragment {

    private DeadlineDatabaseHelper dbHelper;
    private LinearLayout listContainer;
    private View emptyStateView;
    private int currentFilterId = R.id.chip_all;

    public MyDeadlinesFragment() {
        super(R.layout.fragment_my_deadlines);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DeadlineDatabaseHelper(requireContext());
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
            currentFilterId = checkedIds.isEmpty() ? R.id.chip_all : checkedIds.get(0);
            renderFilteredList();
        });

        renderFilteredList();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listContainer != null) {
            renderFilteredList();
        }
    }

    private void renderFilteredList() {
        List<DeadlineRecord> allDeadlines = dbHelper.getAllDeadlines();
        List<DeadlineRecord> filtered = new ArrayList<>();

        for (DeadlineRecord record : allDeadlines) {
            String status = record.getStatus();
            if (currentFilterId == R.id.chip_all) {
                filtered.add(record);
            } else if (currentFilterId == R.id.chip_upcoming
                    && (DeadlineRecord.STATUS_UPCOMING.equals(status) || DeadlineRecord.STATUS_DUE_SOON.equals(status))) {
                filtered.add(record);
            } else if (currentFilterId == R.id.chip_overdue && DeadlineRecord.STATUS_OVERDUE.equals(status)) {
                filtered.add(record);
            } else if (currentFilterId == R.id.chip_paid && DeadlineRecord.STATUS_PAID.equals(status)) {
                filtered.add(record);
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

        for (DeadlineRecord record : filtered) {
            View card = inflater.inflate(R.layout.view_due_item_card, listContainer, false);

            ImageView iconView = card.findViewById(R.id.image_due_icon);
            TextView titleView = card.findViewById(R.id.text_due_title);
            TextView subtitleView = card.findViewById(R.id.text_due_subtitle);
            TextView amountView = card.findViewById(R.id.text_due_amount);
            TextView statusView = card.findViewById(R.id.text_due_status);

            iconView.setImageResource(resolveIcon(record.getStatus()));
            titleView.setText(record.getTitle());
            subtitleView.setText(record.getCategory() + " • " + record.getDueDate());
            amountView.setText(record.getPriority());
            applyStatusStyle(statusView, record.getStatus());

            card.setOnClickListener(v -> showRecordActions(record));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = spacing;
            listContainer.addView(card, params);
        }
    }

    private void showRecordActions(@NonNull DeadlineRecord record) {
        boolean isPaid = DeadlineRecord.STATUS_PAID.equals(record.getStatus());
        String toggleLabel = getString(isPaid ? R.string.action_mark_upcoming : R.string.action_mark_paid);

        String[] options = new String[]{
                getString(R.string.action_edit),
                toggleLabel,
                getString(R.string.action_delete)
        };

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(record.getTitle())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).openEditDeadline(record.getId());
                        }
                    } else if (which == 1) {
                        record.setStatus(isPaid ? DeadlineRecord.STATUS_UPCOMING : DeadlineRecord.STATUS_PAID);
                        dbHelper.updateDeadline(record);
                        renderFilteredList();
                        if (getView() != null) {
                            Snackbar.make(getView(), getString(R.string.msg_deadline_updated, record.getTitle()), Snackbar.LENGTH_SHORT).show();
                        }
                    } else if (which == 2) {
                        confirmDelete(record);
                    }
                })
                .show();
    }

    private void confirmDelete(@NonNull DeadlineRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_message, record.getTitle()))
                .setNegativeButton(R.string.action_close, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    dbHelper.deleteDeadline(record.getId());
                    renderFilteredList();
                    if (getView() != null) {
                        Snackbar.make(getView(), getString(R.string.msg_deadline_deleted, record.getTitle()), Snackbar.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private int resolveIcon(String status) {
        if (DeadlineRecord.STATUS_PAID.equals(status)) {
            return R.drawable.ic_check_circle;
        } else if (DeadlineRecord.STATUS_OVERDUE.equals(status)) {
            return R.drawable.ic_warning;
        }
        return R.drawable.ic_calendar_due;
    }

    private void applyStatusStyle(@NonNull TextView statusView, String status) {
        int textRes;
        int textColorRes;
        int bgColorRes;

        if (DeadlineRecord.STATUS_DUE_SOON.equals(status)) {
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
        statusView.setTextColor(ContextCompat.getColor(requireContext(), textColorRes));
        statusView.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bgColorRes))
        );
    }
}
