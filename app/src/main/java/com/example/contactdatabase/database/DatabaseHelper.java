package com.example.contactdatabase.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;

import com.example.contactdatabase.Model.Hike;
import com.example.contactdatabase.Model.Observation;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "mhike.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_HIKES = "hikes";
    private static final String TABLE_OBS = "observations";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlH = "CREATE TABLE " + TABLE_HIKES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "location TEXT NOT NULL," +
                "date TEXT NOT NULL," +
                "parking TEXT NOT NULL," +
                "length TEXT NOT NULL," +
                "difficulty TEXT NOT NULL," +
                "description TEXT," +
                "est_time TEXT," +
                "contact_phone TEXT" +
                ");";
        db.execSQL(sqlH);

        String sqlO = "CREATE TABLE " + TABLE_OBS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "hike_id INTEGER NOT NULL," +
                "observation TEXT NOT NULL," +
                "obs_time TEXT NOT NULL," +
                "comments TEXT," +
                "FOREIGN KEY(hike_id) REFERENCES " + TABLE_HIKES + "(id) ON DELETE CASCADE" +
                ");";
        db.execSQL(sqlO);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        onCreate(db);
    }

    // Hike CRUD
    public long insertHike(Hike h) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", h.getName());
        cv.put("location", h.getLocation());
        cv.put("date", h.getDate());
        cv.put("parking", h.getParking());
        cv.put("length", h.getLength());
        cv.put("difficulty", h.getDifficulty());
        cv.put("description", h.getDescription());
        cv.put("est_time", h.getEstTime());
        cv.put("contact_phone", h.getContactPhone());
        return db.insert(TABLE_HIKES, null, cv);
    }

    public Hike getHike(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_HIKES + " WHERE id=?", new String[]{String.valueOf(id)});
        if (c.moveToFirst()) {
            Hike h = new Hike();
            h.setId(c.getLong(c.getColumnIndexOrThrow("id")));
            h.setName(c.getString(c.getColumnIndexOrThrow("name")));
            h.setLocation(c.getString(c.getColumnIndexOrThrow("location")));
            h.setDate(c.getString(c.getColumnIndexOrThrow("date")));
            h.setParking(c.getString(c.getColumnIndexOrThrow("parking")));
            h.setLength(c.getString(c.getColumnIndexOrThrow("length")));
            h.setDifficulty(c.getString(c.getColumnIndexOrThrow("difficulty")));
            h.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
            h.setEstTime(c.getString(c.getColumnIndexOrThrow("est_time")));
            h.setContactPhone(c.getString(c.getColumnIndexOrThrow("contact_phone")));
            c.close();
            return h;
        }
        c.close();
        return null;
    }

    public List<Hike> getAllHikes() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_HIKES + " ORDER BY date DESC", null);
        while (c.moveToNext()) {
            Hike h = new Hike();
            h.setId(c.getLong(c.getColumnIndexOrThrow("id")));
            h.setName(c.getString(c.getColumnIndexOrThrow("name")));
            h.setLocation(c.getString(c.getColumnIndexOrThrow("location")));
            h.setDate(c.getString(c.getColumnIndexOrThrow("date")));
            h.setParking(c.getString(c.getColumnIndexOrThrow("parking")));
            h.setLength(c.getString(c.getColumnIndexOrThrow("length")));
            h.setDifficulty(c.getString(c.getColumnIndexOrThrow("difficulty")));
            h.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
            h.setEstTime(c.getString(c.getColumnIndexOrThrow("est_time")));
            h.setContactPhone(c.getString(c.getColumnIndexOrThrow("contact_phone")));
            list.add(h);
        }
        c.close();
        return list;
    }

    public int updateHike(Hike h) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", h.getName());
        cv.put("location", h.getLocation());
        cv.put("date", h.getDate());
        cv.put("parking", h.getParking());
        cv.put("length", h.getLength());
        cv.put("difficulty", h.getDifficulty());
        cv.put("description", h.getDescription());
        cv.put("est_time", h.getEstTime());
        cv.put("contact_phone", h.getContactPhone());
        return db.update(TABLE_HIKES, cv, "id=?", new String[]{String.valueOf(h.getId())});
    }

    public void deleteHike(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_HIKES, "id=?", new String[]{String.valueOf(id)});
    }

    // Observations CRUD
    public long insertObservation(Observation o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("hike_id", o.getHikeId());
        cv.put("observation", o.getObservation());
        cv.put("obs_time", o.getObsTime());
        cv.put("comments", o.getComments());
        return db.insert(TABLE_OBS, null, cv);
    }

    public Observation getObservation(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_OBS + " WHERE id=?", new String[]{String.valueOf(id)});
        if (c.moveToFirst()) {
            Observation o = new Observation();
            o.setId(c.getLong(c.getColumnIndexOrThrow("id")));
            o.setHikeId(c.getLong(c.getColumnIndexOrThrow("hike_id")));
            o.setObservation(c.getString(c.getColumnIndexOrThrow("observation")));
            o.setObsTime(c.getString(c.getColumnIndexOrThrow("obs_time")));
            o.setComments(c.getString(c.getColumnIndexOrThrow("comments")));
            c.close();
            return o;
        }
        c.close();
        return null;
    }

    public List<Observation> getObservationsForHike(long hikeId) {
        List<Observation> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_OBS + " WHERE hike_id=? ORDER BY obs_time DESC", new String[]{String.valueOf(hikeId)});
        while (c.moveToNext()) {
            Observation o = new Observation();
            o.setId(c.getLong(c.getColumnIndexOrThrow("id")));
            o.setHikeId(c.getLong(c.getColumnIndexOrThrow("hike_id")));
            o.setObservation(c.getString(c.getColumnIndexOrThrow("observation")));
            o.setObsTime(c.getString(c.getColumnIndexOrThrow("obs_time")));
            o.setComments(c.getString(c.getColumnIndexOrThrow("comments")));
            list.add(o);
        }
        c.close();
        return list;
    }

    public int updateObservation(Observation o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("observation", o.getObservation());
        cv.put("obs_time", o.getObsTime());
        cv.put("comments", o.getComments());
        return db.update(TABLE_OBS, cv, "id=?", new String[]{String.valueOf(o.getId())});
    }

    public void deleteObservation(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_OBS, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteObservationsForHike(long hikeId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_OBS, "hike_id=?", new String[]{String.valueOf(hikeId)});
    }

    // Search hikes by name
    public List<Hike> searchHikes(String keyword) {
        List<Hike> hikes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_HIKES + " WHERE " +
                        "name LIKE ? OR location LIKE ? OR difficulty LIKE ? OR length LIKE ?",
                new String[]{"%" + keyword + "%", "%" + keyword + "%", "%" + keyword + "%", "%" + keyword + "%"}
        );

        if (cursor.moveToFirst()) {
            do {
                Hike h = new Hike();
                h.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                h.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                h.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                h.setDate(cursor.getString(cursor.getColumnIndexOrThrow("date")));
                h.setParking(cursor.getString(cursor.getColumnIndexOrThrow("parking")));
                h.setLength(cursor.getString(cursor.getColumnIndexOrThrow("length")));
                h.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow("difficulty")));
                h.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                h.setEstTime(cursor.getString(cursor.getColumnIndexOrThrow("est_time")));
                h.setContactPhone(cursor.getString(cursor.getColumnIndexOrThrow("contact_phone")));
                hikes.add(h);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return hikes;
    }


    public void resetAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM Observation");
        db.execSQL("DELETE FROM Hike");
        db.close();
    }
}

