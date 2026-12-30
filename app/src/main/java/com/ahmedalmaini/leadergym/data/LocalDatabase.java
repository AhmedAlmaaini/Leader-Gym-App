package com.ahmedalmaini.leadergym.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ahmedalmaini.leadergym.model.AppUser;
import com.ahmedalmaini.leadergym.model.Member;

import java.util.ArrayList;
import java.util.List;


public class LocalDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "leadergym_local.db";
    private static final int DB_VERSION = 1;

    public LocalDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "email TEXT PRIMARY KEY, "
                + "uid TEXT, fullName TEXT, phone TEXT, password TEXT, role TEXT)");

        db.execSQL("CREATE TABLE members ("
                + "id TEXT PRIMARY KEY, fullName TEXT, phone TEXT, email TEXT, "
                + "gender TEXT, plan TEXT, trainer TEXT, startDate TEXT, "
                + "months INTEGER, planPrice REAL, discountPercent REAL, "
                + "discountAmount REAL, vatAmount REAL, total REAL, paid REAL, "
                + "remaining REAL, renewalDate TEXT, createdAt INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS members");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }


    public boolean insertUser(AppUser user, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", user.getEmail());
        values.put("uid", user.getUid());
        values.put("fullName", user.getFullName());
        values.put("phone", user.getPhone());
        values.put("password", password);
        values.put("role", user.getRole());
        long rowId = db.insert("users", null, values);
        db.close();
        return rowId != -1;
    }

    public AppUser findUserByCredentials(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("users",
                new String[]{"email", "uid", "fullName", "phone", "role"},
                "email = ? AND password = ?",
                new String[]{email, password}, null, null, null);
        AppUser user = null;
        if (cursor.moveToFirst()) {
            user = new AppUser(
                    cursor.getString(1), cursor.getString(2),
                    cursor.getString(0), cursor.getString(3), cursor.getString(4));
        }
        cursor.close();
        db.close();
        return user;
    }


    public boolean insertMember(Member member) {
        SQLiteDatabase db = getWritableDatabase();
        long rowId = db.insert("members", null, toValues(member));
        db.close();
        return rowId != -1;
    }

    public boolean updateMember(Member member) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update("members", toValues(member), "id = ?",
                new String[]{member.getId()});
        db.close();
        return rows > 0;
    }

    public boolean deleteMember(String id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete("members", "id = ?", new String[]{id});
        db.close();
        return rows > 0;
    }

    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("members", null, null, null,
                null, null, "createdAt ASC");
        while (cursor.moveToNext()) {
            members.add(fromCursor(cursor));
        }
        cursor.close();
        db.close();
        return members;
    }

    public int countMembers() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM members", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    private ContentValues toValues(Member m) {
        ContentValues v = new ContentValues();
        v.put("id", m.getId());
        v.put("fullName", m.getFullName());
        v.put("phone", m.getPhone());
        v.put("email", m.getEmail());
        v.put("gender", m.getGender());
        v.put("plan", m.getPlan());
        v.put("trainer", m.getTrainer());
        v.put("startDate", m.getStartDate());
        v.put("months", m.getMonths());
        v.put("planPrice", m.getPlanPrice());
        v.put("discountPercent", m.getDiscountPercent());
        v.put("discountAmount", m.getDiscountAmount());
        v.put("vatAmount", m.getVatAmount());
        v.put("total", m.getTotal());
        v.put("paid", m.getPaid());
        v.put("remaining", m.getRemaining());
        v.put("renewalDate", m.getRenewalDate());
        v.put("createdAt", m.getCreatedAt());
        return v;
    }

    private Member fromCursor(Cursor c) {
        Member m = new Member();
        m.setId(c.getString(c.getColumnIndexOrThrow("id")));
        m.setFullName(c.getString(c.getColumnIndexOrThrow("fullName")));
        m.setPhone(c.getString(c.getColumnIndexOrThrow("phone")));
        m.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        m.setGender(c.getString(c.getColumnIndexOrThrow("gender")));
        m.setPlan(c.getString(c.getColumnIndexOrThrow("plan")));
        m.setTrainer(c.getString(c.getColumnIndexOrThrow("trainer")));
        m.setStartDate(c.getString(c.getColumnIndexOrThrow("startDate")));
        m.setMonths(c.getInt(c.getColumnIndexOrThrow("months")));
        m.setPlanPrice(c.getDouble(c.getColumnIndexOrThrow("planPrice")));
        m.setDiscountPercent(c.getDouble(c.getColumnIndexOrThrow("discountPercent")));
        m.setDiscountAmount(c.getDouble(c.getColumnIndexOrThrow("discountAmount")));
        m.setVatAmount(c.getDouble(c.getColumnIndexOrThrow("vatAmount")));
        m.setTotal(c.getDouble(c.getColumnIndexOrThrow("total")));
        m.setPaid(c.getDouble(c.getColumnIndexOrThrow("paid")));
        m.setRemaining(c.getDouble(c.getColumnIndexOrThrow("remaining")));
        m.setRenewalDate(c.getString(c.getColumnIndexOrThrow("renewalDate")));
        m.setCreatedAt(c.getLong(c.getColumnIndexOrThrow("createdAt")));
        return m;
    }
}
