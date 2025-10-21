package com.example.lab3databases;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MyDBHandler extends SQLiteOpenHelper {
    // DB + table schema
    private static final String DATABASE_NAME = "products.db";
    private static final int DATABASE_VERSION = 2; // bump to force upgrade if old table was wrong

    private static final String TABLE_NAME = "products";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_PRODUCT_NAME = "name";
    private static final String COLUMN_PRODUCT_PRICE = "price";

    public MyDBHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // NOTE: fixed missing space before INTEGER and use REAL for price
        String create_table_cmd = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_PRODUCT_NAME + " TEXT, " +
                COLUMN_PRODUCT_PRICE + " REAL" +
                ");";
        db.execSQL(create_table_cmd);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // simple strategy: drop and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ------- CRUD helpers -------

    // Return all rows for the ListView in MainActivity
    public Cursor getData() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_NAME;
        return db.rawQuery(query, null);
    }

    public void addProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, product.getProductName());
        values.put(COLUMN_PRODUCT_PRICE, product.getProductPrice());
        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    // Find a single product by exact name (returns Product or null)
    public Product findProduct(String productName) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT " + COLUMN_ID + ", " + COLUMN_PRODUCT_NAME + ", " + COLUMN_PRODUCT_PRICE +
                " FROM " + TABLE_NAME +
                " WHERE " + COLUMN_PRODUCT_NAME + " = ? LIMIT 1";
        Cursor cursor = db.rawQuery(sql, new String[]{ productName });

        Product result = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME));
            double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE));
            result = new Product(name, price);
            result.setId(id);
        }
        cursor.close();
        db.close();
        return result;
    }

    // Delete by exact name (returns true if at least one row removed)
    public boolean deleteProduct(String productName) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME, COLUMN_PRODUCT_NAME + " = ?", new String[]{ productName });
        db.close();
        return rows > 0;
    }


}