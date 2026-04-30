package com.example.cinefast;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class SnackDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "cinefast.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_NAME = "snacks";

    public SnackDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        "id TEXT PRIMARY KEY, " +
                        "name TEXT, " +
                        "description TEXT, " +
                        "price INTEGER, " +
                        "quantity INTEGER DEFAULT 0" +
                        ")";

        db.execSQL(createTable);

        insertInitialData(db);
    }

    private void insertInitialData(SQLiteDatabase db) {

        insertSnack(db, "popcorn", "Popcorn", "Large Buttered", 750);
        insertSnack(db, "nachos", "Nachos", "With Cheese Dip", 1200);
        insertSnack(db, "softdrink", "Soft Drink", "Large Any Flavor", 300);
        insertSnack(db, "candymix", "Candy Mix", "Assorted Candies", 1500);
    }

    private void insertSnack(SQLiteDatabase db, String id, String name, String desc, int price) {
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("name", name);
        values.put("description", desc);
        values.put("price", price);
        values.put("quantity", 0);

        db.insert(TABLE_NAME, null, values);
    }

    public List<Snack> getAllSnacks() {

        List<Snack> list = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);

        if (cursor.moveToFirst()) {
            do {
                Snack snack = new Snack(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getInt(3),
                        cursor.getInt(4)
                );
                list.add(snack);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}