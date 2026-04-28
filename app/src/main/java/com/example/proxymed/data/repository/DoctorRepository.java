package com.example.proxymed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.proxymed.api.ApiClient;
import com.example.proxymed.data.dao.DoctorDao;
import com.example.proxymed.data.dao.VisitDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Doctor;
import com.example.proxymed.data.entity.Visit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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

    //Connexion médecin avec API
    public void signInByNumero(String numero, ResultCallback<Doctor> cb) {
        Map<String, String> body = new HashMap<>();
        body.put("numeroPraticien", numero);

        ApiClient.getService().signinDoctor(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> doctorMap = (Map<String, Object>) response.body().get("doctor");
                    if (doctorMap != null) {
                        Doctor doctor = new Doctor();
                        doctor.setId(((Double) doctorMap.get("id")).intValue());
                        doctor.setNom((String) doctorMap.get("nom"));
                        doctor.setPrenom((String) doctorMap.get("prenom"));
                        doctor.setNumeroPraticien((String) doctorMap.get("numeroPraticien"));
                        doctor.setSpecialite((String) doctorMap.get("specialite"));
                        // Sauvegarder dans Room avec le bon id
                        AppDatabase.databaseWriteExecutor.execute(() ->
                                doctorDao.insert(doctor));
                        mainHandler.post(() -> { if (cb != null) cb.onResult(doctor); });
                    }
                } else {
                    mainHandler.post(() -> { if (cb != null) cb.onResult(null); });
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    Doctor doctor = doctorDao.findByNumero(numero);
                    mainHandler.post(() -> { if (cb != null) cb.onResult(doctor); });
                });
            }
        });
    }

    //Visites depuii API
    public void getAllVisits(ResultCallback<List<Visit>> cb) {
        ApiClient.getService().getVisits().enqueue(new Callback<List<Visit>>() {
            @Override
            public void onResponse(Call<List<Visit>> call, Response<List<Visit>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mainHandler.post(() -> { if (cb != null) cb.onResult(response.body()); });
                } else {
                    fallbackGetAllVisits(cb);
                }
            }
            @Override
            public void onFailure(Call<List<Visit>> call, Throwable t) {
                fallbackGetAllVisits(cb);
            }
        });
    }

    private void fallbackGetAllVisits(ResultCallback<List<Visit>> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Visit> list = visitDao.getAllVisits();
            mainHandler.post(() -> { if (cb != null) cb.onResult(list); });
        });
    }

    // Visite par id
    public void getVisitById(int id, ResultCallback<Visit> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Visit v = visitDao.getById(id);
            mainHandler.post(() -> { if (cb != null) cb.onResult(v); });
        });
    }

    // Note du médecin aavec API
    public void saveDoctorNote(int visitId, String note, ResultCallback<Boolean> cb) {
        Map<String, String> body = new HashMap<>();
        body.put("doctorNote", note);

        ApiClient.getService().addDoctorNote(visitId, body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                boolean ok = response.isSuccessful();
                if (ok) {
                    AppDatabase.databaseWriteExecutor.execute(() ->
                            visitDao.updateDoctorNote(visitId, note));
                }
                mainHandler.post(() -> { if (cb != null) cb.onResult(ok); });
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    int rows = visitDao.updateDoctorNote(visitId, note);
                    mainHandler.post(() -> { if (cb != null) cb.onResult(rows > 0); });
                });
            }
        });
    }

    // Archiver une visite via API
    public void archiveVisit(int visitId, ResultCallback<Boolean> cb) {
        ApiClient.getService().archiveVisit(visitId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                boolean ok = response.isSuccessful();
                if (ok) {
                    AppDatabase.databaseWriteExecutor.execute(() ->
                            visitDao.archiveVisit(visitId));
                }
                mainHandler.post(() -> { if (cb != null) cb.onResult(ok); });
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    int rows = visitDao.archiveVisit(visitId);
                    mainHandler.post(() -> { if (cb != null) cb.onResult(rows > 0); });
                });
            }
        });
    }

    // Médecin par id
    public void getDoctorById(int id, ResultCallback<Doctor> cb) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Doctor doctor = doctorDao.findById(id);
            mainHandler.post(() -> { if (cb != null) cb.onResult(doctor); });
        });
    }

    // Mettre à jour médecin
    public void updateDoctor(Doctor doctor, ResultCallback<Boolean> cb) {
        ApiClient.getService().updateDoctor(doctor.getId(), doctor).enqueue(new Callback<Doctor>() {
            @Override
            public void onResponse(Call<Doctor> call, Response<Doctor> response) {
                if (response.isSuccessful()) {
                    AppDatabase.databaseWriteExecutor.execute(() ->
                            doctorDao.update(doctor));
                    mainHandler.post(() -> { if (cb != null) cb.onResult(true); });
                } else {
                    mainHandler.post(() -> { if (cb != null) cb.onResult(false); });
                }
            }
            @Override
            public void onFailure(Call<Doctor> call, Throwable t) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    int rows = doctorDao.update(doctor);
                    mainHandler.post(() -> { if (cb != null) cb.onResult(rows > 0); });
                });
            }
        });
    }
}