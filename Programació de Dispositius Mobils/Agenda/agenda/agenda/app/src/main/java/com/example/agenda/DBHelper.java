package com.example.agenda;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "agenda.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "contacts";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, surname TEXT, address TEXT, " +
                "phone TEXT, email TEXT, birth TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private Contact fromCursor(Cursor c) {
        Contact ct = new Contact();
        ct.id = c.getLong(c.getColumnIndexOrThrow("id"));
        ct.name = c.getString(c.getColumnIndexOrThrow("name"));
        ct.surname = c.getString(c.getColumnIndexOrThrow("surname"));
        ct.address = c.getString(c.getColumnIndexOrThrow("address"));
        ct.phone = c.getString(c.getColumnIndexOrThrow("phone"));
        ct.email = c.getString(c.getColumnIndexOrThrow("email"));
        ct.birthDate = c.getString(c.getColumnIndexOrThrow("birth"));
        return ct;
    }

    public List<Contact> getAll() {
        List<Contact> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE, null, null, null, null, null,
                "name COLLATE NOCASE, surname COLLATE NOCASE");
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    public Contact get(long id) {
        Cursor c = getReadableDatabase().query(TABLE, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Contact ct = c.moveToFirst() ? fromCursor(c) : null;
        c.close();
        return ct;
    }

    /** Inserta si id == 0, actualiza en caso contrario. */
    public void save(Contact ct) {
        ContentValues v = new ContentValues();
        v.put("name", ct.name);
        v.put("surname", ct.surname);
        v.put("address", ct.address);
        v.put("phone", ct.phone);
        v.put("email", ct.email);
        v.put("birth", ct.birthDate);
        if (ct.id == 0) {
            ct.id = getWritableDatabase().insert(TABLE, null, v);
        } else {
            getWritableDatabase().update(TABLE, v, "id=?", new String[]{String.valueOf(ct.id)});
        }
    }

    public void delete(long id) {
        getWritableDatabase().delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }
}
