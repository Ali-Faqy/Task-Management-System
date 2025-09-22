package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.regex.Pattern;

public class Register_Activity extends AppCompatActivity {

    private EditText FName, SName, email, password, confirmPassword;
    private TextView errorFName, errorSName, errorEmail, errorPassword, errorConfirmPassword,loginText,
    fNameLabel, sNameLabel, emailLabel, passwordLabel, confirmPasswordLabel, logInLabel, viewingPassword, viewingConfirmPassword;
    private Button signupBtn;

    Switch mode;

    ImageView imageView;
    ConstraintLayout constraintLayout;
    SharedPrefManager sharedPrefManager;

    boolean modeValue;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        ModeState.isView = false;
        ModeState.isView1 = false;
        FName = findViewById(R.id.input_FName);
        SName = findViewById(R.id.input_SName);
        email = findViewById(R.id.input_Email);
        password = findViewById(R.id.input_password);
        confirmPassword = findViewById(R.id.input_confirm_password);

        errorFName = findViewById(R.id.error_Fname);
        errorSName = findViewById(R.id.error_Sname);
        errorEmail = findViewById(R.id.error_email);
        errorPassword = findViewById(R.id.error_password);
        errorConfirmPassword = findViewById(R.id.error_confirm_password);
        mode = (Switch) findViewById(R.id.switch_mode);
        constraintLayout = findViewById(R.id.main);
        imageView = findViewById(R.id.imageView2);

        signupBtn = (Button) findViewById(R.id.signUpBtn);
        loginText = (TextView) findViewById(R.id.loginBtn);

        fNameLabel = (TextView) findViewById(R.id.FName_label);
        sNameLabel = (TextView) findViewById(R.id.SName_label);
        emailLabel = (TextView) findViewById(R.id.email_label);
        passwordLabel = (TextView) findViewById(R.id.password_label);
        confirmPasswordLabel = (TextView) findViewById(R.id.Confirm_password_label);
        logInLabel = (TextView) findViewById(R.id.logIn_label);

