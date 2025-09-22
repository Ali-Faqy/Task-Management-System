package com.example.taskmanagementapp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
public class TasksJsonParser {
    public static List<Tasks> getObjectFromJson(String json) {
        List<Tasks> tasks;
        try {
            JSONArray jsonArray = new JSONArray(json);
            tasks = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = new JSONObject();
                jsonObject = (JSONObject) jsonArray.get(i);
                Tasks task = new Tasks();
                task.setTitle(jsonObject.getString("title"));
                task.setDescription(jsonObject.getString("description"));
                task.setDueDate(jsonObject.getString("dueDate"));
                task.setDueTime(jsonObject.getString("dueTime"));
                task.setPriorityLevel(jsonObject.getString("priorityLevel"));
                task.setCompletionStatus(jsonObject.getBoolean("completionStatus"));
                task.setReminder(jsonObject.getBoolean("reminder"));
                tasks.add(task);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
        return tasks;
    }
}

