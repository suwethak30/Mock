package com.duevia.app.reminder;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

import com.duevia.app.AddDeadlineActivity;
import com.duevia.app.DueviaApplication;
import com.duevia.app.MainActivity;
import com.duevia.app.R;
import com.duevia.app.data.DeadlineDatabaseHelper;

public class DeadlineReminderReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "duevia_deadlines_channel";
    public static final String EXTRA_DEADLINE_ID = "extra_reminder_deadline_id";
    public static final String EXTRA_TITLE = "extra_reminder_title";
    public static final String EXTRA_CATEGORY = "extra_reminder_category";
    public static final String EXTRA_DUE_DATE = "extra_reminder_due_date";
    public static final String EXTRA_PRIORITY = "extra_reminder_priority";
    public static final String EXTRA_DESCRIPTION = "extra_reminder_description";

    public static void ensureNotificationChannel(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) {
                return;
            }
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.reminder_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(context.getString(R.string.reminder_channel_description));
            channel.enableLights(true);
            channel.enableVibration(true);
            channel.setShowBadge(true);
            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            ensureNotificationChannel(context);
            DeadlineReminderScheduler.scheduleAllActive(
                    context,
                    new DeadlineDatabaseHelper(context).getAllDeadlines()
            );
            return;
        }

        long deadlineId = intent.getLongExtra(EXTRA_DEADLINE_ID, -1);
        String title = intent.getStringExtra(EXTRA_TITLE);
        String category = intent.getStringExtra(EXTRA_CATEGORY);
        String dueDate = intent.getStringExtra(EXTRA_DUE_DATE);
        String priority = intent.getStringExtra(EXTRA_PRIORITY);
        String description = intent.getStringExtra(EXTRA_DESCRIPTION);

        if (TextUtils.isEmpty(title)) {
            title = context.getString(R.string.app_name);
        }

        if (DueviaApplication.isAppInForeground()
                && DueviaApplication.showForegroundReminderPopup(
                        deadlineId, title, category, dueDate, priority, description)) {
            return;
        }

        ensureNotificationChannel(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        String summary = context.getString(
                R.string.reminder_notification_summary,
                TextUtils.isEmpty(category) ? context.getString(R.string.app_name) : category,
                TextUtils.isEmpty(dueDate) ? "" : dueDate,
                TextUtils.isEmpty(priority) ? context.getString(R.string.priority_medium) : priority
        );

        String bigText = TextUtils.isEmpty(description) ? summary : summary + "\n" + description;

        PendingIntent contentIntent;
        if (deadlineId > 0) {
            Intent editIntent = AddDeadlineActivity.createEditIntent(context, deadlineId);
            contentIntent = TaskStackBuilder.create(context)
                    .addNextIntentWithParentStack(editIntent)
                    .getPendingIntent(
                            (int) (deadlineId % Integer.MAX_VALUE),
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );
        } else {
            Intent mainIntent = new Intent(context, MainActivity.class);
            mainIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            contentIntent = PendingIntent.getActivity(
                    context,
                    0,
                    mainIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title)
                .setContentText(summary)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(bigText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        int notificationId = deadlineId > 0 ? (int) (deadlineId % Integer.MAX_VALUE) : (int) System.currentTimeMillis();
        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }
}
