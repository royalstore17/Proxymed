package com.example.projetandroid1.data;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import java.util.function.Consumer;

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
}
