package com.example.nasaimageday.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

/** Stores NASA images saved by the user. */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "nasa_images.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE images (id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT UNIQUE, title TEXT, url TEXT, hd_url TEXT, explanation TEXT, note TEXT, local_path TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS images");
        onCreate(db);
    }

    /** Adds an image or updates the saved image for the same date. */
    public long saveImage(String date, String title, String url, String hdUrl, String explanation, String note, String path) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("title", title);
        values.put("url", url);
        values.put("hd_url", hdUrl);
        values.put("explanation", explanation);
        values.put("note", note);
        values.put("local_path", path);
        return db.insertWithOnConflict("images", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** Returns all saved images. */
    public ArrayList<NasaImage> getAllImages() {
        ArrayList<NasaImage> images = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM images ORDER BY date DESC", null);
        try {
            while (cursor.moveToNext()) {
                images.add(new NasaImage(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4), cursor.getString(5), cursor.getString(6), cursor.getString(7)));
            }
        } finally {
            cursor.close();
        }
        return images;
    }

    /** Finds one saved image using its database id. */
    public NasaImage getImage(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM images WHERE id=?", new String[]{String.valueOf(id)});
        try {
            if (cursor.moveToFirst()) {
                return new NasaImage(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4), cursor.getString(5), cursor.getString(6), cursor.getString(7));
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    /** Deletes one saved image record. */
    public void deleteImage(int id) {
        getWritableDatabase().delete("images", "id=?", new String[]{String.valueOf(id)});
    }
}
