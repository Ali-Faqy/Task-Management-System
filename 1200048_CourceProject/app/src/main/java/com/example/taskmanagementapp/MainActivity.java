package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Button startBtn;
    Switch mode;
    ConstraintLayout constraintLayout;
    SharedPrefManager sharedPrefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        sharedPrefManager = SharedPrefManager.getInstance(this);

        sharedPrefManager.writeMode("mode", false); // Dark mode

        startBtn = (Button) findViewById(R.id.startBtn);
        mode = (Switch) findViewById(R.id.switch_mode);
        constraintLayout = findViewById(R.id.main);

        boolean modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }

        startBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, Login_Activity.class);
                MainActivity.this.startActivity(intent);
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
                } else { //Dark Mode
                    sharedPrefManager.writeMode("mode", false);
                    setDarkMode();

                }
            }
        });
    }
    private void setDarkMode(){
        constraintLayout.setBackgroundResource(R.drawable.bg_image);
        startBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        startBtn.setTextColor(getResources().getColor(R.color.black));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    private void setLightMode(){
        constraintLayout.setBackgroundResource(R.drawable.bg_laiht);
        startBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));
        startBtn.setTextColor(getResources().getColor(R.color.white));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);

    }
}