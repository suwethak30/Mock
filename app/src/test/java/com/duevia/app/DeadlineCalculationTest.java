package com.duevia.app;

import com.duevia.app.data.DeadlineDatabaseHelper;
import com.duevia.app.model.DeadlineRecord;
import com.duevia.app.model.GovService;
import com.duevia.app.reminder.DeadlineReminderScheduler;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DeadlineCalculationTest {

    @Test
    public void resolveAutomaticStatus_handlesDueTodayOverdueUpcomingAndPaid() {
        Calendar referenceToday = Calendar.getInstance();
        referenceToday.set(2026, Calendar.DECEMBER, 31, 14, 30, 0);

        assertEquals(
                DeadlineRecord.STATUS_DUE_TODAY,
                DeadlineDatabaseHelper.resolveAutomaticStatus("Dec 31, 2026", DeadlineRecord.STATUS_UPCOMING, referenceToday)
        );
        assertEquals(
                DeadlineRecord.STATUS_OVERDUE,
                DeadlineDatabaseHelper.resolveAutomaticStatus("Dec 30, 2026", DeadlineRecord.STATUS_UPCOMING, referenceToday)
        );
        assertEquals(
                DeadlineRecord.STATUS_UPCOMING,
                DeadlineDatabaseHelper.resolveAutomaticStatus("Jan 2, 2027", DeadlineRecord.STATUS_UPCOMING, referenceToday)
        );
        assertEquals(
                DeadlineRecord.STATUS_PAID,
                DeadlineDatabaseHelper.resolveAutomaticStatus("Dec 20, 2026", DeadlineRecord.STATUS_PAID, referenceToday)
        );
    }

    @Test
    public void resolveAutomaticStatus_handlesBlankAndInvalidDates() {
        Calendar referenceToday = Calendar.getInstance();
        referenceToday.set(2026, Calendar.DECEMBER, 31, 9, 0, 0);

        assertEquals(
                DeadlineRecord.STATUS_UPCOMING,
                DeadlineDatabaseHelper.resolveAutomaticStatus("", DeadlineRecord.STATUS_UPCOMING, referenceToday)
        );
        assertEquals(
                DeadlineRecord.STATUS_UPCOMING,
                DeadlineDatabaseHelper.resolveAutomaticStatus("not-a-date", DeadlineRecord.STATUS_UPCOMING, referenceToday)
        );
        assertEquals(
                DeadlineRecord.STATUS_UPCOMING,
                DeadlineDatabaseHelper.resolveAutomaticStatus("Feb 30, 2026", DeadlineRecord.STATUS_UPCOMING, referenceToday)
        );
    }

    @Test
    public void computeTriggerTimeMillis_schedulesAtNineAmLocal() {
        long triggerMillis = DeadlineReminderScheduler.computeTriggerTimeMillis("Jan 5, 2027");
        assertTrue(triggerMillis > 0);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(triggerMillis);
        assertEquals(2027, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(5, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
    }

    @Test
    public void computeTriggerTimeMillis_returnsMinusOneForInvalidDates() {
        assertEquals(-1L, DeadlineReminderScheduler.computeTriggerTimeMillis(null));
        assertEquals(-1L, DeadlineReminderScheduler.computeTriggerTimeMillis("   "));
        assertEquals(-1L, DeadlineReminderScheduler.computeTriggerTimeMillis("Invalid Date"));
    }

    @Test
    public void computeTriggerTimeMillis_ordersConsecutiveDatesChronologically() {
        long earlier = DeadlineReminderScheduler.computeTriggerTimeMillis("Jan 5, 2027");
        long later = DeadlineReminderScheduler.computeTriggerTimeMillis("Jan 6, 2027");
        assertTrue(earlier > 0);
        assertTrue(later > earlier);
        assertEquals(24L * 60L * 60L * 1000L, later - earlier);
    }

    @Test
    public void deadlineRecordAndGovServiceModels_retainFields() {
        DeadlineRecord record = new DeadlineRecord(
                10L, "Passport Renewal", "Identity", "Renew before travel",
                "Jan 15, 2027", "High", "Bring old passport", DeadlineRecord.STATUS_UPCOMING
        );
        assertEquals(10L, record.getId());
        assertEquals("Passport Renewal", record.getTitle());
        assertEquals("Identity", record.getCategory());
        assertEquals("High", record.getPriority());

        GovService service = new GovService(
                "Income Tax", GovService.Category.TAX_FINANCE, "Tax & Finance",
                "File ITR", "Annual", "Taxpayers", "PAN", "1. Login",
                "ITD", "https://www.incometax.gov.in", 1
        );
        assertEquals("Income Tax", service.getTitle());
        assertEquals(GovService.Category.TAX_FINANCE, service.getCategory());
        assertEquals("https://www.incometax.gov.in", service.getPortalUrl());
        assertEquals(4, GovService.Category.values().length);
    }
}
