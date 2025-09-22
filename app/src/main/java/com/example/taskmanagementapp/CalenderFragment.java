package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class CalenderFragment extends Fragment {

    private RecyclerView recyclerView;
    private CalendarAdapter calendarAdapter;
    private ArrayList<String> daysList = new ArrayList<>();
    private Calendar calendar;
    private TextView dateMonth;
    private TextView previousMonthBtn, nextMonthBtn;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;
    private int selectedDay = -1;
    SharedPrefManager sharedPrefManager;
    DataBaseHelper dataBaseHelper;
    Switch mode;
    boolean modeValue;
    ConstraintLayout main;

    public CalenderFragment() {
        // Required empty public constructor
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calender, container, false);
        dataBaseHelper = new DataBaseHelper(requireContext(), "test3", null, 1);
        sharedPrefManager = SharedPrefManager.getInstance(getContext());

        main = view.findViewById(R.id.main);
        dateMonth = view.findViewById(R.id.date_month);
        previousMonthBtn = view.findViewById(R.id.previous_month_btn);
        nextMonthBtn = view.findViewById(R.id.next_month_btn);
        recyclerView = view.findViewById(R.id.recycler_view_calendar);
        calendar = Calendar.getInstance();
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);

        calendarAdapter = new CalendarAdapter(daysList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerView.setAdapter(calendarAdapter);
        mode = view.findViewById(R.id.switch_mode);
        modeValue = sharedPrefManager.readMode("mode", false);
        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);
        }
        updateMonth();

        previousMonthBtn.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, -1); // Move to the previous month
            calendar.set(Calendar.DAY_OF_MONTH, 1); // Reset to the first day of the month
            updateMonth();
        });

        nextMonthBtn.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, 1); // Move to the next month
            calendar.set(Calendar.DAY_OF_MONTH, 1); // Reset to the first day of the month
            updateMonth();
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
        previousMonthBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        nextMonthBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));


        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    public void setLightMode(){
        main.setBackgroundResource(R.drawable.bg_laiht);
        previousMonthBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));
        nextMonthBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));


        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }
    private void displayTasks(String date) {
        LinearLayout dayTasks = getView().findViewById(R.id.allOngoingTasks);
        dayTasks.removeAllViews();

        Cursor cursor = dataBaseHelper.getSpecificDayTask(sharedPrefManager.readUser("email", "no email"), date);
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
                        CalenderFragment.this.startActivity(intent);
                        getActivity().finish();
                    }
                });

                dayTasks.addView(layout);
            } while (cursor.moveToNext());
        cursor.close();
        } else {
            // Display a message if no tasks are found
            TextView noTasks = new TextView(requireContext());
            noTasks.setText("No tasks available for this date.");
            noTasks.setGravity(Gravity.CENTER);
            noTasks.setTextSize(16);
            dayTasks.addView(noTasks);
        }
    }
    private void updateMonth() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        dateMonth.setText(sdf.format(calendar.getTime())); // Update the displayed month

        daysList.clear(); // Clear the current days
        calendar.set(Calendar.DAY_OF_MONTH, 1); // Start from the first day of the month

        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int i = 1; i <= daysInMonth; i++) {
            Calendar tempCalendar = (Calendar) calendar.clone();
            tempCalendar.set(Calendar.DAY_OF_MONTH, i);
            SimpleDateFormat dayNameFormat = new SimpleDateFormat("EEE", Locale.getDefault());
            String dayName = dayNameFormat.format(tempCalendar.getTime());

            daysList.add(i + " - " + dayName); // Add day number and day name
        }

        calendar.set(Calendar.DAY_OF_MONTH, 1); // Reset to the first day
        calendarAdapter.notifyDataSetChanged();
    }



    public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.DayViewHolder> {

        private ArrayList<String> daysList;

        public CalendarAdapter(ArrayList<String> daysList) {
            this.daysList = daysList;
        }

        @Override
        public DayViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            // Inflate the layout for each day item
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_day, parent, false);
            return new DayViewHolder(view);
        }

        @Override
        public void onBindViewHolder(DayViewHolder holder, int position) {
            // Get the day number and day name
            Calendar dayCalendar = (Calendar) calendar.clone();
            dayCalendar.set(Calendar.DAY_OF_MONTH, position + 1);
            SimpleDateFormat dayNameFormat = new SimpleDateFormat("EEE", Locale.getDefault());
            String dayName = dayNameFormat.format(dayCalendar.getTime());

            String dayText = (position + 1) + "\n" + dayName; // e.g., "1 - Mon"
            holder.dayTextView.setText(dayText);

            // If this is the selected day, set the background color to yellow
            if (selectedDay != -1 && (position + 1) == selectedDay) {
                holder.dayTextView.setBackgroundColor(getResources().getColor(R.color.myYello));
                holder.dayTextView.setTextColor(getResources().getColor(R.color.black));
            } else {
                holder.dayTextView.setBackgroundColor(getResources().getColor(R.color.myColor1));
                holder.dayTextView.setTextColor(getResources().getColor(R.color.white));
            }

            // Set up a click listener to change the selected day
            holder.itemView.setOnClickListener(v -> {
                selectedDay = position + 1;  // Set the selected day

                // Calculate the selected date
                Calendar selectedCalendar = (Calendar) calendar.clone();
                selectedCalendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                String selectedDate = sdf.format(selectedCalendar.getTime());

                // Log the selected date
                Log.d("SelectedDate", "Selected Date: " + selectedDate);

                // Clear displayed tasks and display tasks for the selected day
                displayTasks(selectedDate);

                // Refresh the RecyclerView
                notifyDataSetChanged();
            });
        }


        @Override
        public int getItemCount() {
            return daysList.size();
        }

        public class DayViewHolder extends RecyclerView.ViewHolder {

            TextView dayTextView;

            public DayViewHolder(View itemView) {
                super(itemView);
                // Initialize the TextView for displaying the day
                dayTextView = itemView.findViewById(R.id.dayText);
            }
        }

    }

}
