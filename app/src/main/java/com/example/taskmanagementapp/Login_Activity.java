package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import android.text.InputType;
import java.io.Serializable;

public class Login_Activity extends AppCompatActivity {

    EditText inputEmail, inputPassword;
    TextView viewingPassword, signupText, formError, emailLabel, passwordLabel, signInLabel;
    Button loginBtn;
    CheckBox rememberMe;
    Switch mode;
    ImageView imageView;
    ConstraintLayout constraintLayout;
    SharedPrefManager sharedPrefManager;
    Boolean rememberState;
    boolean modeValue;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ModeState.isView = false;

        sharedPrefManager = SharedPrefManager.getInstance(this);

        inputEmail = (EditText) findViewById(R.id.input_Email);
        inputPassword = (EditText) findViewById(R.id.password);
        viewingPassword = (TextView) findViewById(R.id.viewing_password);
        rememberMe = (CheckBox) findViewById(R.id.remember_checkbox);
        loginBtn = (Button) findViewById(R.id.loginBtn);
        signupText = (TextView) findViewById(R.id.signupText);
        formError = (TextView) findViewById(R.id.form_error);
        mode = (Switch) findViewById(R.id.switch_mode);
        emailLabel = findViewById(R.id.FName_label);
        passwordLabel = findViewById(R.id.password_label);
        signInLabel = findViewById(R.id.Confirm_password_label);
        constraintLayout = findViewById(R.id.main);
        imageView = findViewById(R.id.imageView2);

        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }

        rememberState = sharedPrefManager.readRemember("value", false);
        if(rememberState){
            inputEmail.setText(sharedPrefManager.readUser("email", "No email"));
            inputPassword.setText(sharedPrefManager.readUser("password", "No Password"));
            rememberMe.setChecked(true);
        }

        sharedPrefManager.writeCurrentFragment("Frag","HomeFrag");
        signupText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Login_Activity.this, Register_Activity.class);
                Login_Activity.this.startActivity(intent);
                finish();
            }
        });

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = inputEmail.getText().toString();
                String password = inputPassword.getText().toString();

                DataBaseHelper dataBaseHelper =new DataBaseHelper(Login_Activity.this,"test3",null,1);

                if (email.isEmpty() || password.isEmpty()){
                    if(email.isEmpty()){
                        inputEmail.setError("Email is required.");
                    }
                    if(password.isEmpty()){
                        inputPassword.setError("Password is required.");
                    }
                    return;
                }

                Cursor cursor = dataBaseHelper.isPasswordAndEmailCorrect(email, password);
                if(cursor != null && cursor.moveToFirst()){
                    if(sharedPrefManager.readMode("mode", false)){
                        inputEmail.setBackgroundResource(R.drawable.input_bg_light);
                        inputPassword.setBackgroundResource(R.drawable.input_bg_light);
                    }else{
                        inputEmail.setBackgroundResource(R.drawable.input_bg);
                        inputPassword.setBackgroundResource(R.drawable.input_bg);
                    }
                    formError.setText("");

                    String userEmail = cursor.getString(0).toString();
                    String userName = cursor.getString(1).toString();
                    String userPassword = cursor.getString(2).toString();
                    int userMomojiNo = cursor.getInt(3);
                    User user = new User(userName, userEmail, userPassword, userMomojiNo);

                    if(rememberMe.isChecked()){
                        sharedPrefManager.writeRemember("value" ,true);

                    }else{
                        sharedPrefManager.writeRemember("value" ,false);
                    }
                    sharedPrefManager.writeUser("name", userName);
                    sharedPrefManager.writeUser("email", userEmail);
                    sharedPrefManager.writeUser("password", userPassword);
                    sharedPrefManager.writeMemojiUser("memoji", userMomojiNo);

                    Intent intent = new Intent(Login_Activity.this, HomeActivity.class);
                    Login_Activity.this.startActivity(intent);
                    finish();

                }else{
                    if(!sharedPrefManager.readMode("mode", false)){
                        inputEmail.setBackgroundResource(R.drawable.error_input_bg);
                        inputPassword.setBackgroundResource(R.drawable.error_input_bg);
                    }else{
                        inputEmail.setBackgroundResource(R.drawable.error_input_bg_light);
                        inputPassword.setBackgroundResource(R.drawable.error_input_bg_light);
                    }
                    formError.setText("Invalid username or password");
                }
            }
        });

        viewingPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(ModeState.isView){
                    inputPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    viewingPassword.setBackgroundResource(R.drawable.hide_icon);
                    ModeState.isView = !ModeState.isView;
                }else{
                    inputPassword.setInputType(InputType.TYPE_CLASS_TEXT);
                    viewingPassword.setBackgroundResource(R.drawable.view_icon);
                    ModeState.isView = !ModeState.isView;
                }
                inputPassword.setSelection(inputPassword.getText().length());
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
    private void setDarkMode(){
        // Background
        constraintLayout.setBackgroundResource(R.drawable.bg_image);

        // Image view
        imageView.setImageResource(R.drawable.daytask_image);

        // Labels
        emailLabel.setTextColor(Color.parseColor("#8CAAB9"));
        passwordLabel.setTextColor(Color.parseColor("#8CAAB9"));
        signInLabel.setTextColor(Color.parseColor("#8CAAB9"));

        // Input Field
        // Email
        inputEmail.setBackgroundResource(R.drawable.input_bg);
        inputEmail.setTextColor(getResources().getColor(R.color.white));
        inputEmail.setHintTextColor(Color.parseColor("#808080"));
        inputEmail.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // Password
        inputPassword.setBackgroundResource(R.drawable.input_bg);
        inputPassword.setTextColor(getResources().getColor(R.color.white));
        inputPassword.setHintTextColor(Color.parseColor("#808080"));
        inputPassword.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // View password icon
        viewingPassword.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));

        // Check boxCheck
        rememberMe.setTextColor(Color.parseColor("#8CAAB9"));
        rememberMe.setButtonTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // Button
        loginBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        loginBtn.setTextColor(getResources().getColor(R.color.black));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);


    }

    private void setLightMode(){
        // Background
        constraintLayout.setBackgroundResource(R.drawable.bg_laiht);

        // Image view
        imageView.setImageResource(R.drawable.day_task_logo);

        // Labels
        emailLabel.setTextColor(Color.parseColor("#FFFFFF"));
        passwordLabel.setTextColor(Color.parseColor("#FFFFFF"));
        signInLabel.setTextColor(Color.parseColor("#FFFFFF"));

        // Input Field
        // Email
        inputEmail.setBackgroundResource(R.drawable.input_bg_light);
        inputEmail.setTextColor(getResources().getColor(R.color.black));
        inputEmail.setBackgroundTintList(ColorStateList.valueOf(Color.argb(128, 255, 255, 255)));
        inputEmail.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Password
        inputPassword.setBackgroundResource(R.drawable.input_bg_light);
        inputPassword.setTextColor(getResources().getColor(R.color.black));
        inputPassword.setBackgroundTintList(ColorStateList.valueOf(Color.argb(128, 255, 255, 255)));
        inputPassword.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // View password icon
        viewingPassword.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Check boxCheck
        rememberMe.setTextColor(Color.parseColor("#FFFFFF"));
        rememberMe.setButtonTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // LogIn Btn
        loginBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));
        loginBtn.setTextColor(getResources().getColor(R.color.white));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);

    }
}