package com.example.taskmanagementapp;

import android.app.Activity;
import android.os.AsyncTask;
import java.util.List;
public class ConnectionAsyncTask extends AsyncTask<String, String,
        String> {
    Activity activity;
    public ConnectionAsyncTask(Activity activity) {
        this.activity = activity;
    }
    @Override
    protected void onPreExecute() {
        ((APIActivity) activity).setButtonText("connecting");
        super.onPreExecute();
        ((APIActivity) activity).setProgress(true);
    }
    @Override
    protected String doInBackground(String... params) {
        String data = HttpManager.getData(params[0]);
        return data;
    }
    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
        ((APIActivity) activity).setProgress(false);
        ((APIActivity) activity).setButtonText("connected");
        List<Tasks> students =
                TasksJsonParser.getObjectFromJson(s);
        ((APIActivity) activity).fillTasks(students);
    }
}