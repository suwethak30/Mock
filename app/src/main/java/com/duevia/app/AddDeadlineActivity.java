package com.duevia.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AddDeadlineActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_deadline_title";
    public static final String EXTRA_CATEGORY = "extra_deadline_category";
    public static final String EXTRA_DESCRIPTION = "extra_deadline_description";
    public static final String EXTRA_DATE = "extra_deadline_date";
    public static final String EXTRA_PRIORITY = "extra_deadline_priority";
    public static final String EXTRA_NOTES = "extra_deadline_notes";

    private TextInputLayout titleLayout;
    private TextInputLayout dateLayout;
    private TextInputEditText titleInput;
    private AutoCompleteTextView categoryDropdown;
    private TextInputEditText descriptionInput;
    private TextInputEditText dateInput;
    private ChipGroup priorityChipGroup;
    private TextInputEditText notesInput;

    private String selectedDateText = "";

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

        MaterialToolbar toolbar = findViewById(R.id.toolbar_add_deadline);
        toolbar.setNavigationOnClickListener(v -> finish());

        titleLayout = findViewById(R.id.layout_deadline_title);
        dateLayout = findViewById(R.id.layout_deadline_date);
        titleInput = findViewById(R.id.edit_deadline_title);
        categoryDropdown = findViewById(R.id.dropdown_deadline_category);
        descriptionInput = findViewById(R.id.edit_deadline_description);
        dateInput = findViewById(R.id.edit_deadline_date);
        priorityChipGroup = findViewById(R.id.chip_group_priority);
        notesInput = findViewById(R.id.edit_deadline_notes);
        MaterialButton saveButton = findViewById(R.id.btn_save_deadline);

        setupCategoryDropdown();
        setupDatePicker();
        saveButton.setOnClickListener(v -> attemptSave());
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
        } else {
            titleLayout.setError(null);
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

        Intent result = new Intent();
        result.putExtra(EXTRA_TITLE, title);
        result.putExtra(EXTRA_CATEGORY, category);
        result.putExtra(EXTRA_DESCRIPTION, description);
        result.putExtra(EXTRA_DATE, date);
        result.putExtra(EXTRA_PRIORITY, priority);
        result.putExtra(EXTRA_NOTES, notes);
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
