package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.repository.VisitListRepository;

public class VisitFormViewModel extends AndroidViewModel {

    private final VisitListRepository repository;

    public VisitFormViewModel(@NonNull Application application) {
        super(application);
        repository = new VisitListRepository(application);
    }
    public void saveVisit(Visit visit, Runnable onDone) {
        repository.insert(visit, onDone);
    }
}