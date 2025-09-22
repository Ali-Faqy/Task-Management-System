package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TableRow;
import android.widget.TextView;
import java.util.List;

public class APIActivity extends AppCompatActivity {

    Button button;
    TextView backBtn;
    LinearLayout linearLayout;
    boolean modeValue;
    Switch mode;
    SharedPrefManager sharedPrefManager;
    ConstraintLayout main;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_apiactivity);
        setProgress(false);
        sharedPrefManager = SharedPrefManager.getInstance(this);
        mode = (Switch) findViewById(R.id.switch_mode);
        main = findViewById(R.id.main);
        backBtn = findViewById(R.id.Back);
        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }

        linearLayout = (LinearLayout) findViewById(R.id.api_tasks_view);
        button = (Button) findViewById(R.id.button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ConnectionAsyncTask connectionAsyncTask = new ConnectionAsyncTask(APIActivity.this);

                connectionAsyncTask.execute("https://mocki.io/v1/59096e29-c92d-4d0b-a6cb-d480f733b6d3");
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

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(APIActivity.this, HomeActivity.class);
                APIActivity.this.startActivity(intent);
                finish();
            }
        });

    }

    public void setButtonText(String text) {
        button.setText(text);
    }
    public void fillTasks(List<Tasks> tasks) {
        linearLayout.removeAllViews();
        for (int i = 0; i < tasks.size(); i++) {
            LinearLayout linearLayout1 = new LinearLayout(this);
            linearLayout1.setOrientation(LinearLayout.VERTICAL);

            String taskNameText = tasks.get(i).getTitle().toString();
            String taskDescription = tasks.get(i).getDescription().toString();
            String taskDateText = tasks.get(i).getDueDate().toString();
            String taskTimeText = tasks.get(i).getDueTime().toString();
            String taskPriorityText = tasks.get(i).getPriorityLevel().toString();
            Boolean completed = tasks.get(i).isCompletionStatus();
            Boolean reminder = tasks.get(i).isReminder();;
            boolean completedText = completed;
            boolean reminderText = reminder;


            TextView taskName = new TextView(this);
            TextView taskDate = new TextView(this);
            TextView taskPriority = new TextView(this);

            linearLayout1.setBackgroundColor(getResources().getColor(R.color.myColor));
            TableRow.LayoutParams tableRowParams = new TableRow.LayoutParams(
                    TableRow.LayoutParams.MATCH_PARENT,
                    250
            );
            linearLayout1.setLayoutParams(tableRowParams);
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
                if (i % 2 == 0) {
                    linearLayout1.setBackgroundColor(Color.parseColor("#4ECDC4"));
                } else {
                    linearLayout1.setBackgroundColor(Color.parseColor("#FF6B6B"));
                }
            } else {
                taskName.setTextColor(getResources().getColor(R.color.black));
                taskDate.setTextColor(getResources().getColor(R.color.black));
                taskPriority.setTextColor(getResources().getColor(R.color.black));
                if (i % 2 == 0) {
                    linearLayout1.setBackgroundColor(getResources().getColor(R.color.myYello));
                } else {
                    linearLayout1.setBackgroundColor(getResources().getColor(R.color.myColor));
                }
            }

            linearLayout1.addView(taskName);
            linearLayout1.addView(taskDate);
            linearLayout1.addView(taskPriority);

            linearLayout1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    sharedPrefManager.writeCurrentTask("title", taskNameText);
                    sharedPrefManager.writeCurrentTask("description", taskDescription);
                    sharedPrefManager.writeCurrentTask("date", taskDateText);
                    sharedPrefManager.writeCurrentTask("time", taskTimeText);
                    sharedPrefManager.writeCurrentTask("priority", taskPriorityText);
                    sharedPrefManager.writeCurrentTaskBoolean("completed", completedText);
                    sharedPrefManager.writeCurrentTaskBoolean("reminder", reminderText);
                    Intent intent = new Intent(APIActivity.this, TaskDetialedApiActivity.class);
                    APIActivity.this.startActivity(intent);
                    finish();
                }
            });

            linearLayout.addView(linearLayout1);
        }
    }
    public void setProgress(boolean progress) {
        ProgressBar progressBar = (ProgressBar)
                findViewById(R.id.progressBar);
        if (progress) {
            progressBar.setVisibility(View.VISIBLE);
        } else {
            progressBar.setVisibility(View.GONE);
        }
    }

    public void setDarkMode(){
        main.setBackgroundResource(R.drawable.bg_image);
//        button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    public void setLightMode(){
        main.setBackgroundResource(R.drawable.bg_laiht);
//        button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));


        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }
}