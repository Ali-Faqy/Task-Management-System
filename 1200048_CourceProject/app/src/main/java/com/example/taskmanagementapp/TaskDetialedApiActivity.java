package com.example.taskmanagementapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class TaskDetialedApiActivity extends AppCompatActivity {

    private EditText title, description, time, date;
    private TextView dateBtn, timeBtn, backBtn;
    private CheckBox reminder, completed;
    private RadioButton low,medium,high;
    SharedPrefManager sharedPrefManager;
    boolean modeValue;
    Switch mode;

    ConstraintLayout main;
    String titleText, descriptionText, dateText, timeText, priorityText;
    int taskId;
    boolean reminderValue, completedValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_task_detialed_api);

        sharedPrefManager = SharedPrefManager.getInstance(this);

        main = findViewById(R.id.main);
        title = findViewById(R.id.task_title_input);
        description = findViewById(R.id.description_input);
        time = findViewById(R.id.input_time);
        date = findViewById(R.id.input_date);
        dateBtn = findViewById(R.id.date_icon);
        timeBtn = findViewById(R.id.time_icon);
        reminder = findViewById(R.id.reminder);
        completed = findViewById(R.id.completed);
        backBtn = findViewById(R.id.btn_back);
        low = findViewById(R.id.low_level);
        medium = findViewById(R.id.medium_level);
        high = findViewById(R.id.high_level);
        mode = (Switch) findViewById(R.id.switch_mode);

        titleText = sharedPrefManager.readCurrentTask("title", "No title");
        descriptionText = sharedPrefManager.readCurrentTask("description", "No description");
        dateText = sharedPrefManager.readCurrentTask("date", "No date");
        timeText = sharedPrefManager.readCurrentTask("time", "No time");
        priorityText = sharedPrefManager.readCurrentTask("priority", "No priority");
        reminderValue = sharedPrefManager.readCurrentTaskBoolean("reminder", false);
        completedValue = sharedPrefManager.readCurrentTaskBoolean("completed", false);
        taskId = sharedPrefManager.readCurrentTaskInteger("task_id", -1);
        setTaskInfo();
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
                Intent intent = new Intent(TaskDetialedApiActivity.this, APIActivity.class);
                TaskDetialedApiActivity.this.startActivity(intent);
                finish();
            }
        });





    }
    public void setDarkMode(){
        main.setBackgroundResource(R.drawable.bg_image);
        backBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        title.setBackgroundResource(R.drawable.input_bg);
        description.setBackgroundResource(R.drawable.input_bg);
        date.setBackgroundResource(R.drawable.input_bg);
        time.setBackgroundResource(R.drawable.input_bg);
        title.setTextColor(getResources().getColor(R.color.white));
        description.setTextColor(getResources().getColor(R.color.white));
        date.setTextColor(getResources().getColor(R.color.white));
        time.setTextColor(getResources().getColor(R.color.white));

        timeBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        dateBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        timeBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.black)));
        dateBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.black)));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    public void setLightMode(){
        main.setBackgroundResource(R.drawable.bg_laiht);
        backBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        title.setBackgroundResource(R.drawable.input_bg_light);
        description.setBackgroundResource(R.drawable.input_bg_light);
        date.setBackgroundResource(R.drawable.input_bg_light);
        time.setBackgroundResource(R.drawable.input_bg_light);
        title.setTextColor(getResources().getColor(R.color.black));
        description.setTextColor(getResources().getColor(R.color.black));
        date.setTextColor(getResources().getColor(R.color.black));
        time.setTextColor(getResources().getColor(R.color.black));


        timeBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        dateBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        timeBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        dateBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }
    private void setTaskInfo(){
        title.setText(titleText);
        description.setText(descriptionText);
        date.setText(dateText);
        time.setText(timeText);


        reminder.setChecked(reminderValue);
        completed.setChecked(completedValue);
        if (priorityText.equalsIgnoreCase("low")) {
            low.setChecked(true);
        } else if (priorityText.equalsIgnoreCase("medium")) {
            medium.setChecked(true);
        } else if (priorityText.equalsIgnoreCase("high")) {
            high.setChecked(true);
        }
        enableComponent(false);
    }
    private void enableComponent(boolean value){
        title.setEnabled(value);
        description.setEnabled(value);
        date.setEnabled(value);
        dateBtn.setEnabled(value);
        time.setEnabled(value);
        timeBtn.setEnabled(value);
        reminder.setEnabled(value);
        low.setEnabled(value);
        medium.setEnabled(value);
        high.setEnabled(value);
        completed.setEnabled(value);

    }
}