
package ir.ansarweb.hesabbourse;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class JournalDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "trade_journal.db";
    private static final int DB_VERSION = 1;

    public JournalDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE journal_notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "transaction_id INTEGER NOT NULL UNIQUE," +
                "plan TEXT DEFAULT ''," +
                "target_price TEXT DEFAULT ''," +
                "stop_loss TEXT DEFAULT ''," +
                "emotion TEXT DEFAULT ''," +
                "mistake TEXT DEFAULT ''," +
                "lesson TEXT DEFAULT ''," +
                "updated_at INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // پایگاه داده ژورنال مستقل از اطلاعات حسابداری است.
    }

    public Cursor getAllNotes() {
        return getReadableDatabase().query(
                "journal_notes",
                new String[]{"transaction_id", "plan", "target_price",
                        "stop_loss", "emotion", "mistake", "lesson", "updated_at"},
                null, null, null, null, null);
    }

    public Cursor getNote(long transactionId) {
        return getReadableDatabase().query(
                "journal_notes", null, "transaction_id=?",
                new String[]{String.valueOf(transactionId)},
                null, null, null);
    }

    public long saveNote(long transactionId, String plan, String target,
                         String stop, String emotion, String mistake,
                         String lesson) {

        ContentValues values = new ContentValues();
        values.put("transaction_id", transactionId);
        values.put("plan", plan);
        values.put("target_price", target);
        values.put("stop_loss", stop);
        values.put("emotion", emotion);
        values.put("mistake", mistake);
        values.put("lesson", lesson);
        values.put("updated_at", System.currentTimeMillis());

        return getWritableDatabase().insertWithOnConflict(
                "journal_notes", null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    public boolean hasNote(long transactionId) {
        Cursor c = getNote(transactionId);
        try {
            return c.moveToFirst();
        } finally {
            c.close();
        }
    }
}
