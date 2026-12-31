package com.duevia.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.duevia.app.DueviaApplication;
import com.duevia.app.MainActivity;
import com.duevia.app.R;
import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.duevia.app.reminder.DeadlineReminderScheduler;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyDeadlinesFragment extends Fragment {

    private DeadlineDatabaseHelper dbHelper;
    private LinearLayout listContainer;
    private View emptyStateView;
    private int currentStatusFilterId = R.id.chip_all;
    private int currentCategoryFilterId = R.id.chip_cat_all;
    private String searchQuery = "";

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

        TextInputEditText searchInput = view.findViewById(R.id.edit_search_deadlines);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.getDefault());
                renderFilteredList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ChipGroup statusChipGroup = view.findViewById(R.id.chip_group_deadlines);
        statusChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            currentStatusFilterId = checkedIds.isEmpty() ? R.id.chip_all : checkedIds.get(0);
            renderFilteredList();
        });

        ChipGroup categoryChipGroup = view.findViewById(R.id.chip_group_deadline_categories);
        categoryChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            currentCategoryFilterId = checkedIds.isEmpty() ? R.id.chip_cat_all : checkedIds.get(0);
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
        View root = getView();
        View progress = root == null ? null : root.findViewById(R.id.progress_deadlines_loading);
        if (progress != null) {
            progress.setVisibility(View.VISIBLE);
        }
        DueviaApplication.runInBackground(() -> {
            List<DeadlineRecord> allDeadlines = dbHelper.getAllDeadlines();
            List<DeadlineRecord> filtered = new ArrayList<>();

            for (DeadlineRecord record : allDeadlines) {
                if (!matchesStatus(record) || !matchesCategory(record) || !matchesSearch(record)) {
                    continue;
                }
                filtered.add(record);
            }

            DueviaApplication.runOnMain(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                if (progress != null) {
                    progress.setVisibility(View.GONE);
                }
                listContainer.removeAllViews();
                if (filtered.isEmpty()) {
                    listContainer.setVisibility(View.GONE);
                    emptyStateView.setVisibility(View.VISIBLE);
                    TextView emptyTitle = emptyStateView.findViewById(R.id.text_empty_title);
                    TextView emptySubtitle = emptyStateView.findViewById(R.id.text_empty_subtitle);
                    if (allDeadlines.isEmpty()) {
                        emptyTitle.setText(R.string.empty_title);
                        emptySubtitle.setText(R.string.empty_subtitle);
                    } else {
                        emptyTitle.setText(R.string.deadlines_empty_filtered_title);
                        emptySubtitle.setText(R.string.deadlines_empty_filtered_subtitle);
                    }
                    return;
                }

                listContainer.setVisibility(View.VISIBLE);
                emptyStateView.setVisibility(View.GONE);

                DeadlineCardBinder.renderGroupedSections(
                        requireContext(),
                        listContainer,
                        filtered,
                        this::showRecordActions
                );
            });
        });
    }

    private boolean matchesStatus(@NonNull DeadlineRecord record) {
        String status = record.getStatus();
        if (currentStatusFilterId == R.id.chip_all) {
            return true;
        } else if (currentStatusFilterId == R.id.chip_due_today) {
            return DeadlineRecord.STATUS_DUE_TODAY.equals(status);
        } else if (currentStatusFilterId == R.id.chip_upcoming) {
            return DeadlineRecord.STATUS_UPCOMING.equals(status)
                    || DeadlineRecord.STATUS_DUE_SOON.equals(status);
        } else if (currentStatusFilterId == R.id.chip_overdue) {
            return DeadlineRecord.STATUS_OVERDUE.equals(status);
        } else if (currentStatusFilterId == R.id.chip_paid) {
            return DeadlineRecord.STATUS_PAID.equals(status);
        }
        return true;
    }

    private boolean matchesCategory(@NonNull DeadlineRecord record) {
        if (currentCategoryFilterId == R.id.chip_cat_all) {
            return true;
        }
        String selectedCategory = resolveSelectedCategory();
        return selectedCategory != null
                && record.getCategory() != null
                && selectedCategory.equalsIgnoreCase(record.getCategory().trim());
    }

    @Nullable
    private String resolveSelectedCategory() {
        if (currentCategoryFilterId == R.id.chip_cat_tax) {
            return getString(R.string.filter_gov_tax);
        } else if (currentCategoryFilterId == R.id.chip_cat_identity) {
            return getString(R.string.filter_gov_identity);
        } else if (currentCategoryFilterId == R.id.chip_cat_transport) {
            return getString(R.string.filter_gov_transport);
        } else if (currentCategoryFilterId == R.id.chip_cat_utilities) {
            return getString(R.string.filter_gov_utilities);
        } else if (currentCategoryFilterId == R.id.chip_cat_subscriptions) {
            return getString(R.string.category_subscriptions);
        } else if (currentCategoryFilterId == R.id.chip_cat_personal) {
            return getString(R.string.category_personal);
        }
        return null;
    }

    private boolean matchesSearch(@NonNull DeadlineRecord record) {
        if (TextUtils.isEmpty(searchQuery)) {
            return true;
        }
        String haystack = (safe(record.getTitle()) + " "
                + safe(record.getCategory()) + " "
                + safe(record.getDescription()) + " "
                + safe(record.getNotes()) + " "
                + safe(record.getDueDate()))
                .toLowerCase(Locale.getDefault());
        return haystack.contains(searchQuery);
    }

    @NonNull
    private String safe(@Nullable String value) {
        return value == null ? "" : value;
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
                        String nextStatus = isPaid
                                ? DeadlineDatabaseHelper.resolveAutomaticStatus(record.getDueDate(), DeadlineRecord.STATUS_UPCOMING)
                                : DeadlineRecord.STATUS_PAID;
                        record.setStatus(nextStatus);
                        int updated = dbHelper.updateDeadline(record);
                        if (updated <= 0) {
                            if (getView() != null) {
                                Snackbar.make(getView(), R.string.error_database_action, Snackbar.LENGTH_SHORT).show();
                            }
                            return;
                        }
                        DeadlineReminderScheduler.scheduleReminder(requireContext(), record);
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
                    int deleted = dbHelper.deleteDeadline(record.getId());
                    if (deleted <= 0) {
                        if (getView() != null) {
                            Snackbar.make(getView(), R.string.error_database_action, Snackbar.LENGTH_SHORT).show();
                        }
                        return;
                    }
                    DeadlineReminderScheduler.cancelReminder(requireContext(), record.getId());
                    renderFilteredList();
                    if (getView() != null) {
                        Snackbar.make(getView(), getString(R.string.msg_deadline_deleted, record.getTitle()), Snackbar.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
