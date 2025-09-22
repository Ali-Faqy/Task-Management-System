package com.example.taskmanagementapp;

import android.content.Context;
import android.content.SharedPreferences;
public class SharedPrefManager {

    private static final String USER_PREF_NAME = "UserPreference";

    private static final String MODE_PREF_NAME = "ModePreference";
    private static final String REMEMBER_PREF_NAME = "rememberPreference";
    private static final String FRAG_PREF_NAME = "FragPreference";
    private static final String TASK_PREF_NAME = "TaskPreference";




    private static final int SHARED_PREF_PRIVATE = Context.MODE_PRIVATE;
    private static SharedPrefManager ourInstance = null;
    private static SharedPreferences userPreferences = null;

    private static SharedPreferences modePreferences = null;
    private static SharedPreferences rememberPreferences = null;
    private static SharedPreferences fragPreferences = null;
    private static SharedPreferences taskPreferences = null;



    private SharedPreferences.Editor editor = null;
    static SharedPrefManager getInstance(Context context) {
        if (ourInstance != null) {
            return ourInstance;
        }
        ourInstance=new SharedPrefManager(context);
        return ourInstance;
    }
    private SharedPrefManager(Context context) {
        userPreferences = context.getSharedPreferences(USER_PREF_NAME, SHARED_PREF_PRIVATE);
        modePreferences = context.getSharedPreferences(MODE_PREF_NAME, SHARED_PREF_PRIVATE);
        rememberPreferences = context.getSharedPreferences(REMEMBER_PREF_NAME, SHARED_PREF_PRIVATE);
        fragPreferences = context.getSharedPreferences(FRAG_PREF_NAME, SHARED_PREF_PRIVATE);
        taskPreferences = context.getSharedPreferences(FRAG_PREF_NAME, SHARED_PREF_PRIVATE);

        editor = userPreferences.edit();
    }

    public boolean writeUser(String key, String value) {
        editor = rememberPreferences.edit();
        editor.putString(key, value);
        return editor.commit();
    }

    public String readUser(String key, String defaultValue) {
        return rememberPreferences.getString(key, defaultValue);
    }

    public boolean writeMemojiUser(String key, int value) {
        editor = rememberPreferences.edit();
        editor.putInt(key, value);
        return editor.commit();
    }

    public int readMemojiUser(String key, int defaultValue) {
        return rememberPreferences.getInt(key, defaultValue);
    }

    public boolean writeRemember(String key, boolean value) {
        editor = rememberPreferences.edit();
        editor.putBoolean(key, value);
        return editor.commit();
    }

    public boolean readRemember(String key, boolean defaultValue) {
        return rememberPreferences.getBoolean(key, defaultValue);
    }


    public boolean writeMode(String key, boolean value) {
        editor = modePreferences.edit();
        editor.putBoolean(key, value);
        return editor.commit();
    }

    public boolean readMode(String key, boolean defaultValue) {
        return modePreferences.getBoolean(key, defaultValue);
    }
    public boolean writeCurrentFragment(String key, String value) {
        editor = fragPreferences.edit();
        editor.putString(key, value);
        return editor.commit();
    }

    public String readCurrentFragment(String key, String defaultValue) {
        return fragPreferences.getString(key, defaultValue);
    }

    public boolean writeCurrentTask(String key, String value) {
        editor = taskPreferences.edit();
        editor.putString(key, value);
        return editor.commit();
    }
    public String readCurrentTask(String key, String defaultValue) {
        return taskPreferences.getString(key, defaultValue);
    }

    public boolean writeCurrentTaskBoolean(String key, boolean value) {
        editor = taskPreferences.edit();
        editor.putBoolean(key, value);
        return editor.commit();
    }
    public boolean readCurrentTaskBoolean(String key, boolean defaultValue) {
        return taskPreferences.getBoolean(key, defaultValue);
    }
    public boolean writeCurrentTaskint(String key, int value) {
        editor = taskPreferences.edit();
        editor.putInt(key, value);
        return editor.commit();
    }
    public int readCurrentTaskint(String key, int defaultValue) {
        return taskPreferences.getInt(key, defaultValue);
    }

    public boolean writeCurrentTaskInteger(String key, int value) {
        editor = taskPreferences.edit();
        editor.putInt(key, value);
        return editor.commit();
    }
    public int readCurrentTaskInteger(String key, int defaultValue) {
        return taskPreferences.getInt(key, defaultValue);
    }



}