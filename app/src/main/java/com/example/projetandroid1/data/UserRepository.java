package com.example.projetandroid1.data;

import android.content.Context;
import android.util.Log;

import java.util.List;

public class UserRepository {
    private UserDao userDao;

    public UserRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        userDao = db.userDao();
    }

    public void insert(User user) {
        new Thread(() -> userDao.insert(user)).start(); //doit mettre Threads avant sinon peut crash
    }

    public void getAllUsers() {
        new Thread(() -> {
            List<User> users = userDao.getAll();

            for(User user : users) {
                Log.d("BD des users : ", user.first_name + " " + user.last_name + ", " + user.role);
            }
        }).start();
    }

    public User login(String email, String password) {
        return userDao.login(email, password);
    }

    public int changePassword(String email, String oldPassword, String newPassword) {return userDao.changePassword(email, oldPassword, newPassword);}
}
