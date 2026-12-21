package com.example.mymacrostracker.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FoodDbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "macros_tracker.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_SAVED_FOODS = "saved_foods";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_BRAND = "brand";
    public static final String COL_IMAGE_URL = "image_url";
    public static final String COL_KCAL = "kcal_per100g";
    public static final String COL_PROTEIN = "protein_per100g";
    public static final String COL_CARBS = "carbs_per100g";
    public static final String COL_FAT = "fat_per100g";

    public FoodDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_SAVED_FOODS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_BRAND + " TEXT NOT NULL DEFAULT '', "
                + COL_IMAGE_URL + " TEXT, "
                + COL_KCAL + " REAL, "
                + COL_PROTEIN + " REAL, "
                + COL_CARBS + " REAL, "
                + COL_FAT + " REAL, "
                + "UNIQUE(" + COL_NAME + ", " + COL_BRAND + ")"
                + ");";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SAVED_FOODS);
        onCreate(db);
    }
}
