package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.data.repository.NurseRepository;

public class ProfilViewModel extends AndroidViewModel {

    private final NurseRepository repository;

    public ProfilViewModel(@NonNull Application application) {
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
}