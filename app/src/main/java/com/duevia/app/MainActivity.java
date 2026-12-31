package com.duevia.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.reminder.DeadlineReminderReceiver;
import com.duevia.app.reminder.DeadlineReminderScheduler;

import com.duevia.app.ui.ExploreServicesFragment;
import com.duevia.app.ui.HomeFragment;
import com.duevia.app.ui.MyDeadlinesFragment;
import com.duevia.app.ui.NotificationsFragment;
import com.duevia.app.ui.ProfileFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private FloatingActionButton fabAddDue;
    private BottomNavigationView bottomNavigation;
    private ImageButton btnToolbarNotifications;
    private ActivityResultLauncher<Intent> addDeadlineLauncher;
    private ActivityResultLauncher<String> notificationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        DeadlineReminderReceiver.ensureNotificationChannel(this);
        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    // Notifications are shown when permission is granted.
                }
        );
        requestNotificationPermissionIfNeeded();
        DeadlineReminderScheduler.scheduleAllActive(this, new DeadlineDatabaseHelper(this).getAllDeadlines());

        addDeadlineLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String title = result.getData().getStringExtra(AddDeadlineActivity.EXTRA_TITLE);
                        String date = result.getData().getStringExtra(AddDeadlineActivity.EXTRA_DATE);
                        boolean isEdit = result.getData().getBooleanExtra(AddDeadlineActivity.EXTRA_IS_EDIT, false);
                        String message = isEdit
                                ? getString(R.string.msg_deadline_updated, title)
                                : getString(R.string.msg_deadline_saved, title, date);
                        Snackbar.make(findViewById(R.id.fragment_container), message, Snackbar.LENGTH_LONG).show();
                    }
                }
        );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        toolbar = findViewById(R.id.toolbar);
        fabAddDue = findViewById(R.id.fab_add_due);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        btnToolbarNotifications = findViewById(R.id.btn_toolbar_notifications);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                navigateTo(new HomeFragment(), R.string.app_name, R.string.tagline, true, true);
                return true;
            } else if (itemId == R.id.nav_explore) {
                navigateTo(new ExploreServicesFragment(), R.string.title_explore, R.string.subtitle_explore, false, true);
                return true;
            } else if (itemId == R.id.nav_deadlines) {
                navigateTo(new MyDeadlinesFragment(), R.string.title_deadlines, R.string.subtitle_deadlines, true, true);
                return true;
            } else if (itemId == R.id.nav_notifications) {
                navigateTo(new NotificationsFragment(), R.string.title_notifications, R.string.subtitle_notifications, false, false);
                return true;
            } else if (itemId == R.id.nav_profile) {
                navigateTo(new ProfileFragment(), R.string.title_profile, R.string.subtitle_profile, false, true);
                return true;
            }
            return false;
        });

        bottomNavigation.setOnItemReselectedListener(item -> {
            // Keep the current tab state instead of recreating the fragment.
        });

        btnToolbarNotifications.setOnClickListener(v ->
                bottomNavigation.setSelectedItemId(R.id.nav_notifications));

        fabAddDue.setOnClickListener(v -> openAddDeadline());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNavigation.getSelectedItemId() != R.id.nav_home) {
                    bottomNavigation.setSelectedItemId(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        } else {
            syncChromeForItemId(bottomNavigation.getSelectedItemId());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        findViewById(R.id.main).post(() ->
                DeadlineReminderScheduler.showDueTodayPopupsIfNeeded(
                        this,
                        new DeadlineDatabaseHelper(this).getAllDeadlines()));
    }

    public void openAddDeadline() {
        addDeadlineLauncher.launch(new Intent(this, AddDeadlineActivity.class));
    }

    public void openEditDeadline(long deadlineId) {
        addDeadlineLauncher.launch(AddDeadlineActivity.createEditIntent(this, deadlineId));
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void navigateTo(
            Fragment fragment,
            int titleRes,
            int subtitleRes,
            boolean showFab,
            boolean showBell
    ) {
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment)
                .commit();

        toolbar.setTitle(titleRes);
        toolbar.setSubtitle(subtitleRes);
        fabAddDue.setVisibility(showFab ? View.VISIBLE : View.GONE);
        btnToolbarNotifications.setVisibility(showBell ? View.VISIBLE : View.GONE);
    }

    private void syncChromeForItemId(int itemId) {
        if (itemId == R.id.nav_explore) {
            toolbar.setTitle(R.string.title_explore);
            toolbar.setSubtitle(R.string.subtitle_explore);
            fabAddDue.setVisibility(View.GONE);
            btnToolbarNotifications.setVisibility(View.VISIBLE);
        } else if (itemId == R.id.nav_deadlines) {
            toolbar.setTitle(R.string.title_deadlines);
            toolbar.setSubtitle(R.string.subtitle_deadlines);
            fabAddDue.setVisibility(View.VISIBLE);
            btnToolbarNotifications.setVisibility(View.VISIBLE);
        } else if (itemId == R.id.nav_notifications) {
            toolbar.setTitle(R.string.title_notifications);
            toolbar.setSubtitle(R.string.subtitle_notifications);
            fabAddDue.setVisibility(View.GONE);
            btnToolbarNotifications.setVisibility(View.GONE);
        } else if (itemId == R.id.nav_profile) {
            toolbar.setTitle(R.string.title_profile);
            toolbar.setSubtitle(R.string.subtitle_profile);
            fabAddDue.setVisibility(View.GONE);
            btnToolbarNotifications.setVisibility(View.VISIBLE);
        } else {
            toolbar.setTitle(R.string.app_name);
            toolbar.setSubtitle(R.string.tagline);
            fabAddDue.setVisibility(View.VISIBLE);
            btnToolbarNotifications.setVisibility(View.VISIBLE);
        }
    }
}
