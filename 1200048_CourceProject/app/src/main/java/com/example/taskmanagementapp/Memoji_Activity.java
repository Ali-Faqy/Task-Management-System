package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Memoji_Activity extends AppCompatActivity {

    private Button goBtn;
    private int selectedMemojiId = -1;
    private int selectedMemojiNumber = -1;

    private Switch mode;
    private ConstraintLayout constraintLayout;
    private SharedPrefManager sharedPrefManager;

    boolean modeValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_memoji);
        sharedPrefManager = SharedPrefManager.getInstance(this);
        mode = (Switch) findViewById(R.id.switch_mode);
        constraintLayout = findViewById(R.id.main);
        goBtn = findViewById(R.id.goBtn);
        goBtn.setEnabled(false);
        goBtn.setBackgroundColor(Color.GRAY);

        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }

        setupMemojiSelection();

        goBtn.setOnClickListener(v -> {
            if (selectedMemojiNumber != -1) {
                sharedPrefManager.writeMemojiUser("memoji", selectedMemojiNumber);

                String name = sharedPrefManager.readUser("name", "userName");
                String email = sharedPrefManager.readUser("email", "userEmail");
                String password = sharedPrefManager.readUser("password", "userPassword");
                User user = new User(name, email, password, selectedMemojiNumber);
                DataBaseHelper dataBaseHelper =new DataBaseHelper(Memoji_Activity.this,"test3",null,1);
                dataBaseHelper.insertUser(user);
                Intent intent = new Intent(Memoji_Activity.this, HomeActivity.class);
                Memoji_Activity.this.startActivity(intent);
                finish();
            } else {
                Toast.makeText(Memoji_Activity.this, "Please select a memoji", Toast.LENGTH_SHORT).show();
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
    private void setupMemojiSelection() {
        int[] memojiIds = {
                R.id.memoji1, R.id.memoji2, R.id.memoji3,
                R.id.memoji4, R.id.memoji5, R.id.memoji6,
                R.id.memoji7, R.id.memoji8, R.id.memoji9,
                R.id.memoji10, R.id.memoji11, R.id.memoji12,
                R.id.memoji13, R.id.memoji14, R.id.memoji15
        };
        for (int id : memojiIds) {
            ImageView memoji = findViewById(id);
            memoji.setOnClickListener(v -> {
                resetMemojiSelection(memojiIds);
                memoji.setBackgroundColor(Color.YELLOW);

                selectedMemojiId = id;

                goBtn.setEnabled(true);
                goBtn.setBackgroundColor(Color.parseColor("#FED36A"));

                for (int i = 0; i < memojiIds.length; i++){
                    if (selectedMemojiId == memojiIds[i]){
                        selectedMemojiNumber = i+1;
                    }
                }
            });
        }
    }

    private void resetMemojiSelection(int[] memojiIds) {
        for (int id : memojiIds) {
            ImageView memoji = findViewById(id);
            memoji.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    private void setDarkMode(){
        constraintLayout.setBackgroundResource(R.drawable.bg_image);

        // Button
        goBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        goBtn.setTextColor(getResources().getColor(R.color.black));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);
    }
    private void setLightMode(){
        constraintLayout.setBackgroundResource(R.drawable.bg_laiht);
        goBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));
        goBtn.setTextColor(getResources().getColor(R.color.white));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
}