package com.duevia.app;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.duevia.app.reminder.DeadlineReminderScheduler;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DueviaDatabaseAndNavTest {

    @Test
    public void databaseCrudAndStatusSync_persistsAcrossQueries() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DeadlineDatabaseHelper db = new DeadlineDatabaseHelper(context);

        String today = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                .format(Calendar.getInstance().getTime());

        DeadlineRecord record = new DeadlineRecord(
                0,
                "Test Verification Bill",
                "Utilities",
                "Automated test entry",
                today,
                "High",
                "Test notes",
                DeadlineRecord.STATUS_UPCOMING
        );

        long id = db.insertDeadline(record);
        assertTrue(id > 0);
        assertEquals(DeadlineRecord.STATUS_DUE_TODAY, record.getStatus());

        DeadlineRecord fetched = db.getDeadlineById(id);
        assertNotNull(fetched);
        assertEquals("Test Verification Bill", fetched.getTitle());

        fetched.setStatus(DeadlineRecord.STATUS_PAID);
        assertEquals(1, db.updateDeadline(fetched));

        List<DeadlineRecord> all = db.getAllDeadlines();
        assertTrue(all.size() >= 1);

        DeadlineReminderScheduler.scheduleReminder(context, fetched);
        DeadlineReminderScheduler.cancelReminder(context, id);

        assertEquals(1, db.deleteDeadline(id));
        assertNull(db.getDeadlineById(id));
    }
}
