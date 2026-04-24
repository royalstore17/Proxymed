package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.data.repository.PatientListRepository;

import java.util.ArrayList;
import java.util.List;

public class PatientListViewModel extends AndroidViewModel {

    private final PatientListRepository repository;
    private final MutableLiveData<List<Patient>> patients = new MutableLiveData<>();
    private final MutableLiveData<Boolean> insertResult = new MutableLiveData<>();

    public PatientListViewModel(@NonNull Application application) {
        super(application);
        repository = new PatientListRepository(application);
    }

    public LiveData<List<Patient>> getPatients() { return patients; }
    public LiveData<Boolean> getInsertResult() { return insertResult; }
    public void clearInsertResult() { insertResult.setValue(null); }

    public void loadPatients() {
        repository.getAllPatients(result -> patients.setValue(result != null ? result : new ArrayList<>()));
    }

    public void insert(Patient patient) {
        repository.insert(patient, id -> insertResult.setValue(id != null && id > 0));
    }

    public void delete(Patient patient) {
        repository.delete(patient, this::loadPatients);
    }
}