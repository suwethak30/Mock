package com.duevia.app;

import android.app.Activity;
import android.app.Application;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

import com.duevia.app.reminder.DeadlineReminderReceiver;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tracks whether Duevia is in the foreground and displays in-app popup reminders
 * on the active {@link Activity} when a deadline is due while the app is open.
 */
public class DueviaApplication extends Application implements Application.ActivityLifecycleCallbacks {

    public static final String PREFS_NAME = "duevia_prefs";
    public static final String KEY_NIGHT_MODE = "key_night_mode";
    public static final String KEY_REMINDERS_ENABLED = "key_reminders_enabled";

    private static int startedActivityCount = 0;
    private static WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static final Set<Long> shownSessionReminderIds = new HashSet<>();
    private static final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void runInBackground(@NonNull Runnable task) {
        dbExecutor.execute(task);
    }

    public static void runOnMain(@NonNull Runnable task) {
        mainHandler.post(task);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int savedMode = prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(savedMode);
        DeadlineReminderReceiver.ensureNotificationChannel(this);
        registerActivityLifecycleCallbacks(this);
    }

    public static boolean isAppInForeground() {
        return startedActivityCount > 0;
    }

    public static boolean hasShownPopupInSession(long deadlineId) {
        return deadlineId > 0 && shownSessionReminderIds.contains(deadlineId);
    }

    public static void markPopupShownInSession(long deadlineId) {
        if (deadlineId > 0) {
            shownSessionReminderIds.add(deadlineId);
        }
    }

    public static boolean showForegroundReminderPopup(
            long deadlineId,
            @NonNull String title,
            @Nullable String category,
            @Nullable String dueDate,
            @Nullable String priority,
            @Nullable String description
    ) {
        Activity activity = currentActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }

        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            markPopupShownInSession(deadlineId);

            String safeCategory = TextUtils.isEmpty(category) ? activity.getString(R.string.app_name) : category;
            String safeDate = TextUtils.isEmpty(dueDate) ? "" : dueDate;
            String safePriority = TextUtils.isEmpty(priority) ? activity.getString(R.string.priority_medium) : priority;
            String extraDesc = TextUtils.isEmpty(description) ? "" : "\n\n" + description;

            String message = activity.getString(
                    R.string.popup_reminder_body,
                    safeCategory,
                    safeDate,
                    safePriority,
                    extraDesc
            );

            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                    .setIcon(R.drawable.ic_notifications)
                    .setTitle(activity.getString(R.string.popup_reminder_title, title))
                    .setMessage(message)
                    .setNegativeButton(R.string.action_dismiss, null);

            if (deadlineId > 0) {
                builder.setPositiveButton(R.string.action_view_deadline, (dialog, which) ->
                        activity.startActivity(AddDeadlineActivity.createEditIntent(activity, deadlineId)));
            }

            builder.show();
        });
        return true;
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        startedActivityCount++;
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        currentActivityRef = new WeakReference<>(activity);
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        if (currentActivityRef.get() == activity) {
            currentActivityRef.clear();
        }
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        startedActivityCount = Math.max(0, startedActivityCount - 1);
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }
}
