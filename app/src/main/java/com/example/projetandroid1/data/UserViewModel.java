package com.example.projetandroid1.data;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import java.util.concurrent.Executors;
import java.util.function.Consumer;

import javax.security.auth.callback.Callback;

public class UserViewModel extends AndroidViewModel {
    private UserRepository repository;

    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
    }

    public void insert(User user) {
        repository.insert(user);
    }

    public void getAllUsers() {
        repository.getAllUsers();
    }

    public void login(String email, String password, Consumer<User> callback) {
        new Thread(() -> {
            User user = repository.login(email, password);
            callback.accept(user);
        }).start();
    }

    public void changePassword(String email, String oldPass, String newPass, Consumer<Boolean> onResult) {
        Executors.newSingleThreadExecutor().execute(() -> {
            int rows = repository.changePassword(email, oldPass, newPass);
            boolean success = rows > 0;
            onResult.accept(success);
        });
    }
}
