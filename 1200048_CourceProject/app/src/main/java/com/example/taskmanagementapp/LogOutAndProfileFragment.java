package com.example.taskmanagementapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.regex.Pattern;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LogOutAndProfileFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LogOutAndProfileFragment extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private TextView editEmail, editPassword;
    private EditText name, email, password;
    private Button logOutBtn;
    DataBaseHelper dataBaseHelper;
    private SharedPrefManager sharedPrefManager;
    private ImageView image;

    private String userName, userEmail, userPassword;
    Switch mode;
    boolean modeValue;
    ConstraintLayout main;
    public LogOutAndProfileFragment() {
        // Required empty public constructor
    }
    public static LogOutAndProfileFragment newInstance(String param1, String param2) {
        LogOutAndProfileFragment fragment = new LogOutAndProfileFragment();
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
        View view = inflater.inflate(R.layout.fragment_log_out_and_profile, container, false);

        dataBaseHelper = new DataBaseHelper(requireContext(), "test3", null, 1);
        sharedPrefManager = SharedPrefManager.getInstance(getContext());

        main = view.findViewById(R.id.main);
        editEmail = view.findViewById(R.id.user_email_edit_icon);
        editPassword = view.findViewById(R.id.user_passord_edit_icon);
        name = view.findViewById(R.id.userName);
        email = view.findViewById(R.id.userEmail);
        password = view.findViewById(R.id.userPassword);
        logOutBtn = view.findViewById(R.id.logOutBtn);
        image = view.findViewById(R.id.memoji);

        userName = sharedPrefManager.readUser("name", "No name");
        userEmail = sharedPrefManager.readUser("email", "No email");
        userPassword = sharedPrefManager.readUser("password", "No password");

        name.setText(userName);
        email.setText(userEmail);
        password.setText(userPassword);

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


        mode = view.findViewById(R.id.switch_mode);
        modeValue = sharedPrefManager.readMode("mode", false);
        if(modeValue){
            setLightMode();
            mode.setChecked(true);
        }else{
            setDarkMode();
            mode.setChecked(false);

        }

        editEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                email.setEnabled(true);
                email.requestFocus();
            }
        });

        editPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                password.setEnabled(true);
                password.requestFocus();


            }
        });

        logOutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newPassword, newEmail;
                newEmail = email.getText().toString();
                newPassword = password.getText().toString();

                if(newEmail.isEmpty() || newPassword.isEmpty()){
                    if(newEmail.isEmpty()){
                        newEmail = userEmail;
                    }
                    if(newPassword.isEmpty()){
                        newPassword = userPassword;
                    }
                }
                if(!isValidEmail(newEmail)){
                    email.setError("Invalid email");
                    return;
                }
                if(!(userEmail.equals(newEmail) && userPassword.equals(newPassword))){
                    if(!(userEmail.equals(newEmail))){
                        Cursor cursor = dataBaseHelper.isEmailExist(newEmail);
                        if(cursor != null && cursor.moveToFirst()){
                            email.setError("This email are exist");
                            return;
                        }
                    }
                    dataBaseHelper.editUserInfo(userEmail, newPassword, newEmail);
                }
                Intent intent = new Intent(getActivity(), Login_Activity.class);
                LogOutAndProfileFragment.this.startActivity(intent);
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
        logOutBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FED36A")));

        name.setBackgroundResource(R.drawable.input_bg);
        email.setBackgroundResource(R.drawable.input_bg);
        password.setBackgroundResource(R.drawable.input_bg);
        name.setTextColor(getResources().getColor(R.color.white));
        password.setTextColor(getResources().getColor(R.color.white));
        email.setTextColor(getResources().getColor(R.color.white));
        name.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));
        email.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));
        password.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));

        editEmail.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));
        editPassword.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.Grey)));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#455A64")));
        mode.setThumbResource(R.drawable.moon_icon);

    }
    public void setLightMode(){
        main.setBackgroundResource(R.drawable.bg_laiht);
        logOutBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF6B6B")));

        name.setBackgroundResource(R.drawable.input_bg_light);
        email.setBackgroundResource(R.drawable.input_bg_light);
        password.setBackgroundResource(R.drawable.input_bg_light);
        name.setTextColor(getResources().getColor(R.color.black));
        password.setTextColor(getResources().getColor(R.color.black));
        email.setTextColor(getResources().getColor(R.color.black));
        name.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        email.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        password.setCompoundDrawableTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        editEmail.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));
        editPassword.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.teal)));

        // Switch
        mode.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        mode.setThumbResource(R.drawable.sun_icon);
    }
    public boolean isValidEmail(String emailAddress) {
        // Simple email validation regex pattern
        String regexPattern = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (Pattern.compile(regexPattern).matcher(emailAddress).matches()) {

            return true;
        }
        return false;
    }
}