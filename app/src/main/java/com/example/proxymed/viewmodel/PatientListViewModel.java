package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.data.repository.PatientListRepository;

import java.util.List;

public class PatientListViewModel extends AndroidViewModel {

    private final PatientListRepository repository;

    public PatientListViewModel(@NonNull Application application) {
        super(application);
        repository = new PatientListRepository(application);
    }

    public void getAllPatients(PatientListRepository.ResultCallback<List<Patient>> callback) {
        repository.getAllPatients(callback);
    }

    public void insert(Patient patient, PatientListRepository.ResultCallback<Long> callback) {
        repository.insert(patient, callback);
    }

    public void delete(Patient patient, Runnable onDone) {
        repository.delete(patient, onDone);
    }
}