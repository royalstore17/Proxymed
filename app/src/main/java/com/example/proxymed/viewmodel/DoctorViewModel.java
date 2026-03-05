package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.proxymed.data.entity.Doctor;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.data.repository.DoctorRepository;

import java.util.List;

public class DoctorViewModel extends AndroidViewModel {

    private final DoctorRepository repo;

    public DoctorViewModel(@NonNull Application app) {
        super(app);
        repo = new DoctorRepository(app);
    }

    //Connexion médecin par numéro de praticien
    public void signInByNumero(String numero, DoctorRepository.ResultCallback<Doctor> cb) {
        repo.signInByNumero(numero, cb);
    }
    public void getAllVisits(DoctorRepository.ResultCallback<List<Visit>> cb) {
        repo.getAllVisits(cb);
    }

    public void getVisitById(int id, DoctorRepository.ResultCallback<Visit> cb) {
        repo.getVisitById(id, cb);
    }

    public void saveDoctorNote(int visitId, String note, DoctorRepository.ResultCallback<Boolean> cb) {
        repo.saveDoctorNote(visitId, note, cb);
    }
    public void archiveVisit(int visitId, DoctorRepository.ResultCallback<Boolean> cb) {
        repo.archiveVisit(visitId, cb);
    }
}