package com.example.carasygestos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class ScoreDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "game_scores.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "scores";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_SCORE = "score";

    public ScoreDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_SCORE + " INTEGER NOT NULL" +
                ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // Insert new score and keep only top 10
    public void insertScore(String name, int score) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_SCORE, score);
        db.insert(TABLE, null, cv);

        // Keep only top 10 (delete extras with lowest scores)
        Cursor c = db.rawQuery("SELECT " + COL_ID + " FROM " + TABLE +
                " ORDER BY " + COL_SCORE + " DESC, " + COL_ID + " ASC", null);
        ArrayList<Integer> ids = new ArrayList<>();
        if (c.moveToFirst()) {
            do {
                ids.add(c.getInt(0));
            } while (c.moveToNext());
        }
        c.close();

        for (int i = 10; i < ids.size(); i++) {
            db.delete(TABLE, COL_ID + " = ?", new String[]{String.valueOf(ids.get(i))});
        }
    }

    // Returns list of ScoreModel ordered desc
    public ArrayList<ScoreModel> getTopScores(int limit) {
        ArrayList<ScoreModel> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_NAME + "," + COL_SCORE +
                " FROM " + TABLE +
                " ORDER BY " + COL_SCORE + " DESC, " + COL_ID + " ASC LIMIT ?", new String[]{String.valueOf(limit)});

        if (c.moveToFirst()) {
            do {
                String name = c.getString(0);
                int sc = c.getInt(1);
                list.add(new ScoreModel(name, sc));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // Return lowest score in top N, or 0 if not enough entries
    public int getLowestScoreInTop(int limit) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_SCORE +
                        " FROM " + TABLE +
                        " ORDER BY " + COL_SCORE + " DESC, " + COL_ID + " ASC LIMIT ?,1",
                new String[]{String.valueOf(limit - 1)});
        int result = 0;
        if (c.moveToFirst()) {
            result = c.getInt(0);
        }
        c.close();
        return result;
    }

    // Model class
    public static class ScoreModel {
        public final String name;
        public final int score;

        public ScoreModel(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }
}