        viewingPassword = (TextView) findViewById(R.id.viewing_password);
        viewingConfirmPassword = (TextView) findViewById(R.id.viewing_confirm_password);


        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }

        sharedPrefManager.writeCurrentFragment("Frag", "HomeFrag");
        loginText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Register_Activity.this, Login_Activity.class);
                Register_Activity.this.startActivity(intent);
                finish();

            }
        });

        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String inputFirstName = FName.getText().toString();
                String inputSecondName = SName.getText().toString();
                String inputEmail = email.getText().toString();
                String inputPassword = password.getText().toString();
                String inputConfirmPassword = confirmPassword.getText().toString();

                if (inputFirstName.isEmpty() || inputSecondName.isEmpty() || inputEmail.isEmpty() || inputPassword.isEmpty() || inputConfirmPassword.isEmpty()) {
                    if (inputFirstName.isEmpty()) {
                        FName.setError("First name is required.");
                    }
                    if (inputSecondName.isEmpty()) {
                        SName.setError("Second name is required.");
                    }
                    if (inputEmail.isEmpty()) {
                        email.setError("Email is required.");
                    }
                    if (inputPassword.isEmpty()) {
                        password.setError("Password is required.");
                    }
                    if (inputConfirmPassword.isEmpty()) {
                        confirmPassword.setError("Confirm password is required.");
                    }

                    Toast.makeText(Register_Activity.this, "Please fill all the required fields.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!isValidFirstName(inputFirstName) || !isValidSecondName(inputSecondName)
                || !isValidEmail(inputEmail) || !isValidPassword(inputPassword) || !isPasswordsMatches(inputPassword,inputConfirmPassword)){
                    return;
                }
                DataBaseHelper dataBaseHelper =new DataBaseHelper(Register_Activity.this,"test3",null,1);

                Cursor cursor = dataBaseHelper.isEmailExist(inputEmail);
                if (cursor != null && cursor.moveToFirst()){
                    if(sharedPrefManager.readMode("mode", false)){
                        email.setBackgroundResource(R.drawable.error_input_bg_light);

                    }else{
                        email.setBackgroundResource(R.drawable.error_input_bg);
                    }
                    Toast.makeText(Register_Activity.this, "Invalid Email.", Toast.LENGTH_SHORT).show();
                    errorEmail.setText("This email are used in database.");
                    errorEmail.setCompoundDrawablesWithIntrinsicBounds(R.drawable.error, 0, 0, 0);
                }
                else{
                    if(sharedPrefManager.readMode("mode", false)){
                        email.setBackgroundResource(R.drawable.input_bg_light);

                    }else{
                        email.setBackgroundResource(R.drawable.input_bg);
                    }
                    errorEmail.setText("");
                    errorEmail.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);

                    sharedPrefManager.writeUser("name", inputFirstName + " " + inputSecondName);
                    sharedPrefManager.writeUser("email", inputEmail);
                    sharedPrefManager.writeUser("password", inputPassword);

                    Intent intent = new Intent(Register_Activity.this, Memoji_Activity.class);
                    Register_Activity.this.startActivity(intent);
                    finish();
                }
            }
            public boolean isValidFirstName(String name){
                if(name.length() < 5){
                    if(sharedPrefManager.readMode("mode", false)){
                        FName.setBackgroundResource(R.drawable.error_input_name_bg_light);

                    }else{
                        FName.setBackgroundResource(R.drawable.error_input_name_bg);
                    }
                    errorFName.setText("At least 5 characters.");
                    errorFName.setCompoundDrawablesWithIntrinsicBounds(R.drawable.error, 0, 0, 0);
                    return false;
                }else{
                    if(sharedPrefManager.readMode("mode", false)){
                        FName.setBackgroundResource(R.drawable.input_name_bg_light);

                    }else{
                        FName.setBackgroundResource(R.drawable.error_input_name_bg_light);
                    }
                    errorFName.setText("");
                    errorFName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }
                if(name.length() > 20){
                    if(sharedPrefManager.readMode("mode", false)){
                        FName.setBackgroundResource(R.drawable.error_input_name_bg_light);

                    }else{
                        FName.setBackgroundResource(R.drawable.error_input_name_bg);
                    }
                    errorFName.setText("At max 20 characters.");
                    errorFName.setCompoundDrawablesWithIntrinsicBounds(R.drawable.error, 0, 0, 0);
                    return false;
                }else{
                    if(sharedPrefManager.readMode("mode", false)){
                        FName.setBackgroundResource(R.drawable.input_name_bg_light);

                    }else{
                        FName.setBackgroundResource(R.drawable.input_name_bg_light);
                    }
                    errorFName.setText("");
                    errorFName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }
                return true;
            }

            public boolean isValidSecondName(String name){
                if(name.length() < 5){
                    if(sharedPrefManager.readMode("mode", false)){
                        SName.setBackgroundResource(R.drawable.error_input_name_bg_light);

                    }else{
                        SName.setBackgroundResource(R.drawable.error_input_name_bg);
                    }
                    errorSName.setText("At least 5 characters.");
                    errorSName.setCompoundDrawablesWithIntrinsicBounds(R.drawable.error, 0, 0, 0);
                    return false;
                }else{
                    if(sharedPrefManager.readMode("mode", false)){
                        SName.setBackgroundResource(R.drawable.input_name_bg_light);

                    }else{
                        SName.setBackgroundResource(R.drawable.input_name_bg);
                    }
                    errorSName.setText("");
                    errorSName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }
                if(name.length() > 20){
                    if(sharedPrefManager.readMode("mode", false)){
                        SName.setBackgroundResource(R.drawable.error_input_name_bg_light);

                    }else{
                        SName.setBackgroundResource(R.drawable.error_input_name_bg);
                    }
                    errorSName.setText("At max 20 characters.");
                    errorSName.setCompoundDrawablesWithIntrinsicBounds(R.drawable.error, 0, 0, 0);
                    return false;
                }else{
                    if(sharedPrefManager.readMode("mode", false)){
                        SName.setBackgroundResource(R.drawable.input_name_bg_light);

                    }else{
                        SName.setBackgroundResource(R.drawable.input_name_bg);
                    }
                    errorSName.setText("");
                    errorSName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }
                return true;
            }

            public boolean isValidEmail(String emailAddress) {
                // Simple email validation regex pattern
                String regexPattern = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

                if (Pattern.compile(regexPattern).matcher(emailAddress).matches()) {
                    if(sharedPrefManager.readMode("mode", false)){
                        email.setBackgroundResource(R.drawable.input_bg_light);

                    }else{
                        email.setBackgroundResource(R.drawable.input_bg);
                    }
                    errorEmail.setText("");
                    errorEmail.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                    return true;
                } else {
                    if(sharedPrefManager.readMode("mode", false)){
                        email.setBackgroundResource(R.drawable.error_input_bg_light);

                    }else{
                        email.setBackgroundResource(R.drawable.error_input_bg);
                    }
                    errorEmail.setText("Email must be in Format: example@gmail.com");
                    errorEmail.setCompoundDrawablesWithIntrinsicBounds(R.drawable.error, 0, 0, 0);
                    return false;
                }
            }
            public boolean isValidPassword(String Password){
                String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,12}$";
                if (Password.length() < 6 || Password.length() > 12 || !(Password.matches(passwordPattern))) {
                    if(sharedPrefManager.readMode("mode", false)){
                        password.setBackgroundResource(R.drawable.error_input_bg_light);

                    }else{
                        password.setBackgroundResource(R.drawable.error_input_bg);
                    }
                    errorPassword.setText("Password must has (6-12) characters. It must contain at least one number, one lowercase, and one uppercase letter.");
                    return false;
                }
                else{
                    if(sharedPrefManager.readMode("mode", false)){
                        password.setBackgroundResource(R.drawable.input_bg_light);

                    }else{
                        password.setBackgroundResource(R.drawable.input_bg);
                    }
                    errorPassword.setText("");
                    }

                    return true;
            }

            public boolean isPasswordsMatches(String password1, String password2){
                if(!(password1.equals(password2))){
                    if(sharedPrefManager.readMode("mode", false)){
                        confirmPassword.setBackgroundResource(R.drawable.error_input_bg_light);

                    }else{
                        confirmPassword.setBackgroundResource(R.drawable.error_input_bg);
                    }
                    Toast.makeText(Register_Activity.this, "The password and confirmation password do not match", Toast.LENGTH_SHORT).show();
                    return false;
                }else {
                    if(sharedPrefManager.readMode("mode", false)){
                        confirmPassword.setBackgroundResource(R.drawable.input_bg_light);

                    }else{
                        confirmPassword.setBackgroundResource(R.drawable.input_bg);
                    }
                    errorConfirmPassword.setText("");
                    errorConfirmPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }
                return true;
            }
        });

        viewingPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(ModeState.isView){
                    confirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    viewingPassword.setBackgroundResource(R.drawable.hide_icon);
                    ModeState.isView = !ModeState.isView;
                }else{
                    confirmPassword.setInputType(InputType.TYPE_CLASS_TEXT);
                    viewingPassword.setBackgroundResource(R.drawable.view_icon);
                    ModeState.isView = !ModeState.isView;
                }
                confirmPassword.setSelection(confirmPassword.getText().length());
            }
        });

        viewingConfirmPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(ModeState.isView1){
                    password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    viewingConfirmPassword.setBackgroundResource(R.drawable.hide_icon);
                    ModeState.isView1 = !ModeState.isView1;
                }else{
                    password.setInputType(InputType.TYPE_CLASS_TEXT);
                    viewingConfirmPassword.setBackgroundResource(R.drawable.view_icon);
                    ModeState.isView1 = !ModeState.isView1;
                }
                password.setSelection(password.getText().length());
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
        fNameLabel.setTextColor(Color.parseColor("#8CAAB9"));
        sNameLabel.setTextColor(Color.parseColor("#8CAAB9"));
        emailLabel.setTextColor(Color.parseColor("#8CAAB9"));
        passwordLabel.setTextColor(Color.parseColor("#8CAAB9"));
        confirmPasswordLabel.setTextColor(Color.parseColor("#8CAAB9"));
        logInLabel.setTextColor(Color.parseColor("#8CAAB9"));

        // Input Field
        // First name
        FName.setBackgroundResource(R.drawable.input_name_bg);
        FName.setTextColor(getResources().getColor(R.color.white));
        FName.setHintTextColor(Color.parseColor("#808080"));
        FName.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // Second name
        SName.setBackgroundResource(R.drawable.input_name_bg);
        SName.setTextColor(getResources().getColor(R.color.white));
        SName.setHintTextColor(Color.parseColor("#808080"));
        SName.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // Email
        email.setBackgroundResource(R.drawable.input_bg);
        email.setTextColor(getResources().getColor(R.color.white));
        email.setHintTextColor(Color.parseColor("#808080"));
        email.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // Password
        password.setBackgroundResource(R.drawable.input_bg);
        password.setTextColor(getResources().getColor(R.color.white));
        password.setHintTextColor(Color.parseColor("#808080"));
        password.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // Confirm Password
        confirmPassword.setBackgroundResource(R.drawable.input_bg);
        confirmPassword.setTextColor(getResources().getColor(R.color.white));
        confirmPassword.setHintTextColor(Color.parseColor("#808080"));
        confirmPassword.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.white)));

        // View password icon
        viewingPassword.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        viewingConfirmPassword.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));

        // Button
        signupBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));
        signupBtn.setTextColor(getResources().getColor(R.color.black));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);
    }

    private void setLightMode() {
        // Background
        constraintLayout.setBackgroundResource(R.drawable.bg_laiht);

        // Image view
        imageView.setImageResource(R.drawable.day_task_logo);

        // Labels
        fNameLabel.setTextColor(Color.parseColor("#FFFFFF"));
        sNameLabel.setTextColor(Color.parseColor("#FFFFFF"));
        emailLabel.setTextColor(Color.parseColor("#FFFFFF"));
        passwordLabel.setTextColor(Color.parseColor("#FFFFFF"));
        confirmPasswordLabel.setTextColor(Color.parseColor("#FFFFFF"));
        logInLabel.setTextColor(Color.parseColor("#FFFFFF"));

        // Input Field
        // First name
        FName.setBackgroundResource(R.drawable.input_name_bg_light);
        FName.setTextColor(getResources().getColor(R.color.black));
        FName.setBackgroundTintList(ColorStateList.valueOf(Color.argb(128, 255, 255, 255)));
        FName.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Second name
        SName.setBackgroundResource(R.drawable.input_name_bg_light);
        SName.setTextColor(getResources().getColor(R.color.black));
        SName.setBackgroundTintList(ColorStateList.valueOf(Color.argb(128, 255, 255, 255)));
        SName.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Email
        email.setBackgroundResource(R.drawable.input_bg_light);
        email.setTextColor(getResources().getColor(R.color.black));
        email.setBackgroundTintList(ColorStateList.valueOf(Color.argb(128, 255, 255, 255)));
        email.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Password
        password.setBackgroundResource(R.drawable.input_bg_light);
        password.setTextColor(getResources().getColor(R.color.black));
        password.setBackgroundTintList(ColorStateList.valueOf(Color.argb(128, 255, 255, 255)));
        password.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Confirm Password
        confirmPassword.setBackgroundResource(R.drawable.input_bg_light);
        confirmPassword.setTextColor(getResources().getColor(R.color.black));
        confirmPassword.setBackgroundTintList(ColorStateList.valueOf(Color.argb(128, 255, 255, 255)));
        confirmPassword.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));


        // View password icon
        viewingPassword.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        viewingConfirmPassword.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Button
        signupBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));
        signupBtn.setTextColor(getResources().getColor(R.color.white));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.moon_icon);
    }
    }