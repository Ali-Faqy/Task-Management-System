package com.example.taskmanagementapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataBaseHelper extends SQLiteOpenHelper {

    public DataBaseHelper(Context context, String name,
                          SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL("CREATE TABLE USERS(EMAIL TEXT PRIMARY KEY, NAME TEXT, PASSWORD TEXT, MEMOJI_NO TEXT)");
        sqLiteDatabase.execSQL("CREATE TABLE TASKS(ID INTEGER PRIMARY KEY AUTOINCREMENT, TITLE TEXT, DESCRIPTION TEXT, DUEDATE TEXT, DUETIME, PRIORITYLEVEL TEXT, COMPLETIONSTATUS INTEGER," +
                "REMINDER INTEGER, EMAIL TEXT, FOREIGN KEY (EMAIL) REFERENCES USERS(EMAIL))");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public Cursor isEmailExist(String EMAIL) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery("SELECT * FROM USERS WHERE EMAIL = ?", new String[]{EMAIL});
    }

    public Cursor isPasswordAndEmailCorrect(String EMAIL, String PASSWORD) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery("SELECT * FROM USERS WHERE EMAIL = ? AND PASSWORD = ?", new String[]{EMAIL, PASSWORD});
    }

    public void insertUser(User user) {
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("EMAIL", user.getEmail());
        contentValues.put("NAME", user.getName());
        contentValues.put("PASSWORD", user.getPassword());
        contentValues.put("MEMOJI_NO", user.getMemojiNo());

        sqLiteDatabase.insert("USERS", null, contentValues);
    }

    public void editUserInfo(String OriginalEmail, String newPassword, String newEmail){
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("EMAIL", newEmail);
        contentValues.put("PASSWORD", newPassword);
        sqLiteDatabase.update("USERS", contentValues, "EMAIL = ?", new String[]{OriginalEmail});
        sqLiteDatabase.close();

    }
    public Cursor getFiveTaskCompleted(String  EMAIL) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE COMPLETIONSTATUS = 1 AND EMAIL = ? ORDER BY DUEDATE ASC LIMIT 5", new String[]{EMAIL});
    }

    public Cursor getFiveTaskOngoing(String EMAIL) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE COMPLETIONSTATUS = 0 AND EMAIL = ? ORDER BY DUEDATE ASC LIMIT 5",
                new String[]{EMAIL});
    }
    public Cursor getAllTaskCompleted(String EMAIL) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();

        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE COMPLETIONSTATUS = 1 AND EMAIL = ? ORDER BY " +
                        "(CASE PRIORITYLEVEL " +
                        "WHEN 'low' THEN 1 " +
                        "WHEN 'medium' THEN 2 " +
                        "WHEN 'high' THEN 3 END), DUEDATE",
                new String[]{EMAIL});
    }


    public Cursor getAllTaskOngoing(String EMAIL) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();

        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE COMPLETIONSTATUS = 0 AND EMAIL = ? ORDER BY " +
                        "(CASE PRIORITYLEVEL " +
                        "WHEN 'low' THEN 1 " +
                        "WHEN 'medium' THEN 2 " +
                        "WHEN 'high' THEN 3 END), DUEDATE",
                new String[]{EMAIL});
    }

    public void insertTask(Tasks task, String EMAIL) {
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("TITLE", task.getTitle());
        contentValues.put("DESCRIPTION", task.getDescription());
        contentValues.put("DUEDATE", task.getDueDate());
        contentValues.put("DUETIME", task.getDueTime());
        contentValues.put("PRIORITYLEVEL", task.getPriorityLevel());
        contentValues.put("COMPLETIONSTATUS", task.isCompletionStatus() ? 1 : 0);
        contentValues.put("REMINDER", task.isReminder() ? 1 : 0);
        contentValues.put("EMAIL", EMAIL);
        sqLiteDatabase.insert("TASKS", null, contentValues);

        sqLiteDatabase.close();
    }
    public void editTask(int taskId, Tasks updatedTask) {
        SQLiteDatabase sqLiteDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("TITLE", updatedTask.getTitle());
        contentValues.put("DESCRIPTION", updatedTask.getDescription());
        contentValues.put("DUEDATE", updatedTask.getDueDate());
        contentValues.put("DUETIME", updatedTask.getDueTime());
        contentValues.put("PRIORITYLEVEL", updatedTask.getPriorityLevel());
        contentValues.put("COMPLETIONSTATUS", updatedTask.isCompletionStatus() ? 1 : 0);
        contentValues.put("REMINDER", updatedTask.isReminder() ? 1 : 0);

        sqLiteDatabase.update("TASKS", contentValues, "ID = ?", new String[]{String.valueOf(taskId)});
        sqLiteDatabase.close();
    }

    public Cursor getSpecificDayTask(String email, String date){
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE EMAIL = ? AND DUEDATE = ? ORDER BY DUETIME ASC",
                new String[]{email, date});
    }

    public Cursor getTasksBasedTitle(String email, String title) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE EMAIL = ? AND TITLE LIKE ?",
                new String[]{email,title});
    }

    public Cursor getTasksBasedKeyWordInDescription(String email, String keyword) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE EMAIL = ? AND DESCRIPTION LIKE ?",
                new String[]{email, "%" + keyword + "%"});
    }

    public Cursor getTasksBasedSlotDate(String email, String fromDate, String toDate) {
        SQLiteDatabase sqLiteDatabase = getReadableDatabase();
        return sqLiteDatabase.rawQuery(
                "SELECT * FROM TASKS WHERE EMAIL = ? AND DUEDATE BETWEEN ? AND ? ORDER BY DUEDATE ASC",
                new String[]{email, fromDate, toDate});
    }



}

