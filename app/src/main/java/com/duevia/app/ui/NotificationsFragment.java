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

public class NotificationsFragment extends Fragment {

    private static final class AlertItem {
        final String title;
        final String message;
        final String timeAgo;
        final int badgeRes;
        final int textColorRes;
        final int bgColorRes;
        final int iconResId;

        AlertItem(String title, String message, String timeAgo, int badgeRes, int textColorRes, int bgColorRes, int iconResId) {
            this.title = title;
            this.message = message;
            this.timeAgo = timeAgo;
            this.badgeRes = badgeRes;
            this.textColorRes = textColorRes;
            this.bgColorRes = bgColorRes;
            this.iconResId = iconResId;
        }
    }

    public NotificationsFragment() {
        super(R.layout.fragment_notifications);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout container = view.findViewById(R.id.container_notifications);
        container.removeAllViews();

        AlertItem[] alerts = new AlertItem[]{
                new AlertItem(
                        "Electricity Bill due soon",
                        "Payment of $68.40 is due in 2 days",
                        "2h ago",
                        R.string.notif_status_new,
                        R.color.duevia_status_due_soon,
                        R.color.duevia_status_due_soon_container,
                        R.drawable.ic_warning
                ),
                new AlertItem(
                        "Cloud Storage renewal",
                        "Auto-renewal scheduled in 6 days",
                        "1d ago",
                        R.string.notif_status_info,
                        R.color.duevia_status_upcoming,
                        R.color.duevia_status_upcoming_container,
                        R.drawable.ic_calendar_due
                ),
                new AlertItem(
                        "Internet Service marked paid",
                        "Recorded $49.99 payment confirmation",
                        "Yesterday",
                        R.string.notif_status_done,
                        R.color.duevia_status_paid,
                        R.color.duevia_status_paid_container,
                        R.drawable.ic_check_circle
                )
        };

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int spacing = getResources().getDimensionPixelSize(R.dimen.duevia_space_sm);

        for (AlertItem alert : alerts) {
            View card = inflater.inflate(R.layout.view_due_item_card, container, false);

            ImageView iconView = card.findViewById(R.id.image_due_icon);
            TextView titleView = card.findViewById(R.id.text_due_title);
            TextView subtitleView = card.findViewById(R.id.text_due_subtitle);
            TextView amountView = card.findViewById(R.id.text_due_amount);
            TextView statusView = card.findViewById(R.id.text_due_status);

            iconView.setImageResource(alert.iconResId);
            titleView.setText(alert.title);
            subtitleView.setText(alert.message);
            amountView.setText(alert.timeAgo);
            statusView.setText(alert.badgeRes);
            statusView.setTextColor(ContextCompat.getColor(requireContext(), alert.textColorRes));
            statusView.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(requireContext(), alert.bgColorRes))
            );

            card.setOnClickListener(v ->
                    Snackbar.make(view, alert.title, Snackbar.LENGTH_SHORT).show());

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = spacing;
            container.addView(card, params);
        }
    }
}
