package com.example.proxymed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.proxymed.api.ApiClient;
import com.example.proxymed.data.dao.PatientDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Patient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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

    //Récupérer tous les patients depuis l'API
    public void getAllPatients(ResultCallback<List<Patient>> callback) {
        ApiClient.getService().getPatients().enqueue(new Callback<List<Patient>>() {
            @Override
            public void onResponse(Call<List<Patient>> call, Response<List<Patient>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Sauvegarder localement
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        for (Patient p : response.body()) {
                            patientDao.insert(p);
                        }
                    });
                    mainHandler.post(() -> {
                        if (callback != null) callback.onResult(response.body());
                    });
                } else {
                    fallbackGetAll(callback);
                }
            }
            @Override
            public void onFailure(Call<List<Patient>> call, Throwable t) {
                fallbackGetAll(callback);
            }
        });
    }

    private void fallbackGetAll(ResultCallback<List<Patient>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Patient> list = patientDao.getAllPatients();
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(list);
            });
        });
    }

    // Créer un patient sur l'API
    public void insert(Patient patient, ResultCallback<Long> callback) {
        ApiClient.getService().createPatient(patient).enqueue(new Callback<Patient>() {
            @Override
            public void onResponse(Call<Patient> call, Response<Patient> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AppDatabase.databaseWriteExecutor.execute(() ->
                            patientDao.insert(response.body()));
                    mainHandler.post(() -> {
                        if (callback != null) callback.onResult((long) response.body().getId());
                    });
                } else {
                    fallbackInsert(patient, callback);
                }
            }
            @Override
            public void onFailure(Call<Patient> call, Throwable t) {
                fallbackInsert(patient, callback);
            }
        });
    }

    private void fallbackInsert(Patient patient, ResultCallback<Long> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = patientDao.insert(patient);
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(id);
            });
        });
    }

    // Supprimer un patient
    public void delete(Patient patient, Runnable onDone) {
        ApiClient.getService().deletePatient(patient.getId()).enqueue(new Callback<java.util.Map<String, Object>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, Object>> call, Response<java.util.Map<String, Object>> response) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    patientDao.delete(patient);
                    mainHandler.post(() -> {
                        if (onDone != null) onDone.run();
                    });
                });
            }
            @Override
            public void onFailure(Call<java.util.Map<String, Object>> call, Throwable t) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    patientDao.delete(patient);
                    mainHandler.post(() -> {
                        if (onDone != null) onDone.run();
                    });
                });
            }
        });
    }
}