package com.duevia.app.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.duevia.app.R;
import com.duevia.app.model.GovService;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ExploreServicesFragment extends Fragment {

    private List<GovService> allServices;
    private LinearLayout listContainer;
    private View emptyStateView;
    private int selectedChipId = R.id.chip_gov_all;
    private String searchQuery = "";

    public ExploreServicesFragment() {
        super(R.layout.fragment_explore_services);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        allServices = buildCatalog();
        listContainer = view.findViewById(R.id.container_gov_services);
        emptyStateView = view.findViewById(R.id.empty_explore_services);

        TextView emptyTitle = emptyStateView.findViewById(R.id.text_empty_title);
        TextView emptySubtitle = emptyStateView.findViewById(R.id.text_empty_subtitle);
        View emptyAction = emptyStateView.findViewById(R.id.btn_empty_action);
        emptyTitle.setText(R.string.explore_empty_title);
        emptySubtitle.setText(R.string.explore_empty_subtitle);
        emptyAction.setVisibility(View.GONE);

        TextInputEditText searchInput = view.findViewById(R.id.edit_search_services);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.getDefault());
                renderServices(view);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ChipGroup chipGroup = view.findViewById(R.id.chip_group_gov_categories);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            selectedChipId = checkedIds.isEmpty() ? R.id.chip_gov_all : checkedIds.get(0);
            renderServices(view);
        });

        renderServices(view);
    }

    private void renderServices(@NonNull View root) {
        List<GovService> filtered = new ArrayList<>();
        for (GovService service : allServices) {
            if (!matchesCategory(service)) {
                continue;
            }
            if (!searchQuery.isEmpty()) {
                String haystack = (service.getTitle() + " " + service.getCategoryLabel() + " "
                        + service.getDescription() + " " + service.getReferenceAgency())
                        .toLowerCase(Locale.getDefault());
                if (!haystack.contains(searchQuery)) {
                    continue;
                }
            }
            filtered.add(service);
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

        for (GovService service : filtered) {
            View card = inflater.inflate(R.layout.view_gov_service_card, listContainer, false);

            ImageView iconView = card.findViewById(R.id.image_service_icon);
            TextView titleView = card.findViewById(R.id.text_service_title);
            TextView cycleView = card.findViewById(R.id.text_service_cycle);
            TextView categoryView = card.findViewById(R.id.text_service_category);
            TextView descView = card.findViewById(R.id.text_service_description);
            TextView refView = card.findViewById(R.id.text_service_reference);

            iconView.setImageResource(service.getIconResId());
            titleView.setText(service.getTitle());
            cycleView.setText(service.getDueCycle());
            categoryView.setText(service.getCategoryLabel());
            descView.setText(service.getDescription());
            refView.setText(getString(R.string.ref_portal_label, service.getReferenceAgency()));

            card.setOnClickListener(v -> showReferenceDialog(root, service));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = spacing;
            listContainer.addView(card, params);
        }
    }

    private boolean matchesCategory(@NonNull GovService service) {
        if (selectedChipId == R.id.chip_gov_all) {
            return true;
        }
        if (selectedChipId == R.id.chip_gov_tax) {
            return service.getCategory() == GovService.Category.TAX_FINANCE;
        }
        if (selectedChipId == R.id.chip_gov_identity) {
            return service.getCategory() == GovService.Category.IDENTITY;
        }
        if (selectedChipId == R.id.chip_gov_transport) {
            return service.getCategory() == GovService.Category.TRANSPORT;
        }
        if (selectedChipId == R.id.chip_gov_utilities) {
            return service.getCategory() == GovService.Category.UTILITIES;
        }
        return true;
    }

    private void showReferenceDialog(@NonNull View root, @NonNull GovService service) {
        String details = getString(
                R.string.ref_dialog_details,
                service.getDueCycle(),
                service.getRequiredDocuments(),
                service.getReferenceAgency(),
                service.getPortalUrl()
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(service.getTitle())
                .setMessage(service.getDescription() + "\n\n" + details)
                .setNegativeButton(R.string.action_close, null)
                .setPositiveButton(R.string.action_open_portal, (dialog, which) -> openPortal(root, service.getPortalUrl()))
                .show();
    }

    private void openPortal(@NonNull View root, @NonNull String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Snackbar.make(root, R.string.msg_portal_unavailable, Snackbar.LENGTH_SHORT).show();
        }
    }

    private List<GovService> buildCatalog() {
        return Arrays.asList(
                new GovService(
                        "Income Tax Filing",
                        GovService.Category.TAX_FINANCE,
                        getString(R.string.filter_gov_tax),
                        "File annual income tax returns, claim eligible deductions, and download verified acknowledgements.",
                        "Annual • Typically due July 31",
                        "• Tax ID / PAN\n• Annual salary or income statement\n• Bank statements and deduction proofs",
                        "Income Tax Department",
                        "https://www.incometax.gov.in",
                        R.drawable.ic_wallet
                ),
                new GovService(
                        "Property Tax Payment",
                        GovService.Category.TAX_FINANCE,
                        getString(R.string.filter_gov_tax),
                        "Pay municipal property tax assessments on time to avoid late penalties and retain rebate eligibility.",
                        "Half-yearly or Annual",
                        "• Property assessment number\n• Owner identity proof\n• Previous tax receipt",
                        "Municipal Corporation Portal",
                        "https://www.india.gov.in",
                        R.drawable.ic_wallet
                ),
                new GovService(
                        "Passport Renewal",
                        GovService.Category.IDENTITY,
                        getString(R.string.filter_gov_identity),
                        "Renew your passport before expiry or update personal details through the official appointment portal.",
                        "Every 10 years • Apply 6–9 months early",
                        "• Existing passport copy\n• Proof of address\n• Government photo ID",
                        "Passport Seva Kendra",
                        "https://www.passportindia.gov.in",
                        R.drawable.ic_check_circle
                ),
                new GovService(
                        "National ID & Address Update",
                        GovService.Category.IDENTITY,
                        getString(R.string.filter_gov_identity),
                        "Keep residential address, phone number, and supporting KYC documents up to date.",
                        "As needed • Periodic KYC review",
                        "• Current ID number\n• Recent address proof\n• Registered mobile number for OTP",
                        "UIDAI Citizen Portal",
                        "https://uidai.gov.in",
                        R.drawable.ic_check_circle
                ),
                new GovService(
                        "Driver's License & Vehicle Renewal",
                        GovService.Category.TRANSPORT,
                        getString(R.string.filter_gov_transport),
                        "Renew driving licenses, check vehicle registration validity, and track emission certificates.",
                        "Varies by vehicle age & class",
                        "• Driving license / RC number\n• Valid insurance certificate\n• Pollution Under Control (PUC) certificate",
                        "Parivahan Sewa",
                        "https://parivahan.gov.in",
                        R.drawable.ic_calendar_due
                ),
                new GovService(
                        "Electricity & Water Utilities",
                        GovService.Category.UTILITIES,
                        getString(R.string.filter_gov_utilities),
                        "Track monthly or bi-monthly civic utility bills and save payment receipts for future reference.",
                        "Monthly or Bi-monthly",
                        "• Consumer / account number\n• Latest meter reading\n• Registered email or phone",
                        "State Utility Board",
                        "https://www.india.gov.in",
                        R.drawable.ic_calendar_due
                )
        );
    }
}
