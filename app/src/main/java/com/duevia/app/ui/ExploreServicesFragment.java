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

import com.duevia.app.R;
import com.google.android.material.snackbar.Snackbar;

public class ExploreServicesFragment extends Fragment {

    private static final class ServiceTemplate {
        final String name;
        final String frequency;
        final String typicalAmount;
        final String tag;
        final int iconResId;

        ServiceTemplate(String name, String frequency, String typicalAmount, String tag, int iconResId) {
            this.name = name;
            this.frequency = frequency;
            this.typicalAmount = typicalAmount;
            this.tag = tag;
            this.iconResId = iconResId;
        }
    }

    public ExploreServicesFragment() {
        super(R.layout.fragment_explore_services);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout container = view.findViewById(R.id.container_popular_services);
        container.removeAllViews();

        ServiceTemplate[] templates = new ServiceTemplate[]{
                new ServiceTemplate("Electricity Utility", "Monthly bill", "~$65.00", "Utilities", R.drawable.ic_wallet),
                new ServiceTemplate("Home Broadband", "Monthly bill", "~$49.99", "Internet", R.drawable.ic_wallet),
                new ServiceTemplate("Cloud Backup Plan", "Monthly renewal", "$9.99", "Subscription", R.drawable.ic_calendar_due),
                new ServiceTemplate("Vehicle Insurance", "Annual renewal", "~$420.00", "Renewal", R.drawable.ic_check_circle)
        };

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int spacing = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);

        for (ServiceTemplate template : templates) {
            View card = inflater.inflate(R.layout.view_due_item_card, container, false);

            ImageView iconView = card.findViewById(R.id.image_due_icon);
            TextView titleView = card.findViewById(R.id.text_due_title);
            TextView subtitleView = card.findViewById(R.id.text_due_subtitle);
            TextView amountView = card.findViewById(R.id.text_due_amount);
            TextView statusView = card.findViewById(R.id.text_due_status);

            iconView.setImageResource(template.iconResId);
            titleView.setText(template.name);
            subtitleView.setText(template.frequency);
            amountView.setText(template.typicalAmount);
            statusView.setText(template.tag);
            statusView.setTextColor(ContextCompat.getColor(requireContext(), R.color.duevia_status_upcoming));
            statusView.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.duevia_status_upcoming_container))
            );

            card.setOnClickListener(v ->
                    Snackbar.make(view, getString(R.string.msg_service_selected, template.name), Snackbar.LENGTH_SHORT).show());

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = spacing;
            container.addView(card, params);
        }
    }
}
