package com.example.taskmanagementapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;


public class SearchFragment extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private ImageView iconDropdown;
    private Spinner taskDropdown;
    private FrameLayout searchBy;

    private TextView formDateBtn, toDateBtn;
    private EditText fromDate, toDate, inputSearch;
    private Button searchBtn;

    private String selectedItem = null;
    Switch mode;
    boolean modeValue;
    ConstraintLayout main;
    SharedPrefManager sharedPrefManager;
    DataBaseHelper dataBaseHelper;


    String email;

    public SearchFragment() {
    }

    public static SearchFragment newInstance(String param1, String param2) {
        SearchFragment fragment = new SearchFragment();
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
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_search, container, false);

        dataBaseHelper = new DataBaseHelper(requireContext(), "test3", null, 1);
        sharedPrefManager = SharedPrefManager.getInstance(getContext());
        email = sharedPrefManager.readUser("email", "no email");

        main = view.findViewById(R.id.main);
        formDateBtn = view.findViewById(R.id.from_date_icon);
        toDateBtn = view.findViewById(R.id.to_date_icon);
        fromDate = view.findViewById(R.id.input_date_from);
        toDate = view.findViewById(R.id.input_date_to);
        inputSearch = view.findViewById(R.id.input_search);
        searchBtn = view.findViewById(R.id.search_btn);
        searchBy = view.findViewById(R.id.search_by);
        iconDropdown = view.findViewById(R.id.icon_dropdown);
        taskDropdown = view.findViewById(R.id.task_dropdown);

        disEnableComponent();

        mode = view.findViewById(R.id.switch_mode);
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
                } else {
                    sharedPrefManager.writeMode("mode", false);
                    setDarkMode();
                    modeValue = false;

                }
            }
        });

        searchBy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (taskDropdown.getVisibility() == View.INVISIBLE) {
                    taskDropdown.setVisibility(View.VISIBLE);
                } else {
                    taskDropdown.setVisibility(View.INVISIBLE);
                }
            }
        });


        taskDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View view, int position, long id) {
                selectedItem = parentView.getItemAtPosition(position).toString();
                if(selectedItem.equals("Task Title") || selectedItem.equals("Description")){
                    inputSearch.setEnabled(true);
                }else{
                    fromDate.setEnabled(true);
                    toDate.setEnabled(true);
                    formDateBtn.setEnabled(true);
                    toDateBtn.setEnabled(true);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
            }
        });

        formDateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
                                fromDate.setText(selectedDate);
                            }
                        },
                        year, month, day
                );
                datePickerDialog.show();
            }
        });

        toDateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
                                toDate.setText(selectedDate);
                            }
                        },
                        year, month, day
                );
                datePickerDialog.show();
            }
        });

        searchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(selectedItem.isEmpty()){
                    Toast.makeText(getActivity(), "Please select a search method.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(selectedItem.equals("Task Title")){
                    getTaskBasedTitle();
                }else if(selectedItem.equals("Description")){
                    getTaskBasedDescription();
                }else if(selectedItem.equals("Slot Day")){
                    getTaskBasedslotDays();
                }
                resetFieldsAndSelection();
            }
        });

        return view;
    }
    public void disEnableComponent() {
        inputSearch.setEnabled(false);
        inputSearch.setText("");
        fromDate.setEnabled(false);
        fromDate.setText("");
        toDate.setEnabled(false);
        toDate.setText("");
        formDateBtn.setEnabled(false);
        toDateBtn.setEnabled(false);
    }

    public void resetFieldsAndSelection() {
        selectedItem = null;
        disEnableComponent();
        taskDropdown.setSelection(0);
    }

    public void getTaskBasedTitle(){
        Cursor cursor;
        String inputTitle = inputSearch.getText().toString();
        if(inputTitle.isEmpty()){
            inputSearch.setError("Enter title");
            return;
        }
        cursor = dataBaseHelper.getTasksBasedTitle(email, inputTitle);
        displayTasks(cursor);

    }
    public void getTaskBasedDescription(){
        Cursor cursor;
        String inputDescription = inputSearch.getText().toString();
        if(inputDescription.isEmpty()){
            inputSearch.setError("Enter description");
            return;
        }
        cursor = dataBaseHelper.getTasksBasedKeyWordInDescription(email, inputDescription);
        displayTasks(cursor);

    }
    public void getTaskBasedslotDays(){
        Cursor cursor;
        String fromDateInput = fromDate.getText().toString();
        String toDateInput = toDate.getText().toString();
        if(fromDateInput.isEmpty() || toDateInput.isEmpty()){
            if(fromDateInput.isEmpty()){
                fromDate.setError("Enter date");
            }
            if (toDateInput.isEmpty()){
                toDate.setError("Enter date");
            }
            return;
        }
        cursor = dataBaseHelper.getTasksBasedSlotDate(email, fromDateInput, toDateInput);
        displayTasks(cursor);

    }

    public void displayTasks(Cursor cursor){
        LinearLayout tasks = getView().findViewById(R.id.SearchedTasks);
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
                        SearchFragment.this.startActivity(intent);
                        getActivity().finish();
                    }
                });

                tasks.addView(layout);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            // Display a message if no tasks are found
            TextView noTasks = new TextView(requireContext());
            noTasks.setText("No tasks available for this date.");
            noTasks.setGravity(Gravity.CENTER);
            noTasks.setTextSize(16);
            tasks.addView(noTasks);
        }

    }

    public void setDarkMode(){
        main.setBackgroundResource(R.drawable.bg_image);

        inputSearch.setBackgroundResource(R.drawable.input_bg);
        inputSearch.setTextColor(getResources().getColor(R.color.white));
        inputSearch.setCompoundDrawableTintList(ColorStateList.valueOf(Color.parseColor("#6F8793")));

        searchBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.myYello)));

        formDateBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        formDateBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        toDateBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.black)));
        toDateBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.black)));

        fromDate.setBackgroundResource(R.drawable.input_bg);
        toDate.setBackgroundResource(R.drawable.input_bg);

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    public void setLightMode(){
        main.setBackgroundResource(R.drawable.bg_laiht);

        inputSearch.setBackgroundResource(R.drawable.input_bg_light);
        inputSearch.setTextColor(getResources().getColor(R.color.black));
        inputSearch.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        searchBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        formDateBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        formDateBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        toDateBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        toDateBtn.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));


        fromDate.setBackgroundResource(R.drawable.input_bg_light);
        toDate.setBackgroundResource(R.drawable.input_bg_light);


        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }
}