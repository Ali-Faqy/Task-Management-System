package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.badge.BadgeUtils;

public class AllCompletedActivity extends AppCompatActivity {

    DataBaseHelper dataBaseHelper;
    private SharedPrefManager sharedPrefManager;
    boolean modeValue;
    Switch mode;
    TextView backBtn;
    ConstraintLayout main;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_all_completed);
        dataBaseHelper = new DataBaseHelper(AllCompletedActivity.this, "test3", null, 1);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        backBtn = findViewById(R.id.backBtn);


        mode = (Switch) findViewById(R.id.switch_mode);
        main = findViewById(R.id.main);
        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }
        // mode = true --> Light
        // mode = false --> Dark
        mode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) { // Light mode
                    sharedPrefManager.writeMode("mode", true);
                    setLightMode();
                    modeValue = true;
                } else { //Dark Mode
                    sharedPrefManager.writeMode("mode", false);
                    setDarkMode();
                    modeValue = false;

                }
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AllCompletedActivity.this, HomeActivity.class);
                AllCompletedActivity.this.startActivity(intent);
                finish();
            }
        });


        Cursor cursor = dataBaseHelper.getAllTaskCompleted(sharedPrefManager.readUser("email", "no email"));
        LinearLayout onGoingTask = findViewById(R.id.allCompletedTasks);

        TextView backBtn = findViewById(R.id.backBtn);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                LinearLayout layout = new LinearLayout(this);
                layout.setOrientation(LinearLayout.VERTICAL);

                int taskId = cursor.getInt(0);
                String taskNameText = cursor.getString(1).toString();
                String taskDescription = cursor.getString(2).toString();
                String taskDateText = cursor.getString(3).toString();
                String taskTimeText = cursor.getString(4).toString();
                String taskPriorityText = cursor.getString(5).toString();
                int hour = cursor.getInt(6);
                int completed = cursor.getInt(6);
                int reminder = cursor.getInt(7);
                boolean completedText = completed != 0;
                boolean reminderText = reminder != 0;


                TextView taskName = new TextView(this);
                TextView taskDate = new TextView(this);
                TextView taskPriority = new TextView(this);

                layout.setBackgroundColor(getResources().getColor(R.color.myColor));
                TableRow.LayoutParams tableRowParams = new TableRow.LayoutParams(
                        TableRow.LayoutParams.MATCH_PARENT,
                        250
                );
                layout.setLayoutParams(tableRowParams);
                tableRowParams.setMargins(0, 0, 0, 20);

                taskName.setText(taskNameText);
                taskDate.setText("Due on: " + taskDateText + " at " + taskTimeText);
                taskPriority.setText("Priority: " + taskPriorityText);

                taskName.setTextSize(24);
                taskName.setHeight(84);
                taskName.setPadding(10,0,0,0);

                taskDate.setTextSize(14);
                taskDate.setHeight(83);
                taskDate.setPadding(10,0,0,0);

                taskPriority.setTextSize(14);
                taskPriority.setHeight(83);
                taskPriority.setPadding(10,0,0,0);

                if(sharedPrefManager.readMode("mode", false)) {
                    taskName.setTextColor(getResources().getColor(R.color.white));
                    taskDate.setTextColor(getResources().getColor(R.color.white));
                    taskPriority.setTextColor(getResources().getColor(R.color.white));
                    if (cursor.getPosition() % 2 == 0) {
                        layout.setBackgroundColor(Color.parseColor("#4ECDC4"));
                    } else {
                        layout.setBackgroundColor(Color.parseColor("#FF6B6B"));
                    }
                } else {
                    taskName.setTextColor(getResources().getColor(R.color.black));
                    taskDate.setTextColor(getResources().getColor(R.color.black));
                    taskPriority.setTextColor(getResources().getColor(R.color.black));
                    if (cursor.getPosition() % 2 == 0) {
                        layout.setBackgroundColor(getResources().getColor(R.color.myYello));
                    } else {
                        layout.setBackgroundColor(getResources().getColor(R.color.myColor));
                    }
                }

                layout.addView(taskName);
                layout.addView(taskDate);
                layout.addView(taskPriority);

                layout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        sharedPrefManager.writeCurrentTask("title", taskNameText);
                        sharedPrefManager.writeCurrentTask("description", taskDescription);
                        sharedPrefManager.writeCurrentTask("date", taskDateText);
                        sharedPrefManager.writeCurrentTask("time", taskTimeText);
                        sharedPrefManager.writeCurrentTask("priority", taskPriorityText);
                        sharedPrefManager.writeCurrentTaskBoolean("completed", completedText);
                        sharedPrefManager.writeCurrentTaskBoolean("reminder", reminderText);
                        sharedPrefManager.writeCurrentTaskint("hour", hour);
                        Intent intent = new Intent(AllCompletedActivity.this, TaskDetailActivity.class);
                        AllCompletedActivity.this.startActivity(intent);
                        finish();
                    }
                });

                onGoingTask.addView(layout);
            } while (cursor.moveToNext());
        }

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AllCompletedActivity.this, HomeActivity.class);
                AllCompletedActivity.this.startActivity(intent);
                finish();
            }
        });
        cursor.close();

    }
    public void setDarkMode(){
        main.setBackgroundResource(R.drawable.bg_image);

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    public void setLightMode(){
        main.setBackgroundResource(R.drawable.bg_laiht);


        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }
}