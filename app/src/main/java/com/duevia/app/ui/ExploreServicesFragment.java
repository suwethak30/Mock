package com.duevia.app.ui;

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
import com.duevia.app.ServiceDetailActivity;
import com.duevia.app.model.GovService;
import com.google.android.material.chip.ChipGroup;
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
                renderServices();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ChipGroup chipGroup = view.findViewById(R.id.chip_group_gov_categories);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            selectedChipId = checkedIds.isEmpty() ? R.id.chip_gov_all : checkedIds.get(0);
            renderServices();
        });

        renderServices();
    }

    private void renderServices() {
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

            card.setOnClickListener(v ->
                    startActivity(ServiceDetailActivity.createIntent(requireContext(), service)));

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

    private List<GovService> buildCatalog() {
        return Arrays.asList(
                new GovService(
                        "Income Tax Filing",
                        GovService.Category.TAX_FINANCE,
                        getString(R.string.filter_gov_tax),
                        "File annual income tax returns, claim eligible deductions, and download verified acknowledgements.",
                        "Annual • Typically due July 31",
                        "• Individuals with total income above the basic exemption limit\n• Registered businesses, freelancers, and salaried taxpayers\n• Taxpayers claiming refunds or carrying forward losses",
                        "• Tax ID / PAN\n• Annual salary or income statement\n• Bank statements and deduction proofs",
                        "1. Sign in on the Income Tax e-Filing portal.\n2. Select the relevant assessment year and ITR form.\n3. Verify pre-filled income, bank, and deduction details.\n4. Submit the return and complete e-Verification.\n5. Save the acknowledgement receipt for your records.",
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
                        "• Owners of residential, commercial, or vacant land properties\n• Leaseholders responsible for municipal assessments",
                        "• Property assessment number\n• Owner identity proof\n• Previous tax receipt",
                        "1. Open your municipal corporation property tax portal.\n2. Enter your assessment or property ID number.\n3. Review the calculated tax, rebates, and due date.\n4. Complete payment using UPI, net banking, or card.\n5. Download and archive the official payment receipt.",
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
                        "• Citizens holding an expiring, expired, or full passport\n• Applicants requiring updated personal or address details",
                        "• Existing passport copy\n• Proof of address\n• Government photo ID",
                        "1. Register or sign in on the Passport Seva portal.\n2. Complete the Re-issue of Passport application form.\n3. Pay the application fee and schedule an appointment.\n4. Visit the Passport Seva Kendra with original documents.\n5. Track dispatch status online until delivery.",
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
                        "• Enrolled residents whose address or contact details changed\n• Residents advised to refresh supporting POI/POA documents",
                        "• Current ID number\n• Recent address proof\n• Registered mobile number for OTP",
                        "1. Log in to the official UIDAI citizen portal using OTP.\n2. Choose Address Update or Document Update.\n3. Upload a clear scan of the valid supporting document.\n4. Submit the request and note the Service Request Number (SRN).\n5. Download the updated e-card once approved.",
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
                        "• Holders of valid or recently expired driving licenses\n• Registered vehicle owners approaching RC or PUC expiry",
                        "• Driving license / RC number\n• Valid insurance certificate\n• Pollution Under Control (PUC) certificate",
                        "1. Visit the Parivahan Sewa portal and choose your state.\n2. Select Driving License or Vehicle Related Services.\n3. Enter license/registration details and upload documents.\n4. Pay the renewal fee and book an RTO slot if required.\n5. Save the digital RC/DL update in your records.",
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
                        "• Residential and commercial consumers with active utility connections\n• Tenants paying utility charges under a lease agreement",
                        "• Consumer / account number\n• Latest meter reading\n• Registered email or phone",
                        "1. Visit your state electricity or water board portal.\n2. Enter your consumer or service connection number.\n3. Verify billed units, taxes, and the final due date.\n4. Pay online and keep the transaction reference.\n5. Set a recurring Duevia reminder for the next billing cycle.",
                        "State Utility Board",
                        "https://www.india.gov.in",
                        R.drawable.ic_calendar_due
                )
        );
    }
}
