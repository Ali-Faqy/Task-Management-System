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

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    private EditText title, description, time, date;
    private TextView dateBtn, timeBtn, backBtn;
    private CheckBox reminder;
    private RadioGroup priority;
    private RadioButton low,medium,high;
    private Button addBtn;
    private String dateValue, timeValue, priorityValue;
    private boolean reminderValue;
    SharedPrefManager sharedPrefManager;
    boolean modeValue;
    Switch mode;

    private ConstraintLayout main;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_task);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        main = findViewById(R.id.main);
        title = findViewById(R.id.task_title_input);
        description = findViewById(R.id.description_input);
        time = findViewById(R.id.input_time);
        date = findViewById(R.id.input_date);
        dateBtn = findViewById(R.id.date_icon);
        timeBtn = findViewById(R.id.time_icon);
        reminder = findViewById(R.id.reminder);
        priority = findViewById(R.id.priority_group);
        backBtn = findViewById(R.id.backBtn);
        addBtn = findViewById(R.id.add_btn);
        low = findViewById(R.id.low_level);
        medium = findViewById(R.id.medium_level);
        high = findViewById(R.id.high_level);


        mode = (Switch) findViewById(R.id.switch_mode);

        medium.setChecked(true);
        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }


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
                                dateValue = selectedDate;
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
                                timeValue = selectedTime;
                                time.setText(selectedTime);
                            }
                        },
                        hour, minute,
                        true
                );

                timePickerDialog.show();
            }
        });

        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String inputTitle = title.getText().toString();
                String inputDescription = description.getText().toString();

                reminderValue = reminder.isChecked();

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
                        Toast.makeText(AddTaskActivity.this, "Choose task priority", Toast.LENGTH_SHORT).show();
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
                Tasks task = new Tasks(inputTitle, inputDescription, dateValue, timeValue, priorityValue, false, reminderValue);

                DataBaseHelper dataBaseHelper =new DataBaseHelper(AddTaskActivity.this,"test3",null,1);
                dataBaseHelper.insertTask(task, email);

                Toast.makeText(AddTaskActivity.this, "The task is added successfully", Toast.LENGTH_SHORT).show();

                title.setText("");
                description.setText("");
                date.setText("");
                time.setText("");
                low.setChecked(false);
                medium.setChecked(false);
                high.setChecked(false);
                reminder.setChecked(false);



            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AddTaskActivity.this, HomeActivity.class);
                AddTaskActivity.this.startActivity(intent);
                finish();
            }
        });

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
        addBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));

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
        addBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));


        timeBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        dateBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        timeBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        dateBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }

}