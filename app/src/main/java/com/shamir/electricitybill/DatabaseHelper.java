package com.shamir.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity_bill.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_BILL = "bill";
    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_REBATE = "rebate";
    private static final String COL_FINAL = "final_cost";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_BILL + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT, "
                + COL_UNITS + " INTEGER, "
                + COL_TOTAL + " REAL, "
                + COL_REBATE + " INTEGER, "
                + COL_FINAL + " REAL)";
        db.execSQL(sql);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILL);
        onCreate(db);
    }
    // CREATE
    public long insertBill(String month, int units, double total,
                           int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, total);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);
        long id = db.insert(TABLE_BILL, null, values);
        db.close();
        return id;
    }
    // READ (all records, newest first)
    public ArrayList<Bill> getAllBills() {
        ArrayList<Bill> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILL
                + " ORDER BY " + COL_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToBill(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
    // READ (one record)
    public Bill getBill(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILL
                + " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(id)});
        Bill bill = null;
        if (cursor.moveToFirst()) {
            bill = cursorToBill(cursor);
        }
        cursor.close();
        db.close();
        return bill;
    }


    // UPDATE
    public int updateBill(Bill bill) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, bill.getMonth());
        values.put(COL_UNITS, bill.getUnits());
        values.put(COL_TOTAL, bill.getTotalCharges());
        values.put(COL_REBATE, bill.getRebate());
        values.put(COL_FINAL, bill.getFinalCost());
        int rows = db.update(TABLE_BILL, values, COL_ID + " = ?",
                new String[]{String.valueOf(bill.getId())});
        db.close();
        return rows;
    }

    // DELETE
    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BILL, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    private Bill cursorToBill(Cursor cursor) {
        return new Bill(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNITS)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_REBATE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL))
        );
    }
}