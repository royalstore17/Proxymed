package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.repository.VisitListRepository;

import java.util.ArrayList;
import java.util.List;

public class VisitListViewModel extends AndroidViewModel {

    private final VisitListRepository repository;
    private final MutableLiveData<List<Visit>> visits = new MutableLiveData<>();

    public VisitListViewModel(@NonNull Application application) {
        super(application);
        repository = new VisitListRepository(application);
    }

    public LiveData<List<Visit>> getVisits() { return visits; }

    public void loadVisits() {
        repository.getAllVisits(result -> visits.setValue(result != null ? result : new ArrayList<>()));
    }

    public void insert(Visit visit) {
        repository.insert(visit, this::loadVisits);
    }

    public void delete(Visit visit) {
        repository.delete(visit, this::loadVisits);
    }
}