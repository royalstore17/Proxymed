package com.example.proxymed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.proxymed.data.dao.DoctorDao;
import com.example.proxymed.data.dao.VisitDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Doctor;
import com.example.proxymed.data.entity.Visit;

import java.util.List;

public class DoctorRepository {

    public interface ResultCallback<T> { void onResult(T result); }

    private final VisitDao visitDao;
    private final DoctorDao doctorDao;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public DoctorRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        visitDao = db.visitDao();
        doctorDao = db.doctorDao();
    }

    // Connexion médecin
    public void signInByNumero(String numero, ResultCallback<Doctor> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Doctor doctor = doctorDao.findByNumero(numero);
            mainHandler.post(() -> {
                if (cb != null) cb.onResult(doctor);
            });
        });
    }


    // Visites
    public void getAllVisits(ResultCallback<List<Visit>> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Visit> list = visitDao.getAllVisits();
            mainHandler.post(() -> { if (cb != null) cb.onResult(list); });
        });
    }

    public void getVisitById(int id, ResultCallback<Visit> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Visit v = visitDao.getById(id);
            mainHandler.post(() -> { if (cb != null) cb.onResult(v); });
        });
    }

    public void saveDoctorNote(int visitId, String note, ResultCallback<Boolean> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int rows = visitDao.updateDoctorNote(visitId, note);
            boolean ok = rows > 0;
            mainHandler.post(() -> { if (cb != null) cb.onResult(ok); });
        });

    }
    public void updateDoctor(Doctor doctor, ResultCallback<Boolean> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int rows = doctorDao.update(doctor);
            mainHandler.post(() -> { if (cb != null) cb.onResult(rows > 0); });
        });
    }

    public void getDoctorById(int id, ResultCallback<Doctor> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Doctor doctor = doctorDao.findById(id);
            mainHandler.post(() -> { if (cb != null) cb.onResult(doctor); });
        });
    }

    public void archiveVisit(int visitId, ResultCallback<Boolean> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int rows = visitDao.archiveVisit(visitId);
            boolean ok = rows > 0;
            mainHandler.post(() -> {
                if (cb != null) cb.onResult(ok);
            });
        });
    }
}