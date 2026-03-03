package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.repository.VisitListRepository;

import java.util.List;

public class VisitListViewModel extends AndroidViewModel {

    public interface VisitsCallback {
        void onResult(List<Visit> visits);
    }

    private final VisitListRepository repository;

    public VisitListViewModel(@NonNull Application application) {
        super(application);
        repository = new VisitListRepository(application);
    }

    public void getAllVisits(VisitsCallback callback) {
        repository.getAllVisits(callback);
    }

    public void insert(Visit visit, Runnable onDone) {
        repository.insert(visit, onDone);
    }

    public void delete(Visit visit, Runnable onDone) {
        repository.delete(visit, onDone);
    }
}