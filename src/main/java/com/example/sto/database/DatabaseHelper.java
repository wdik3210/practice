package com.example.sto.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.sto.models.Request;
import com.example.sto.models.Service;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "sto.db";
    private static final int DB_VERSION = 19; // Если не заработает, измените на 20

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, login TEXT, password TEXT, role TEXT)");
        db.execSQL("CREATE TABLE services (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, price INTEGER)");
        db.execSQL("CREATE TABLE requests (id INTEGER PRIMARY KEY AUTOINCREMENT, client TEXT, car TEXT, service TEXT, status TEXT, price INTEGER, visit_date TEXT, visit_time TEXT, user_id INTEGER)");

        db.execSQL("INSERT INTO users (login, password, role) VALUES ('admin', 'admin', 'admin')");
        db.execSQL("INSERT INTO services (name, price) VALUES ('Замена масла', 1500)");
        db.execSQL("INSERT INTO services (name, price) VALUES ('Диагностика подвески', 800)");
        db.execSQL("INSERT INTO services (name, price) VALUES ('Шиномонтаж', 2000)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS services");
        db.execSQL("DROP TABLE IF EXISTS requests");
        onCreate(db);
    }

    public boolean registerUser(String login, String pass, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("login", login);
        cv.put("password", pass);
        cv.put("role", role);
        return db.insert("users", null, cv) != -1;
    }

    public String[] checkUser(String login, String pass) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, role FROM users WHERE login=? AND password=?", new String[]{login, pass});
        if (cursor.moveToFirst()) {
            String[] res = {String.valueOf(cursor.getInt(0)), cursor.getString(1)};
            cursor.close();
            return res;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public ArrayList<Service> getAllServices() {
        ArrayList<Service> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM services", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new Service(cursor.getInt(0), cursor.getString(1), cursor.getInt(2)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ПОЛНОСТЬЮ ПЕРЕПИСАННЫЙ МЕТОД (Безопасное получение данных)
    public ArrayList<Request> getAllRequests() {
        ArrayList<Request> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM requests", null);

        if (cursor.moveToFirst()) {
            // Получаем индексы столбцов один раз, чтобы не ошибиться
            int idIdx = cursor.getColumnIndex("id");
            int clientIdx = cursor.getColumnIndex("client");
            int carIdx = cursor.getColumnIndex("car");
            int serviceIdx = cursor.getColumnIndex("service");
            int statusIdx = cursor.getColumnIndex("status");
            int priceIdx = cursor.getColumnIndex("price");
            int dateIdx = cursor.getColumnIndex("visit_date");
            int timeIdx = cursor.getColumnIndex("visit_time");
            int userIdx = cursor.getColumnIndex("user_id");

            do {
                list.add(new Request(
                        cursor.getInt(idIdx),
                        cursor.getString(clientIdx),
                        cursor.getString(carIdx),
                        cursor.getString(serviceIdx),
                        cursor.getString(statusIdx),
                        cursor.getString(dateIdx),
                        cursor.getString(timeIdx),
                        cursor.getInt(priceIdx),
                        cursor.getInt(userIdx)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void deleteRequest(int id) {
        this.getWritableDatabase().delete("requests", "id=?", new String[]{String.valueOf(id)});
    }
}