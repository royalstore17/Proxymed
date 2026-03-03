package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.data.repository.NurseRepository;

public class ProfileViewModel extends AndroidViewModel {

    private final NurseRepository repository;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = new NurseRepository(application);
    }
    public void getNurseById(int id, NurseRepository.ResultCallback<Nurse> callback) {

        if (id <= 0) {
            if (callback != null) callback.onResult(null);
            return;
        }

        repository.findById(id, callback);
    }
    public void updateProfile(Nurse nurse, NurseRepository.ResultCallback<Boolean> callback) {
        if (nurse == null) {
            if (callback != null) callback.onResult(false);
            return;
        }
        repository.update(nurse, callback);
    }
}