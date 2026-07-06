package com.aplikasimanajemen.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "finance_manager.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TRANSACTIONS = "transactions";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_DESCRIPTION = "description";

    private static final String CREATE_TABLE_TRANSACTIONS =
            "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TYPE + " TEXT NOT NULL, " +
                    COLUMN_AMOUNT + " REAL NOT NULL, " +
                    COLUMN_CATEGORY + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_TRANSACTIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    public boolean insertTransaction(String type, double amount, String category, String date, String description) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_AMOUNT, amount);
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_DESCRIPTION, description);

        long result = db.insert(TABLE_TRANSACTIONS, null, values);
        db.close();

        return result != -1;
    }

    public Cursor getAllTransactions() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + COLUMN_ID + " DESC",
                null
        );
    }

    public double getTotalIncome() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COLUMN_TYPE + " = ?",
                new String[]{"income"}
        );

        double total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }

        cursor.close();
        db.close();

        return total;
    }

    public double getTotalExpense() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COLUMN_TYPE + " = ?",
                new String[]{"expense"}
        );

        double total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }

        cursor.close();
        db.close();

        return total;
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    public boolean deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_TRANSACTIONS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result > 0;
    }
    public boolean updateTransaction(int id, String type, double amount, String category, String date, String description) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_AMOUNT, amount);
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_DESCRIPTION, description);

        int result = db.update(
                TABLE_TRANSACTIONS,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result > 0;
    }
    public double getMonthlyIncome(String month) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COLUMN_TYPE + " = ? AND " + COLUMN_DATE + " LIKE ?",
                new String[]{"income", month + "%"}
        );

        double total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }

        cursor.close();
        db.close();

        return total;
    }
    public double getMonthlyExpense(String month) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COLUMN_TYPE + " = ? AND " + COLUMN_DATE + " LIKE ?",
                new String[]{"expense", month + "%"}
        );

        double total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }

        cursor.close();
        db.close();

        return total;
    }
    public int getTransactionCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TRANSACTIONS,
                null
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return total;
    }
    public String getTopExpenseCategory() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_CATEGORY + ", SUM(" + COLUMN_AMOUNT + ") AS total FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COLUMN_TYPE + " = ?" +
                        " GROUP BY " + COLUMN_CATEGORY +
                        " ORDER BY total DESC LIMIT 1",
                new String[]{"expense"}
        );

        String result = "Belum ada pengeluaran";

        if (cursor.moveToFirst()) {
            String category = cursor.getString(0);
            double total = cursor.getDouble(1);

            result = category + " - Rp " + String.format("%,.0f", total).replace(",", ".");
        }

        cursor.close();
        db.close();

        return result;
    }
    public Cursor getTransactionsByType(String type) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COLUMN_TYPE + " = ?" +
                        " ORDER BY " + COLUMN_ID + " DESC",
                new String[]{type}
        );
    }
    public Cursor searchTransactions(String keyword, String type) {
        SQLiteDatabase db = this.getReadableDatabase();

        String searchKeyword = "%" + keyword + "%";

        if (type.equals("all")) {
            return db.rawQuery(
                    "SELECT * FROM " + TABLE_TRANSACTIONS +
                            " WHERE " + COLUMN_CATEGORY + " LIKE ?" +
                            " OR " + COLUMN_DESCRIPTION + " LIKE ?" +
                            " OR " + COLUMN_DATE + " LIKE ?" +
                            " OR " + COLUMN_AMOUNT + " LIKE ?" +
                            " ORDER BY " + COLUMN_ID + " DESC",
                    new String[]{
                            searchKeyword,
                            searchKeyword,
                            searchKeyword,
                            searchKeyword
                    }
            );
        } else {
            return db.rawQuery(
                    "SELECT * FROM " + TABLE_TRANSACTIONS +
                            " WHERE " + COLUMN_TYPE + " = ?" +
                            " AND (" + COLUMN_CATEGORY + " LIKE ?" +
                            " OR " + COLUMN_DESCRIPTION + " LIKE ?" +
                            " OR " + COLUMN_DATE + " LIKE ?" +
                            " OR " + COLUMN_AMOUNT + " LIKE ?)" +
                            " ORDER BY " + COLUMN_ID + " DESC",
                    new String[]{
                            type,
                            searchKeyword,
                            searchKeyword,
                            searchKeyword,
                            searchKeyword
                    }
            );
        }
    }
}