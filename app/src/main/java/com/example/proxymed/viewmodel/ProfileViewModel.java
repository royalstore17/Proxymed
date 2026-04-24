package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.data.repository.NurseRepository;

public class ProfileViewModel extends AndroidViewModel {

    private final NurseRepository repository;
    private final MutableLiveData<Nurse> nurse = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateResult = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = new NurseRepository(application);
    }

    public LiveData<Nurse> getNurse() { return nurse; }
    public LiveData<Boolean> getUpdateResult() { return updateResult; }
    public void clearUpdateResult() { updateResult.setValue(null); }

    public void loadNurse(int id) {
        if (id <= 0) {
            nurse.setValue(null);
            return;
        }
        repository.findById(id, result -> nurse.setValue(result));
    }

    public void updateProfile(Nurse n) {
        if (n == null) {
            updateResult.setValue(false);
            return;
        }
        repository.update(n, ok -> updateResult.setValue(ok != null && ok));
    }
}