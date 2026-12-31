package com.duevia.app;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.duevia.app.model.GovService;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

public class ServiceDetailActivity extends AppCompatActivity {

    private static final String EXTRA_TITLE = "extra_title";
    private static final String EXTRA_CATEGORY = "extra_category";
    private static final String EXTRA_CYCLE = "extra_cycle";
    private static final String EXTRA_DESCRIPTION = "extra_description";
    private static final String EXTRA_ELIGIBILITY = "extra_eligibility";
    private static final String EXTRA_DOCUMENTS = "extra_documents";
    private static final String EXTRA_STEPS = "extra_steps";
    private static final String EXTRA_AGENCY = "extra_agency";
    private static final String EXTRA_PORTAL_URL = "extra_portal_url";
    private static final String EXTRA_ICON_RES = "extra_icon_res";

    public static Intent createIntent(@NonNull Context context, @NonNull GovService service) {
        Intent intent = new Intent(context, ServiceDetailActivity.class);
        intent.putExtra(EXTRA_TITLE, service.getTitle());
        intent.putExtra(EXTRA_CATEGORY, service.getCategoryLabel());
        intent.putExtra(EXTRA_CYCLE, service.getDueCycle());
        intent.putExtra(EXTRA_DESCRIPTION, service.getDescription());
        intent.putExtra(EXTRA_ELIGIBILITY, service.getEligibility());
        intent.putExtra(EXTRA_DOCUMENTS, service.getRequiredDocuments());
        intent.putExtra(EXTRA_STEPS, service.getApplicationSteps());
        intent.putExtra(EXTRA_AGENCY, service.getReferenceAgency());
        intent.putExtra(EXTRA_PORTAL_URL, service.getPortalUrl());
        intent.putExtra(EXTRA_ICON_RES, service.getIconResId());
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_service_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        String title = intent.getStringExtra(EXTRA_TITLE);
        String category = intent.getStringExtra(EXTRA_CATEGORY);
        String cycle = intent.getStringExtra(EXTRA_CYCLE);
        String description = intent.getStringExtra(EXTRA_DESCRIPTION);
        String eligibility = intent.getStringExtra(EXTRA_ELIGIBILITY);
        String documents = intent.getStringExtra(EXTRA_DOCUMENTS);
        String steps = intent.getStringExtra(EXTRA_STEPS);
        String agency = intent.getStringExtra(EXTRA_AGENCY);
        String portalUrl = intent.getStringExtra(EXTRA_PORTAL_URL);
        int iconRes = intent.getIntExtra(EXTRA_ICON_RES, R.drawable.ic_calendar_due);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_detail);
        toolbar.setTitle(title);
        toolbar.setSubtitle(category);
        toolbar.setNavigationOnClickListener(v -> finish());

        ImageView iconView = findViewById(R.id.image_detail_icon);
        TextView titleView = findViewById(R.id.text_detail_title);
        TextView cycleView = findViewById(R.id.text_detail_cycle);
        TextView categoryView = findViewById(R.id.text_detail_category);
        TextView descriptionView = findViewById(R.id.text_detail_description);
        TextView eligibilityView = findViewById(R.id.text_detail_eligibility);
        TextView documentsView = findViewById(R.id.text_detail_documents);
        TextView stepsView = findViewById(R.id.text_detail_steps);
        TextView agencyView = findViewById(R.id.text_detail_agency);
        TextView urlView = findViewById(R.id.text_detail_url);
        MaterialButton openButton = findViewById(R.id.btn_open_official_website);

        iconView.setImageResource(iconRes);
        titleView.setText(title);
        cycleView.setText(cycle);
        categoryView.setText(category);
        descriptionView.setText(description);
        eligibilityView.setText(eligibility);
        documentsView.setText(documents);
        stepsView.setText(steps);
        agencyView.setText(agency);
        urlView.setText(portalUrl);

        openButton.setOnClickListener(v -> {
            if (portalUrl == null || portalUrl.trim().isEmpty()) {
                Snackbar.make(v, R.string.msg_portal_unavailable, Snackbar.LENGTH_SHORT).show();
                return;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(portalUrl)));
            } catch (ActivityNotFoundException e) {
                Snackbar.make(v, R.string.msg_portal_unavailable, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
