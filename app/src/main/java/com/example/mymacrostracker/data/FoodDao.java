package com.example.mymacrostracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mymacrostracker.model.FoodItem;

import java.util.ArrayList;
import java.util.List;

public class FoodDao {

    private final FoodDbHelper dbHelper;

    public FoodDao(Context context) {
        this.dbHelper = new FoodDbHelper(context.getApplicationContext());
    }

    public void save(FoodItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FoodDbHelper.COL_NAME, normalizeName(item.getName()));
        values.put(FoodDbHelper.COL_BRAND, normalizeBrand(item.getBrand()));
        values.put(FoodDbHelper.COL_IMAGE_URL, item.getImageUrl());
        putNullableDouble(values, FoodDbHelper.COL_KCAL, item.getKcalPer100g());
        putNullableDouble(values, FoodDbHelper.COL_PROTEIN, item.getProteinPer100g());
        putNullableDouble(values, FoodDbHelper.COL_CARBS, item.getCarbsPer100g());
        putNullableDouble(values, FoodDbHelper.COL_FAT, item.getFatPer100g());

        db.insertWithOnConflict(
                FoodDbHelper.TABLE_SAVED_FOODS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    public List<FoodItem> getAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<FoodItem> items = new ArrayList<>();
        String sql = "SELECT * FROM " + FoodDbHelper.TABLE_SAVED_FOODS
                + " ORDER BY " + FoodDbHelper.COL_ID + " DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            int nameIdx = cursor.getColumnIndexOrThrow(FoodDbHelper.COL_NAME);
            int brandIdx = cursor.getColumnIndexOrThrow(FoodDbHelper.COL_BRAND);
            int imageIdx = cursor.getColumnIndexOrThrow(FoodDbHelper.COL_IMAGE_URL);
            int kcalIdx = cursor.getColumnIndexOrThrow(FoodDbHelper.COL_KCAL);
            int proteinIdx = cursor.getColumnIndexOrThrow(FoodDbHelper.COL_PROTEIN);
            int carbsIdx = cursor.getColumnIndexOrThrow(FoodDbHelper.COL_CARBS);
            int fatIdx = cursor.getColumnIndexOrThrow(FoodDbHelper.COL_FAT);

            while (cursor.moveToNext()) {
                items.add(new FoodItem(
                        cursor.getString(nameIdx),
                        cursor.getString(brandIdx),
                        cursor.isNull(imageIdx) ? null : cursor.getString(imageIdx),
                        getNullableDouble(cursor, kcalIdx),
                        getNullableDouble(cursor, proteinIdx),
                        getNullableDouble(cursor, carbsIdx),
                        getNullableDouble(cursor, fatIdx)
                ));
            }
        }
        return items;
    }

    public boolean exists(FoodItem item) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT 1 FROM " + FoodDbHelper.TABLE_SAVED_FOODS
                + " WHERE " + FoodDbHelper.COL_NAME + " = ? AND "
                + FoodDbHelper.COL_BRAND + " = ? LIMIT 1";
        String[] args = new String[]{
                normalizeName(item.getName()),
                normalizeBrand(item.getBrand())
        };

        try (Cursor cursor = db.rawQuery(sql, args)) {
            return cursor.moveToFirst();
        }
    }

    public void delete(FoodItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String whereClause = FoodDbHelper.COL_NAME + " = ? AND " + FoodDbHelper.COL_BRAND + " = ?";
        String[] whereArgs = new String[]{
                normalizeName(item.getName()),
                normalizeBrand(item.getBrand())
        };
        db.delete(FoodDbHelper.TABLE_SAVED_FOODS, whereClause, whereArgs);
    }

    private String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Sin nombre";
        }
        return name.trim();
    }

    private String normalizeBrand(String brand) {
        return brand == null ? "" : brand.trim();
    }

    private void putNullableDouble(ContentValues values, String column, Double value) {
        if (value == null) {
            values.putNull(column);
        } else {
            values.put(column, value);
        }
    }

    private Double getNullableDouble(Cursor cursor, int index) {
        return cursor.isNull(index) ? null : cursor.getDouble(index);
    }
}
