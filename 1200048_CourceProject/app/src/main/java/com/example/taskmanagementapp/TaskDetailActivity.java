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

public class TaskDetailActivity extends AppCompatActivity {

    private EditText title, description, time, date;
    private TextView dateBtn, timeBtn, backBtn, editIcon;
    private CheckBox reminder, completed;
    private RadioGroup priority;
    private RadioButton low,medium,high;
    private Button editBtn;
    private String dateValue, timeValue, priorityValue;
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
        setContentView(R.layout.activity_task_detail);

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
        priority = findViewById(R.id.priority_group);
        backBtn = findViewById(R.id.btn_back);
        editBtn = findViewById(R.id.add_btn);
        low = findViewById(R.id.low_level);
        medium = findViewById(R.id.medium_level);
        high = findViewById(R.id.high_level);
        mode = (Switch) findViewById(R.id.switch_mode);
        editIcon = findViewById(R.id.edit_btn);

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
                Intent intent = new Intent(TaskDetailActivity.this, HomeActivity.class);
                TaskDetailActivity.this.startActivity(intent);
                finish();
            }
        });
        editIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enableComponent(true);
            }
        });

        dateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get the current date
                final Calendar calendar = Calendar.getInstance();
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int selectedYear, int selectedMonth, int selectedDay) {
                                String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                                dateText = selectedDate;
                                date.setText(selectedDate);
                            }
                        },
                        year, month, day
                );
                datePickerDialog.show();
            }
        });

        timeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final Calendar calendar = Calendar.getInstance();
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);

                TimePickerDialog timePickerDialog = new TimePickerDialog(
                        view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int selectedHour, int selectedMinute) {
                                // Do something with the selected time
                                String selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
                                timeText = selectedTime;
                                time.setText(selectedTime);
                            }
                        },
                        hour, minute,
                        true
                );

                timePickerDialog.show();
            }
        });

        editBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String inputTitle = title.getText().toString();
                String inputDescription = description.getText().toString();

                reminderValue = reminder.isChecked();
                completedValue = completed.isChecked();
                if(low.isChecked()){
                    priorityValue = "low";
                }
                if(medium.isChecked()){
                    priorityValue = "medium";
                }
                if(high.isChecked()){
                    priorityValue = "high";
                }

                if (inputTitle == null || inputTitle.isEmpty() ||
                        inputDescription == null || inputDescription.isEmpty() ||
                        priorityValue == null || priorityValue.isEmpty() ||
                        dateValue == null || dateValue.isEmpty() ||
                        timeValue == null || timeValue.isEmpty()) {

                    if (inputTitle == null || inputTitle.isEmpty()) {
                        title.setError("You must enter task title");
                    }
                    if (inputDescription == null || inputDescription.isEmpty()) {
                        description.setError("You must enter task description");
                    }
                    if (priorityValue == null || priorityValue.isEmpty()) {
                        Toast.makeText(TaskDetailActivity.this, "Choose task priority", Toast.LENGTH_SHORT).show();
                    }
                    if (dateValue == null || dateValue.isEmpty()) {
                        date.setError("You must enter task date");
                    }
                    if (timeValue == null || timeValue.isEmpty()) {
                        time.setError("You must enter task time");
                    }
                    return;
                }


                String email = sharedPrefManager.readUser("email", "No email");
                Tasks task = new Tasks(inputTitle, inputDescription, dateValue, timeValue, priorityValue, completedValue, reminderValue);

                DataBaseHelper dataBaseHelper =new DataBaseHelper(TaskDetailActivity.this,"test3",null,1);
                dataBaseHelper.editTask(taskId, task);

                Toast.makeText(TaskDetailActivity.this, "The task is edited successfully", Toast.LENGTH_SHORT).show();



            }
        });

    }

    public void setDarkMode(){
        main.setBackgroundResource(R.drawable.bg_image);
        backBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        editIcon.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));
        title.setBackgroundResource(R.drawable.input_bg);
        description.setBackgroundResource(R.drawable.input_bg);
        date.setBackgroundResource(R.drawable.input_bg);
        time.setBackgroundResource(R.drawable.input_bg);
        title.setTextColor(getResources().getColor(R.color.white));
        description.setTextColor(getResources().getColor(R.color.white));
        date.setTextColor(getResources().getColor(R.color.white));
        time.setTextColor(getResources().getColor(R.color.white));
        editBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));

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

        editIcon.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));
        title.setBackgroundResource(R.drawable.input_bg_light);
        description.setBackgroundResource(R.drawable.input_bg_light);
        date.setBackgroundResource(R.drawable.input_bg_light);
        time.setBackgroundResource(R.drawable.input_bg_light);
        title.setTextColor(getResources().getColor(R.color.black));
        description.setTextColor(getResources().getColor(R.color.black));
        date.setTextColor(getResources().getColor(R.color.black));
        time.setTextColor(getResources().getColor(R.color.black));
        editBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));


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

        dateValue = dateText;
        timeValue = timeText;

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
        editBtn.setEnabled(value);
        completed.setEnabled(value);

    }
}