package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Home extends Fragment {
    private String mParam1;
    private String mParam2;
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private SharedPrefManager sharedPrefManager;

    private TextView userName, seeAllCompletedTask, seeAllOngoingTask;

    private ImageView image, imageView;
    private Button apiBtn;
    DataBaseHelper dataBaseHelper;
    Switch mode;
    boolean modeValue = false;
    private ConstraintLayout main;


    public Home() {

    }
    public static CalenderFragment newInstance(String param1, String param2) {
        CalenderFragment fragment = new CalenderFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dataBaseHelper = new DataBaseHelper(requireContext(), "test3", null, 1);
        sharedPrefManager = SharedPrefManager.getInstance(getContext());

        checkIfAlltaskDayCompleted();
        userName = view.findViewById(R.id.user_name);
        image = view.findViewById(R.id.imageView5);
        seeAllCompletedTask = view.findViewById(R.id.see_all_completed_task);
        seeAllOngoingTask = view.findViewById(R.id.see_all_ongoing_task);
        apiBtn = view.findViewById(R.id.api_btn);
        mode = view.findViewById(R.id.switch_mode);
        main = view.findViewById(R.id.main);
        modeValue = sharedPrefManager.readMode("mode", false);
        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }

        userName.setText(sharedPrefManager.readUser("name", "No name"));
        int memojiNumber = sharedPrefManager.readMemojiUser("memoji", 1);
        switch (memojiNumber) {
            case 1:
                image.setImageResource(R.drawable.memoji1);
                break;
            case 2:
                image.setImageResource(R.drawable.memoji2);
                break;
            case 3:
                image.setImageResource(R.drawable.memoji3);
                break;
            case 4:
                image.setImageResource(R.drawable.memoji4);
                break;
            case 5:
                image.setImageResource(R.drawable.memoji5);
                break;
            case 6:
                image.setImageResource(R.drawable.memoji6);
                break;
            case 7:
                image.setImageResource(R.drawable.memoji7);
                break;
            case 8:
                image.setImageResource(R.drawable.memoji8);
                break;
            case 9:
                image.setImageResource(R.drawable.memoji9);
                break;
            case 10:
                image.setImageResource(R.drawable.memoji10);
                break;
            case 11:
                image.setImageResource(R.drawable.memoji11);
                break;
            case 12:
                image.setImageResource(R.drawable.memoji12);
                break;
            case 13:
                image.setImageResource(R.drawable.memoji13);
                break;
            case 14:
                image.setImageResource(R.drawable.memoji14);
                break;
            case 15:
                image.setImageResource(R.drawable.memoji15);
                break;
            default:
                image.setImageResource(R.drawable.memoji1);
                break;


        }

        LinearLayout completedTaskesTable = view.findViewById(R.id.completed_tasks_view);
        insertCompletedTask(completedTaskesTable);
        completedTaskesTable.requestLayout();

        LinearLayout onGoingTask = view.findViewById(R.id.ongoing_task);
        insertOnGoingTask(onGoingTask);
        onGoingTask.requestLayout();


        seeAllCompletedTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), AllCompletedActivity.class);
                Home.this.startActivity(intent);
                getActivity().finish();
            }
        });
        seeAllOngoingTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), AllOnGoingTaskActivity.class);
                Home.this.startActivity(intent);
                getActivity().finish();
            }
        });
        apiBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), APIActivity.class);
                Home.this.startActivity(intent);
                getActivity().finish();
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

        return view;
    }
    public void setDarkMode(){
        main.setBackgroundResource(R.drawable.bg_image);
        apiBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    public void setLightMode(){
        main.setBackgroundResource(R.drawable.bg_laiht);
        apiBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));


        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }
    public void insertOnGoingTask(LinearLayout onGoingTask) {
        Cursor cursor = dataBaseHelper.getFiveTaskOngoing(sharedPrefManager.readUser("email", "no email"));
        if (cursor != null && cursor.moveToFirst()) {
            do {
                LinearLayout layout = new LinearLayout(requireActivity());
                layout.setOrientation(LinearLayout.VERTICAL);

                int taskId = cursor.getInt(0);
                String taskNameText = cursor.getString(1).toString();
                String taskDescription = cursor.getString(2).toString();
                String taskDateText = cursor.getString(3).toString();
                String taskTimeText = cursor.getString(4).toString();
                String taskPriorityText = cursor.getString(5).toString();
                int completed = cursor.getInt(6);
                int reminder = cursor.getInt(7);
                boolean completedText = completed != 0;
                boolean reminderText = reminder != 0;


                TextView taskName = new TextView(requireActivity());
                TextView taskDate = new TextView(requireActivity());
                TextView taskPriority = new TextView(requireActivity());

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
                        sharedPrefManager.writeCurrentTaskInteger("task_id", taskId);
                        sharedPrefManager.writeCurrentTask("title", taskNameText);
                        sharedPrefManager.writeCurrentTask("description", taskDescription);
                        sharedPrefManager.writeCurrentTask("date", taskDateText);
                        sharedPrefManager.writeCurrentTask("time", taskTimeText);
                        sharedPrefManager.writeCurrentTask("priority", taskPriorityText);
                        sharedPrefManager.writeCurrentTaskBoolean("completed", completedText);
                        sharedPrefManager.writeCurrentTaskBoolean("reminder", reminderText);
                        Intent intent = new Intent(getActivity(), TaskDetailActivity.class);
                        Home.this.startActivity(intent);
                        getActivity().finish();
                    }
                });

                onGoingTask.addView(layout);
            } while (cursor.moveToNext());
        }else {
            TextView noTasksText = new TextView(requireActivity());
            noTasksText.setText("No onGoing Tasks Available.");
            onGoingTask.addView(noTasksText);
        }

        cursor.close();

    }

    public void insertCompletedTask(LinearLayout completedTaskesTable) {
        Cursor cursor = dataBaseHelper.getFiveTaskCompleted(sharedPrefManager.readUser("email", "no email"));

        if (cursor != null && cursor.moveToFirst()) {
            do {
                LinearLayout layout = new LinearLayout(requireActivity());
                layout.setOrientation(LinearLayout.VERTICAL);

                TextView taskName = new TextView(requireActivity());
                TextView taskDate = new TextView(requireActivity());
                TextView taskPriority = new TextView(requireActivity());
                TextView taskCompleteLabel = new TextView(requireActivity());

                int taskId = cursor.getInt(0);
                String taskNameText = cursor.getString(1).toString();
                String taskDescription = cursor.getString(2).toString();
                String taskDateText = cursor.getString(3).toString();
                String taskTimeText = cursor.getString(4).toString();
                String taskPriorityText = cursor.getString(5).toString();
                int completed = cursor.getInt(6);
                int reminder = cursor.getInt(7);
                boolean completedText = completed != 0;
                boolean reminderText = reminder != 0;


                taskName.setText(taskNameText);
                taskDate.setText("Date: " + taskDateText);
                taskPriority.setText("Priority: " + taskPriorityText);
                taskCompleteLabel.setText("Complete: " + completedText);

                // Set text styles and heights
                taskName.setTextSize(24);
                taskName.setHeight(200);
                taskName.setPadding(10, 0, 0, 0);

                taskDate.setTextSize(14);
                taskDate.setHeight(70);
                taskDate.setPadding(10, 0, 0, 0);

                taskPriority.setTextSize(14);
                taskPriority.setHeight(70);
                taskPriority.setPadding(10, 0, 0, 0);

                taskCompleteLabel.setTextSize(14);
                taskCompleteLabel.setHeight(70);
                taskCompleteLabel.setPadding(10, 0, 0, 0);
                taskCompleteLabel.setCompoundDrawablesWithIntrinsicBounds(R.drawable.compleate_icon, 0, 0, 0); // Add completion icon
                taskCompleteLabel.setCompoundDrawablePadding(10);
                taskCompleteLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.black)));

                // Dark mode / Light mode settings
                if (sharedPrefManager.readMode("mode", false)) { // If dark mode is on
                    taskName.setTextColor(getResources().getColor(R.color.white));
                    taskDate.setTextColor(getResources().getColor(R.color.white));
                    taskPriority.setTextColor(getResources().getColor(R.color.white));
                    taskCompleteLabel.setTextColor(getResources().getColor(R.color.white));
                    layout.setBackgroundColor(cursor.getPosition() % 2 == 0 ? Color.parseColor("#4ECDC4") : Color.parseColor("#FF6B6B"));
                } else {  // If light mode is on
                    taskName.setTextColor(getResources().getColor(R.color.black));
                    taskDate.setTextColor(getResources().getColor(R.color.black));
                    taskPriority.setTextColor(getResources().getColor(R.color.black));
                    taskCompleteLabel.setTextColor(getResources().getColor(R.color.black));
                    layout.setBackgroundColor(cursor.getPosition() % 2 == 0 ? getResources().getColor(R.color.myYello) : getResources().getColor(R.color.myColor));
                }

                // Add the views to the layout
                layout.addView(taskName);
                layout.addView(taskDate);
                layout.addView(taskPriority);
                layout.addView(taskCompleteLabel);

                // Set layout params and margins
                TableRow.LayoutParams tableRowParams = new TableRow.LayoutParams(350, 450);
                layout.setLayoutParams(tableRowParams);
                tableRowParams.setMargins(10, 0, 10, 0);

                layout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        sharedPrefManager.writeCurrentTaskInteger("task_id", taskId);
                        sharedPrefManager.writeCurrentTask("title", taskNameText);
                        sharedPrefManager.writeCurrentTask("description", taskDescription);
                        sharedPrefManager.writeCurrentTask("date", taskDateText);
                        sharedPrefManager.writeCurrentTask("time", taskTimeText);
                        sharedPrefManager.writeCurrentTask("priority", taskPriorityText);
                        sharedPrefManager.writeCurrentTaskBoolean("completed", completedText);
                        sharedPrefManager.writeCurrentTaskBoolean("reminder", reminderText);
                        Intent intent = new Intent(getActivity(), TaskDetailActivity.class);
                        Home.this.startActivity(intent);
                        getActivity().finish();
                    }
                });

                completedTaskesTable.addView(layout);

            } while (cursor.moveToNext());
        } else {
            TextView noTasksText = new TextView(requireActivity());
            noTasksText.setText("No Completed Tasks Available.");
            completedTaskesTable.addView(noTasksText);
        }

        cursor.close();
    }

    public void checkIfAlltaskDayCompleted(){
        Cursor cursor;
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String dateToday = dateFormat.format(calendar.getTime());

        String email = sharedPrefManager.readUser("email", "no email");

        cursor = dataBaseHelper.getSpecificDayTask(email, dateToday);
        if(cursor != null && cursor.moveToFirst()){
            while (cursor.moveToNext()){
                if(cursor.getInt(6) == 0){
                    return;
                }
            }
            Toast.makeText(getActivity(), "Congratulations you finished tasks today.", Toast.LENGTH_SHORT).show();


        }


    }
}
