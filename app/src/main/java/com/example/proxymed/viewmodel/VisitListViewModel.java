package com.example.proxymed.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.repository.VisitListRepository;

import java.util.List;

public class VisitListViewModel extends AndroidViewModel {

    private VisitListRepository repository;

    public MutableLiveData<List<Visit>> visitsLiveData = new MutableLiveData<>();
    public MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    public MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();

    public VisitListViewModel(@NonNull Application application) {
        super(application);
        repository = new VisitListRepository(application);
    }

    public void loadVisits(int nurseId) {
        repository.getVisitsFromApi(nurseId, new VisitListRepository.ApiCallback<List<Visit>>() {
            @Override
            public void onSuccess(List<Visit> result) {
                visitsLiveData.postValue(result);
            }
            @Override
            public void onError(String error) {
                errorLiveData.postValue(error);
            }
        });
    }

    // Créer une visite
    public void createVisit(Visit visit) {
        repository.createVisitOnApi(visit, new VisitListRepository.ApiCallback<Visit>() {
            @Override
            public void onSuccess(Visit result) {
                successLiveData.postValue(true);
            }
            @Override
            public void onError(String error) {
                errorLiveData.postValue(error);
            }
        });
    }

    // Supprimer une visit
    public void deleteVisit(int visitId) {
        repository.deleteVisitOnApi(visitId, new VisitListRepository.ApiCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                successLiveData.postValue(true);
            }
            @Override
            public void onError(String error) {
                errorLiveData.postValue(error);
            }
        });
    }
}