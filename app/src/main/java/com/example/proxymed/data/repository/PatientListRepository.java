package com.example.proxymed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.proxymed.data.dao.PatientDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Patient;

import java.util.List;

public class PatientListRepository {

    public interface ResultCallback<T> {
        void onResult(T result);
    }

    private final PatientDao patientDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PatientListRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        patientDao = db.patientDao();
    }

    public void insert(Patient patient, ResultCallback<Long> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = patientDao.insert(patient);
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(id);
            });
        });
    }

    public void delete(Patient patient, Runnable onDone) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            patientDao.delete(patient);
            mainHandler.post(() -> {
                if (onDone != null) onDone.run();
            });
        });
    }

    public void getAllPatients(ResultCallback<List<Patient>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Patient> list = patientDao.getAllPatients();
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(list);
            });
        });
    }
}