package com.duevia.app.reminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.duevia.app.DueviaApplication;
import com.duevia.app.model.DeadlineRecord;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Schedules and cancels date-based {@link AlarmManager} reminders for {@link DeadlineRecord} items.
 */
public final class DeadlineReminderScheduler {

    private static final int REMINDER_HOUR = 9;
    private static final int REMINDER_MINUTE = 0;

    private DeadlineReminderScheduler() {
    }

    public static void scheduleAllActive(@NonNull Context context, @NonNull List<DeadlineRecord> records) {
        for (DeadlineRecord record : records) {
            scheduleReminder(context, record);
        }
    }

    /**
     * Shows an in-app popup reminder when the app is opened on a deadline's due date.
     */
    public static void showDueTodayPopupsIfNeeded(@NonNull List<DeadlineRecord> records) {
        if (!DueviaApplication.isAppInForeground()) {
            return;
        }
        String todayText = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                .format(Calendar.getInstance().getTime());

        for (DeadlineRecord record : records) {
            if (DeadlineRecord.STATUS_PAID.equals(record.getStatus())) {
                continue;
            }
            if (DueviaApplication.hasShownPopupInSession(record.getId())) {
                continue;
            }
            if (!TextUtils.isEmpty(record.getDueDate())
                    && todayText.equalsIgnoreCase(record.getDueDate().trim())) {
                DueviaApplication.showForegroundReminderPopup(
                        record.getId(),
                        record.getTitle(),
                        record.getCategory(),
                        record.getDueDate(),
                        record.getPriority(),
                        record.getDescription()
                );
            }
        }
    }

    public static void scheduleReminder(@NonNull Context context, @NonNull DeadlineRecord record) {
        if (record.getId() <= 0) {
            return;
        }
        if (DeadlineRecord.STATUS_PAID.equals(record.getStatus())) {
            cancelReminder(context, record.getId());
            return;
        }

        long triggerAtMillis = computeTriggerTimeMillis(record.getDueDate());
        if (triggerAtMillis <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = buildPendingIntent(context, record, PendingIntent.FLAG_UPDATE_CURRENT);
        if (pendingIntent == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    public static void cancelReminder(@NonNull Context context, long deadlineId) {
        if (deadlineId <= 0) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        Intent intent = new Intent(context, DeadlineReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) (deadlineId % Integer.MAX_VALUE),
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private static PendingIntent buildPendingIntent(
            @NonNull Context context,
            @NonNull DeadlineRecord record,
            int flags
    ) {
        Intent intent = new Intent(context, DeadlineReminderReceiver.class);
        intent.putExtra(DeadlineReminderReceiver.EXTRA_DEADLINE_ID, record.getId());
        intent.putExtra(DeadlineReminderReceiver.EXTRA_TITLE, record.getTitle());
        intent.putExtra(DeadlineReminderReceiver.EXTRA_CATEGORY, record.getCategory());
        intent.putExtra(DeadlineReminderReceiver.EXTRA_DUE_DATE, record.getDueDate());
        intent.putExtra(DeadlineReminderReceiver.EXTRA_PRIORITY, record.getPriority());
        intent.putExtra(DeadlineReminderReceiver.EXTRA_DESCRIPTION, record.getDescription());

        int requestCode = (int) (record.getId() % Integer.MAX_VALUE);
        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                flags | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static long computeTriggerTimeMillis(String dueDateText) {
        if (TextUtils.isEmpty(dueDateText)) {
            return -1L;
        }
        SimpleDateFormat parser = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        try {
            Date parsed = parser.parse(dueDateText.trim());
            if (parsed == null) {
                return -1L;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(parsed);
            calendar.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
            calendar.set(Calendar.MINUTE, REMINDER_MINUTE);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            return calendar.getTimeInMillis();
        } catch (ParseException e) {
            return -1L;
        }
    }
}
