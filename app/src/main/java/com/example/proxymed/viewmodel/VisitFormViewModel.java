package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.repository.VisitListRepository;

public class VisitFormViewModel extends AndroidViewModel {

    private final VisitListRepository repository;
    private final MutableLiveData<Boolean> saveResult = new MutableLiveData<>();

    public VisitFormViewModel(@NonNull Application application) {
        super(application);
        repository = new VisitListRepository(application);
    }

    public LiveData<Boolean> getSaveResult() { return saveResult; }
    public void clearSaveResult() { saveResult.setValue(null); }

    public void saveVisit(Visit visit) {
        repository.insert(visit, () -> saveResult.setValue(true));
    }
}