package com.example.taskmanagementapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private static final String MY_CHANNEL_ID = "my_chanel_1";
    private static final String MY_CHANNEL_NAME = "My channel";
    private static final int NOTIFICATION_ID = 123;
    private static final String NOTIFICATION_TITLE = "Task Deadline";
    private SharedPrefManager sharedPrefManager;
    String name, email, password;
    private ConstraintLayout Main, home, calender, addTask, search, logOut, navBar;
    private FrameLayout addTaskActivity, searchBy;
    private TextView homeLabel, calenderLabel, searchLabel, logOutLabel;
    private ImageView addTaskLabel, iconDropdown;
    boolean modeValue;

    private String currentFragmentTag;


    private boolean isTransactionInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        name = sharedPrefManager.readUser("name", "userName");
        email = sharedPrefManager.readUser("email", "userEmail");
        password = sharedPrefManager.readUser("password", "userPassword");

        Main = findViewById(R.id.main);
        navBar = findViewById(R.id.nav_bar);
        home = findViewById(R.id.home_page);
        calender = findViewById(R.id.calender_page);
        addTask = findViewById(R.id.add_task_page);
        search = findViewById(R.id.seach_page);
        logOut = findViewById(R.id.logout_page);

        homeLabel = findViewById(R.id.home_activity);
        calenderLabel = findViewById(R.id.calebder_activity);
        searchLabel = findViewById(R.id.search_activity);
        logOutLabel = findViewById(R.id.logout_activity);
        addTaskActivity = findViewById(R.id.add_task_activity);

        addTaskLabel = findViewById(R.id.add_icon);

        sendNotification(email);
        final Home homeFragment = new Home();
        final CalenderFragment calenderFragment = new CalenderFragment();
        final SearchFragment searchFragment = new SearchFragment();
        final LogOutAndProfileFragment logOutAndProfileFragment = new LogOutAndProfileFragment();
        final FragmentManager fragmentManager = getSupportFragmentManager();


        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.fragments_view, homeFragment, "HomeFrag");
        fragmentTransaction.add(R.id.fragments_view, calenderFragment, "CalenderFrag");
        fragmentTransaction.add(R.id.fragments_view, searchFragment, "SearchFrag");
        fragmentTransaction.add(R.id.fragments_view, logOutAndProfileFragment, "LogOutFrag");
        currentFragmentTag =sharedPrefManager.readCurrentFragment("Frag", "HomeFrag");
        if (currentFragmentTag.equals("HomeFrag")){
            fragmentTransaction.detach(calenderFragment);
            fragmentTransaction.detach(searchFragment);
            fragmentTransaction.detach(logOutAndProfileFragment);
            fragmentTransaction.attach(homeFragment);
        }else if(currentFragmentTag.equals("CalenderFrag")){
            fragmentTransaction.detach(homeFragment);
            fragmentTransaction.detach(searchFragment);
            fragmentTransaction.detach(logOutAndProfileFragment);
            fragmentTransaction.attach(calenderFragment);
        } else if (currentFragmentTag.equals("SearchFrag")) {
            fragmentTransaction.detach(calenderFragment);
            fragmentTransaction.detach(homeFragment);
            fragmentTransaction.detach(logOutAndProfileFragment);
            fragmentTransaction.attach(searchFragment);
        }else {
            fragmentTransaction.detach(calenderFragment);
            fragmentTransaction.detach(searchFragment);
            fragmentTransaction.detach(homeFragment);
            fragmentTransaction.attach(logOutAndProfileFragment);
        }
        fragmentTransaction.commit();

        modeValue = sharedPrefManager.readMode("mode", false);
        if (modeValue) {
            setLightMode();
        } else {
            setDarkMode();
        }
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                performFragmentTransaction(homeFragment, calenderFragment, searchFragment, logOutAndProfileFragment);
                currentFragmentTag = "HomeFrag";
                sharedPrefManager.writeCurrentFragment("Frag", "HomeFrag");

            }
        });

        calender.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                performFragmentTransaction(calenderFragment, homeFragment, searchFragment, logOutAndProfileFragment);
                currentFragmentTag = "CalenderFrag";
                sharedPrefManager.writeCurrentFragment("Frag", "CalenderFrag");


            }
        });

        addTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(HomeActivity.this, AddTaskActivity.class);
                HomeActivity.this.startActivity(intent);
                finish();

            }
        });

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                performFragmentTransaction(searchFragment, homeFragment, calenderFragment, logOutAndProfileFragment);
                currentFragmentTag = "SearchFrag";
                sharedPrefManager.writeCurrentFragment("Frag", "SearchFrag");


            }
        });

        logOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                performFragmentTransaction(logOutAndProfileFragment, homeFragment, calenderFragment, searchFragment);
                currentFragmentTag = "LogOutFrag";
                sharedPrefManager.writeCurrentFragment("Frag", "LogOutFrag");

            }
        });


    }

    private void performFragmentTransaction(Fragment fragmentToAttach, Fragment... fragmentsToDetach) {
        if (isTransactionInProgress) return;

        isTransactionInProgress = true;

        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();

        for (Fragment fragment : fragmentsToDetach) {
            fragmentTransaction.detach(fragment);
        }

        fragmentTransaction.attach(fragmentToAttach);
        fragmentTransaction.commit();

        isTransactionInProgress = false;

        boolean currentMode = sharedPrefManager.readMode("mode", false);
        updateMode(currentMode);
    }
    public void updateMode(boolean isDarkMode) {
        if (isDarkMode) {
            setDarkMode();
        } else {
            setLightMode();
        }
    }

    private void setDarkMode() {
        Main.setBackgroundResource(R.drawable.bg_image);
        navBar.setBackgroundResource(R.drawable.nav_bar_bg_dark);

        // Labels
        homeLabel.setTextColor(getResources().getColor(R.color.myYello));
        calenderLabel.setTextColor(getResources().getColor(R.color.myYello));
        searchLabel.setTextColor(getResources().getColor(R.color.myYello));
        logOutLabel.setTextColor(getResources().getColor(R.color.myYello));
        addTaskActivity.setBackgroundColor(ContextCompat.getColor(this, R.color.myYello));

        homeLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.myYello)));
        calenderLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.myYello)));
        searchLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.myYello)));
        logOutLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.myYello)));

    }

    private void setLightMode() {
        Main.setBackgroundResource(R.drawable.bg_laiht);
        navBar.setBackgroundResource(R.drawable.nav_bar_bg_light);

        // Labels
        homeLabel.setTextColor(getResources().getColor(R.color.Grey));
        calenderLabel.setTextColor(getResources().getColor(R.color.Grey));
        searchLabel.setTextColor(getResources().getColor(R.color.Grey));
        logOutLabel.setTextColor(getResources().getColor(R.color.Grey));
        addTaskActivity.setBackgroundColor(ContextCompat.getColor(this, R.color.Grey));

        homeLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));
        calenderLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));
        searchLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));
        logOutLabel.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));

    }

    public void sendNotification(String email) {
        DataBaseHelper dataBaseHelper = new DataBaseHelper(HomeActivity.this, "test3", null, 1);
        Cursor cursor = dataBaseHelper.getAllTaskOngoing(email);
        if (cursor != null && cursor.moveToFirst()) {
            SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd/MM/yyy HH:mm", Locale.getDefault());
            Date currentTime = new Date();

            while (cursor.moveToNext()) {
                String dueDate = cursor.getString(3);
                String dueTime = cursor.getString(4);
                String taskTitle = cursor.getString(1);
                int reminder = cursor.getInt(7);

                if (reminder == 1) {
                    try {
                        Date taskDeadline = dateTimeFormat.parse(dueDate + " " + dueTime);

                        if (taskDeadline != null && (taskDeadline.getTime() - currentTime.getTime()) <= 24 * 60 * 60 * 1000) {
                            createNotification("Task Reminder", "You have a task ("+ taskTitle + " )deadline within 24 hours.");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        if (cursor != null) {
            cursor.close();
        }
    }
    private void createNotificationChannel() {
        int importance = NotificationManager.IMPORTANCE_DEFAULT;
        NotificationChannel channel = new NotificationChannel(MY_CHANNEL_ID,
                MY_CHANNEL_NAME, importance);
        NotificationManager notificationManager =
                getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
        }
    }

    public void createNotification(String title, String body) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,0,intent, PendingIntent.FLAG_IMMUTABLE);
        createNotificationChannel();
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this,
                MY_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent);
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }


}
