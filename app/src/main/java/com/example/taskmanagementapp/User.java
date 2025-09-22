package com.example.taskmanagementapp;
import java.io.Serializable;

public class User implements Serializable{
    private String name;
    private String email;
    private String password;

    private int memojiNo;

    public User() {
    }

    public User(String name, String email, String password, int memojiNo) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.memojiNo = memojiNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getMemojiNo() {
        return memojiNo;
    }

    public void setMemojiNo(int memojiNo) {
        this.memojiNo = memojiNo;
    }

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", memojiNo=" + memojiNo +
                '}';
    }
}
