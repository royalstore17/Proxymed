package com.example.projetandroid1.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String first_name;
    public String last_name;
    public String password;
    public String role;

    //nurse
    public String email;
    public String phoneNumber;

    //docteur
    public String practiceNumber;
    public String speciality;
}
