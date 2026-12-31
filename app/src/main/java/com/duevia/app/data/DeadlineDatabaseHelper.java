package com.duevia.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.duevia.app.model.DeadlineRecord;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DeadlineDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "duevia.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_DEADLINES = "deadlines";
    private static final String COL_ID = "_id";
    private static final String COL_TITLE = "title";
    private static final String COL_CATEGORY = "category";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_DUE_DATE = "due_date";
    private static final String COL_PRIORITY = "priority";
    private static final String COL_NOTES = "notes";
    private static final String COL_STATUS = "status";

    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_DEADLINES + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_TITLE + " TEXT NOT NULL, "
                    + COL_CATEGORY + " TEXT, "
                    + COL_DESCRIPTION + " TEXT, "
                    + COL_DUE_DATE + " TEXT NOT NULL, "
                    + COL_PRIORITY + " TEXT, "
                    + COL_NOTES + " TEXT, "
                    + COL_STATUS + " TEXT NOT NULL DEFAULT '" + DeadlineRecord.STATUS_UPCOMING + "'"
                    + ")";

    public DeadlineDatabaseHelper(@NonNull Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(@NonNull SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE);
        seedInitialData(db);
    }

    @Override
    public void onUpgrade(@NonNull SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEADLINES);
        onCreate(db);
    }

    private void seedInitialData(@NonNull SQLiteDatabase db) {
        insertInternal(db, new DeadlineRecord(
                0,
                "Electricity Bill",
                "Utilities",
                "Monthly household power bill payment",
                "Jan 2, 2027",
                "High",
                "Check meter reading before paying",
                DeadlineRecord.STATUS_DUE_SOON
        ));
        insertInternal(db, new DeadlineRecord(
                0,
                "Cloud Storage Plan",
                "Subscriptions",
                "Monthly 2TB backup renewal",
                "Jan 6, 2027",
                "Low",
                "Auto-debit enabled",
                DeadlineRecord.STATUS_UPCOMING
        ));
        insertInternal(db, new DeadlineRecord(
                0,
                "Water Utility",
                "Utilities",
                "Bi-monthly municipal water charge",
                "Dec 30, 2026",
                "High",
                "Pay via municipal portal",
                DeadlineRecord.STATUS_OVERDUE
        ));
        insertInternal(db, new DeadlineRecord(
                0,
                "Internet Service",
                "Utilities",
                "Home fiber broadband monthly bill",
                "Dec 29, 2026",
                "Medium",
                "Receipt saved",
                DeadlineRecord.STATUS_PAID
        ));
    }

    private long insertInternal(@NonNull SQLiteDatabase db, @NonNull DeadlineRecord record) {
        ContentValues values = toContentValues(record);
        return db.insert(TABLE_DEADLINES, null, values);
    }

    public long insertDeadline(@NonNull DeadlineRecord record) {
        record.setStatus(resolveAutomaticStatus(record.getDueDate(), record.getStatus()));
        SQLiteDatabase db = getWritableDatabase();
        long id = insertInternal(db, record);
        record.setId(id);
        return id;
    }

    @NonNull
    public List<DeadlineRecord> getAllDeadlines() {
        List<DeadlineRecord> results = new ArrayList<>();
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor cursor = db.query(
                TABLE_DEADLINES,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                DeadlineRecord record = fromCursor(cursor);
                String computedStatus = resolveAutomaticStatus(record.getDueDate(), record.getStatus());
                if (!computedStatus.equals(record.getStatus())) {
                    record.setStatus(computedStatus);
                    ContentValues statusUpdate = new ContentValues();
                    statusUpdate.put(COL_STATUS, computedStatus);
                    db.update(
                            TABLE_DEADLINES,
                            statusUpdate,
                            COL_ID + " = ?",
                            new String[]{String.valueOf(record.getId())}
                    );
                }
                results.add(record);
            }
        }
        return results;
    }

    @NonNull
    public static String resolveAutomaticStatus(@Nullable String dueDateText, @Nullable String currentStatus) {
        return resolveAutomaticStatus(dueDateText, currentStatus, Calendar.getInstance());
    }

    @NonNull
    public static String resolveAutomaticStatus(
            @Nullable String dueDateText,
            @Nullable String currentStatus,
            @NonNull Calendar referenceToday
    ) {
        if (DeadlineRecord.STATUS_PAID.equals(currentStatus)) {
            return DeadlineRecord.STATUS_PAID;
        }
        if (dueDateText == null || dueDateText.trim().isEmpty()) {
            return DeadlineRecord.STATUS_UPCOMING;
        }
        SimpleDateFormat parser = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        parser.setLenient(false);
        try {
            Date parsed = parser.parse(dueDateText.trim());
            if (parsed == null) {
                return DeadlineRecord.STATUS_UPCOMING;
            }
            Calendar dueCal = Calendar.getInstance();
            dueCal.setTime(parsed);
            normalizeToStartOfDay(dueCal);

            Calendar todayCal = (Calendar) referenceToday.clone();
            normalizeToStartOfDay(todayCal);

            int comparison = dueCal.compareTo(todayCal);
            if (comparison < 0) {
                return DeadlineRecord.STATUS_OVERDUE;
            } else if (comparison == 0) {
                return DeadlineRecord.STATUS_DUE_TODAY;
            } else {
                return DeadlineRecord.STATUS_UPCOMING;
            }
        } catch (ParseException e) {
            return DeadlineRecord.STATUS_UPCOMING;
        }
    }

    private static void normalizeToStartOfDay(@NonNull Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    @Nullable
    public DeadlineRecord getDeadlineById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_DEADLINES,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        }
        return null;
    }

    public int updateDeadline(@NonNull DeadlineRecord record) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(
                TABLE_DEADLINES,
                toContentValues(record),
                COL_ID + " = ?",
                new String[]{String.valueOf(record.getId())}
        );
    }

    public int deleteDeadline(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_DEADLINES,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    @NonNull
    private ContentValues toContentValues(@NonNull DeadlineRecord record) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, record.getTitle());
        values.put(COL_CATEGORY, record.getCategory());
        values.put(COL_DESCRIPTION, record.getDescription());
        values.put(COL_DUE_DATE, record.getDueDate());
        values.put(COL_PRIORITY, record.getPriority());
        values.put(COL_NOTES, record.getNotes());
        values.put(COL_STATUS, record.getStatus());
        return values;
    }

    @NonNull
    private DeadlineRecord fromCursor(@NonNull Cursor cursor) {
        return new DeadlineRecord(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
        );
    }
}
