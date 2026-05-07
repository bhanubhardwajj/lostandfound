package com.deakin.lostandfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all of the SQLite work for the Lost & Found app.
 *
 * Schema-wise I went with one flat "items" table because the app only really
 * has the one entity right now. If the app grows (users, comments, etc.) this
 * is where I'd start splitting things out.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "lost_and_found.db";
    // Bumped to v2 when I added the category, image_path and timestamp columns
    // for the 7.1 subtasks.
    private static final int DB_VERSION = 2;

    public static final String TABLE_ITEMS = "items";

    public static final String COL_ID          = "_id";
    public static final String COL_POST_TYPE   = "post_type";
    public static final String COL_NAME        = "name";
    public static final String COL_PHONE       = "phone";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DATE        = "date";
    public static final String COL_LOCATION    = "location";
    public static final String COL_CATEGORY    = "category";
    public static final String COL_IMAGE_PATH  = "image_path";
    public static final String COL_TIMESTAMP   = "timestamp";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_ITEMS + " (" +
                    COL_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_POST_TYPE   + " TEXT NOT NULL, " +
                    COL_NAME        + " TEXT NOT NULL, " +
                    COL_PHONE       + " TEXT, " +
                    COL_DESCRIPTION + " TEXT, " +
                    COL_DATE        + " TEXT, " +
                    COL_LOCATION    + " TEXT, " +
                    COL_CATEGORY    + " TEXT, " +
                    COL_IMAGE_PATH  + " TEXT, " +
                    COL_TIMESTAMP   + " INTEGER NOT NULL DEFAULT 0" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // For an assignment-scope app, dropping & recreating is fine. In a
        // real app I'd write a proper migration so I don't nuke user data.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    /**
     * Insert a new advert. Returns the newly assigned row id, or -1 on failure.
     */
    public long insertItem(Item item) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_POST_TYPE,   item.getPostType());
        cv.put(COL_NAME,        item.getName());
        cv.put(COL_PHONE,       item.getPhone());
        cv.put(COL_DESCRIPTION, item.getDescription());
        cv.put(COL_DATE,        item.getDate());
        cv.put(COL_LOCATION,    item.getLocation());
        cv.put(COL_CATEGORY,    item.getCategory());
        cv.put(COL_IMAGE_PATH,  item.getImagePath());
        cv.put(COL_TIMESTAMP,   item.getTimestamp());
        long id = db.insert(TABLE_ITEMS, null, cv);
        db.close();
        return id;
    }

    /**
     * Pull all adverts back out of the DB, newest first.
     *
     * @param categoryFilter pass null or "All" to get everything, otherwise a
     *                       category string like "Electronics" to filter on it
     * @param search         optional text to match against name/description, or null
     */
    public List<Item> getAllItems(String categoryFilter, String search) {
        List<Item> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (categoryFilter != null && !categoryFilter.isEmpty()
                && !categoryFilter.equalsIgnoreCase("All")) {
            where.append(COL_CATEGORY).append(" = ?");
            args.add(categoryFilter);
        }

        if (search != null && !search.trim().isEmpty()) {
            if (where.length() > 0) where.append(" AND ");
            where.append("(").append(COL_NAME).append(" LIKE ? OR ")
                 .append(COL_DESCRIPTION).append(" LIKE ?)");
            args.add("%" + search.trim() + "%");
            args.add("%" + search.trim() + "%");
        }

        String selection = where.length() == 0 ? null : where.toString();
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        Cursor c = db.query(
                TABLE_ITEMS,
                null,
                selection,
                selectionArgs,
                null, null,
                COL_TIMESTAMP + " DESC"
        );

        while (c.moveToNext()) {
            Item item = new Item();
            item.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
            item.setPostType(c.getString(c.getColumnIndexOrThrow(COL_POST_TYPE)));
            item.setName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
            item.setPhone(c.getString(c.getColumnIndexOrThrow(COL_PHONE)));
            item.setDescription(c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)));
            item.setDate(c.getString(c.getColumnIndexOrThrow(COL_DATE)));
            item.setLocation(c.getString(c.getColumnIndexOrThrow(COL_LOCATION)));
            item.setCategory(c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)));
            item.setImagePath(c.getString(c.getColumnIndexOrThrow(COL_IMAGE_PATH)));
            item.setTimestamp(c.getLong(c.getColumnIndexOrThrow(COL_TIMESTAMP)));
            items.add(item);
        }
        c.close();
        db.close();
        return items;
    }

    /**
     * Look up a single advert by primary key.
     */
    public Item getItem(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(
                TABLE_ITEMS, null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );
        Item item = null;
        if (c.moveToFirst()) {
            item = new Item();
            item.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
            item.setPostType(c.getString(c.getColumnIndexOrThrow(COL_POST_TYPE)));
            item.setName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
            item.setPhone(c.getString(c.getColumnIndexOrThrow(COL_PHONE)));
            item.setDescription(c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)));
            item.setDate(c.getString(c.getColumnIndexOrThrow(COL_DATE)));
            item.setLocation(c.getString(c.getColumnIndexOrThrow(COL_LOCATION)));
            item.setCategory(c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)));
            item.setImagePath(c.getString(c.getColumnIndexOrThrow(COL_IMAGE_PATH)));
            item.setTimestamp(c.getLong(c.getColumnIndexOrThrow(COL_TIMESTAMP)));
        }
        c.close();
        db.close();
        return item;
    }

    /**
     * Wipe a single advert (used by the REMOVE button on the detail screen).
     */
    public int deleteItem(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_ITEMS, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}
