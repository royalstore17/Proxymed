package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.data.entity.Doctor;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.repository.DoctorRepository;

import java.util.ArrayList;
import java.util.List;

public class DoctorViewModel extends AndroidViewModel {

    private final DoctorRepository repo;

    private final MutableLiveData<Doctor> doctor = new MutableLiveData<>();
    private final MutableLiveData<String> loginError = new MutableLiveData<>();
    private final MutableLiveData<List<Visit>> visits = new MutableLiveData<>();
    private final MutableLiveData<Visit> visitDetail = new MutableLiveData<>();
    private final MutableLiveData<Boolean> noteSaved = new MutableLiveData<>();
    private final MutableLiveData<Boolean> visitArchived = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateResult = new MutableLiveData<>();

    public DoctorViewModel(@NonNull Application app) {
        super(app);
        repo = new DoctorRepository(app);
    }

    public LiveData<Doctor> getDoctor() { return doctor; }
    public LiveData<String> getLoginError() { return loginError; }
    public LiveData<List<Visit>> getVisits() { return visits; }
    public LiveData<Visit> getVisitDetail() { return visitDetail; }
    public LiveData<Boolean> getNoteSaved() { return noteSaved; }
    public LiveData<Boolean> getVisitArchived() { return visitArchived; }
    public LiveData<Boolean> getUpdateResult() { return updateResult; }

    public void clearDoctor() { doctor.setValue(null); }
    public void clearLoginError() { loginError.setValue(null); }
    public void clearNoteSaved() { noteSaved.setValue(null); }
    public void clearVisitArchived() { visitArchived.setValue(null); }
    public void clearUpdateResult() { updateResult.setValue(null); }

    public void signInByNumero(String numero) {
        repo.signInByNumero(numero, result -> {
            if (result != null) doctor.setValue(result);
            else loginError.setValue("Médecin introuvable");
        });
    }

    public void loadDoctorById(int id) {
        repo.getDoctorById(id, result -> doctor.setValue(result));
    }

    public void loadVisits() {
        repo.getAllVisits(result -> visits.setValue(result != null ? result : new ArrayList<>()));
    }

    public void loadVisitById(int id) {
        repo.getVisitById(id, result -> visitDetail.setValue(result));
    }

    public void saveDoctorNote(int visitId, String note) {
        repo.saveDoctorNote(visitId, note, ok -> noteSaved.setValue(ok != null && ok));
    }

    public void archiveVisit(int visitId) {
        repo.archiveVisit(visitId, ok -> visitArchived.setValue(ok != null && ok));
    }

    public void updateDoctor(Doctor d) {
        if (d == null) { updateResult.setValue(false); return; }
        repo.updateDoctor(d, ok -> updateResult.setValue(ok != null && ok));
    }
}