package com.example.proxymed.data.repository;

import android.app.Application;

import com.example.proxymed.api.ApiClient;
import com.example.proxymed.data.dao.VisitDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Visit;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VisitListRepository {

    private VisitDao visitDao;

    public VisitListRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        visitDao = db.visitDao();
    }

    //Récupérer les visites depuis le serveur
    public void getVisitsFromApi(int nurseId, ApiCallback<List<Visit>> callback) {
        android.util.Log.d("VisitRepo", "Calling API for nurseId: " + nurseId);
        ApiClient.getService().getVisitsByNurse(nurseId).enqueue(new Callback<List<Visit>>() {
            @Override
            public void onResponse(Call<List<Visit>> call, Response<List<Visit>> response) {
                android.util.Log.d("VisitRepo", "Response code: " + response.code());
                android.util.Log.d("VisitRepo", "Response body: " + response.body());
                if (response.isSuccessful() && response.body() != null) {
                    android.util.Log.d("VisitRepo", "Visits count: " + response.body().size());
                    // Sauvegarder localement dans Room
                    new Thread(() -> {
                        for (Visit v : response.body()) {
                            visitDao.insert(v);
                        }
                    }).start();
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Erreur serveur : " + response.code());
                }
            }
            @Override
            public void onFailure(Call<List<Visit>> call, Throwable t) {
                android.util.Log.e("VisitRepo", "onFailure: " + t.getMessage());

                // Si pas de réseau, retourner les données locales
                new Thread(() -> {
                    List<Visit> localVisits = visitDao.getAllVisits();
                    callback.onSuccess(localVisits);
                }).start();
            }
        });
    }

    // Créer une visite sur le serveur
    public void createVisitOnApi(Visit visit, ApiCallback<Visit> callback) {
        ApiClient.getService().createVisit(visit).enqueue(new Callback<Visit>() {
            @Override
            public void onResponse(Call<Visit> call, Response<Visit> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Sauvegarder aussi localement
                    new Thread(() -> visitDao.insert(response.body())).start();
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Erreur serveur : " + response.code());
                }
            }
            @Override
            public void onFailure(Call<Visit> call, Throwable t) {
                // Sauvegarder localement si pas de réseau
                new Thread(() -> visitDao.insert(visit)).start();
                callback.onError("Sauvegardé localement : " + t.getMessage());
            }
        });
    }

    // Supprimer une visite
    public void deleteVisitOnApi(int visitId, ApiCallback<Void> callback) {
        ApiClient.getService().deleteVisit(visitId).enqueue(new Callback<java.util.Map<String, Object>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, Object>> call, Response<java.util.Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    new Thread(() -> visitDao.deleteById(visitId)).start();
                    callback.onSuccess(null);
                } else {
                    callback.onError("Erreur suppression : " + response.code());
                }
            }
            @Override
            public void onFailure(Call<java.util.Map<String, Object>> call, Throwable t) {
                callback.onError("Erreur réseau : " + t.getMessage());
            }
        });
    }


    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public void getById(int id, ApiCallback<Visit> callback) {
        new Thread(() -> {
            Visit visit = visitDao.getById(id);
            callback.onSuccess(visit);
        }).start();
    }

    //Insérer une visite localement
    public void insert(Visit visit, Runnable onComplete) {
        ApiClient.getService().createVisit(visit).enqueue(new Callback<Visit>() {
            @Override
            public void onResponse(Call<Visit> call, Response<Visit> response) {
                new Thread(() -> {
                    if (response.isSuccessful() && response.body() != null) {
                        visitDao.insert(response.body());
                    } else {
                        visitDao.insert(visit);
                    }
                    onComplete.run();
                }).start();
            }
            @Override
            public void onFailure(Call<Visit> call, Throwable t) {
                new Thread(() -> {
                    visitDao.insert(visit);
                    onComplete.run();
                }).start();
            }
        });
    }

    //Mettre à jour une visite
    public void update(Visit visit, Runnable onComplete) {
        ApiClient.getService().updateVisit(visit.getId(), visit).enqueue(new Callback<Visit>() {
            @Override
            public void onResponse(Call<Visit> call, Response<Visit> response) {
                new Thread(() -> {
                    visitDao.update(visit);
                    onComplete.run();
                }).start();
            }
            @Override
            public void onFailure(Call<Visit> call, Throwable t) {
                new Thread(() -> {
                    visitDao.update(visit);
                    onComplete.run();
                }).start();
            }
        });
    }
}