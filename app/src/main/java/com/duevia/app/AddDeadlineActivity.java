package com.duevia.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.duevia.app.reminder.DeadlineReminderScheduler;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AddDeadlineActivity extends AppCompatActivity {

    public static final String EXTRA_DEADLINE_ID = "extra_deadline_id";
    public static final String EXTRA_TITLE = "extra_deadline_title";
    public static final String EXTRA_DATE = "extra_deadline_date";
    public static final String EXTRA_IS_EDIT = "extra_is_edit";

    private DeadlineDatabaseHelper dbHelper;
    private long editingId = -1;
    private String editingStatus = DeadlineRecord.STATUS_UPCOMING;

    private TextInputLayout titleLayout;
    private TextInputLayout categoryLayout;
    private TextInputLayout dateLayout;
    private TextInputEditText titleInput;
    private AutoCompleteTextView categoryDropdown;
    private TextInputEditText descriptionInput;
    private TextInputEditText dateInput;
    private ChipGroup priorityChipGroup;
    private TextInputEditText notesInput;

    private String selectedDateText = "";

    public static Intent createEditIntent(@NonNull Context context, long deadlineId) {
        Intent intent = new Intent(context, AddDeadlineActivity.class);
        intent.putExtra(EXTRA_DEADLINE_ID, deadlineId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_deadline);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DeadlineDatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_add_deadline);
        toolbar.setNavigationOnClickListener(v -> finish());

        titleLayout = findViewById(R.id.layout_deadline_title);
        categoryLayout = findViewById(R.id.layout_deadline_category);
        dateLayout = findViewById(R.id.layout_deadline_date);
        titleInput = findViewById(R.id.edit_deadline_title);
        categoryDropdown = findViewById(R.id.dropdown_deadline_category);
        descriptionInput = findViewById(R.id.edit_deadline_description);
        dateInput = findViewById(R.id.edit_deadline_date);
        priorityChipGroup = findViewById(R.id.chip_group_priority);
        notesInput = findViewById(R.id.edit_deadline_notes);
        MaterialButton saveButton = findViewById(R.id.btn_save_deadline);

        titleInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                titleLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        setupCategoryDropdown();
        setupDatePicker();

        editingId = getIntent().getLongExtra(EXTRA_DEADLINE_ID, -1);
        if (editingId > 0) {
            DeadlineRecord existing = dbHelper.getDeadlineById(editingId);
            if (existing != null) {
                toolbar.setTitle(R.string.title_edit_deadline);
                toolbar.setSubtitle(R.string.subtitle_edit_deadline);
                saveButton.setText(R.string.action_update_deadline);
                populateFields(existing);
            } else {
                Toast.makeText(this, R.string.error_deadline_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        saveButton.setOnClickListener(v -> attemptSave());
    }

    private void populateFields(@NonNull DeadlineRecord record) {
        titleInput.setText(record.getTitle());
        categoryDropdown.setText(record.getCategory(), false);
        descriptionInput.setText(record.getDescription());
        selectedDateText = record.getDueDate();
        dateInput.setText(selectedDateText);
        notesInput.setText(record.getNotes());
        editingStatus = record.getStatus();

        String priority = record.getPriority();
        if (getString(R.string.priority_high).equalsIgnoreCase(priority)) {
            priorityChipGroup.check(R.id.chip_priority_high);
        } else if (getString(R.string.priority_low).equalsIgnoreCase(priority)) {
            priorityChipGroup.check(R.id.chip_priority_low);
        } else {
            priorityChipGroup.check(R.id.chip_priority_medium);
        }
    }

    private void setupCategoryDropdown() {
        String[] categories = new String[]{
                getString(R.string.filter_gov_tax),
                getString(R.string.filter_gov_identity),
                getString(R.string.filter_gov_transport),
                getString(R.string.filter_gov_utilities),
                getString(R.string.category_subscriptions),
                "Personal"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                categories
        );
        categoryDropdown.setAdapter(adapter);
        categoryDropdown.setText(categories[0], false);
    }

    private void setupDatePicker() {
        Runnable openPicker = () -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(R.string.hint_deadline_date)
                    .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                    .build();

            picker.addOnPositiveButtonClickListener(selection -> {
                SimpleDateFormat formatter = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
                formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
                selectedDateText = formatter.format(new Date(selection));
                dateInput.setText(selectedDateText);
                dateLayout.setError(null);
            });

            picker.show(getSupportFragmentManager(), "deadline_date_picker");
        };

        dateInput.setOnClickListener(v -> openPicker.run());
        dateLayout.setEndIconOnClickListener(v -> openPicker.run());
    }

    private void attemptSave() {
        String title = getText(titleInput);
        String category = categoryDropdown.getText() == null ? "" : categoryDropdown.getText().toString().trim();
        String description = getText(descriptionInput);
        String date = selectedDateText.trim();
        String notes = getText(notesInput);
        String priority = resolveSelectedPriority();

        boolean valid = true;
        if (TextUtils.isEmpty(title)) {
            titleLayout.setError(getString(R.string.error_title_required));
            valid = false;
        } else if (title.length() < 2) {
            titleLayout.setError(getString(R.string.error_title_too_short));
            valid = false;
        } else {
            titleLayout.setError(null);
        }

        if (TextUtils.isEmpty(category)) {
            categoryLayout.setError(getString(R.string.error_category_required));
            valid = false;
        } else {
            categoryLayout.setError(null);
        }

        if (TextUtils.isEmpty(date)) {
            dateLayout.setError(getString(R.string.error_date_required));
            valid = false;
        } else {
            dateLayout.setError(null);
        }

        if (!valid) {
            return;
        }

        boolean isEdit = editingId > 0;
        String resolvedStatus = DeadlineDatabaseHelper.resolveAutomaticStatus(
                date,
                isEdit ? editingStatus : DeadlineRecord.STATUS_UPCOMING
        );
        DeadlineRecord record = new DeadlineRecord(
                isEdit ? editingId : 0,
                title,
                category,
                description,
                date,
                priority,
                notes,
                resolvedStatus
        );

        boolean saved;
        if (isEdit) {
            saved = dbHelper.updateDeadline(record) > 0;
        } else {
            saved = dbHelper.insertDeadline(record) > 0;
        }
        if (!saved) {
            Snackbar.make(findViewById(R.id.main), R.string.error_save_deadline_failed, Snackbar.LENGTH_SHORT).show();
            return;
        }
        DeadlineReminderScheduler.scheduleReminder(this, record);

        Intent result = new Intent();
        result.putExtra(EXTRA_TITLE, title);
        result.putExtra(EXTRA_DATE, date);
        result.putExtra(EXTRA_IS_EDIT, isEdit);
        setResult(RESULT_OK, result);
        finish();
    }

    private String resolveSelectedPriority() {
        int checkedId = priorityChipGroup.getCheckedChipId();
        if (checkedId == R.id.chip_priority_high) {
            return getString(R.string.priority_high);
        } else if (checkedId == R.id.chip_priority_low) {
            return getString(R.string.priority_low);
        }
        return getString(R.string.priority_medium);
    }

    private String getText(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
