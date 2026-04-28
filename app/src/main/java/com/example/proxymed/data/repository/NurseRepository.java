package com.example.proxymed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.proxymed.data.dao.NurseDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.api.ApiClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NurseRepository {

    public interface ResultCallback<T> {
        void onResult(T result);
    }

    private final NurseDao nurseDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public NurseRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        nurseDao = db.nurseDao();
    }

    //  Récupérer par ID (pour Profile)
    public void findById(int id, ResultCallback<Nurse> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Nurse nurse = null;

            try {
                nurse = nurseDao.findById(id);
            } catch (Exception ignored) {}

            Nurse finalNurse = nurse;
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(finalNurse);
            });
        });
    }

    //Insère un Nurse en base.
    public void insert(Nurse nurse, ResultCallback<Long> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id;
            try {
                id = nurseDao.insert(nurse);
            } catch (Exception e) {
                id = -1L;
            }

            long finalId = id;
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(finalId);
            });
        });
    }

    //Vérifie la connexion.
    public void signIn(String email, String password, ResultCallback<Nurse> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Nurse nurse = null;

            try {
                nurse = nurseDao.signIn(email, password);
            } catch (Exception ignored) {}

            Nurse finalNurse = nurse;
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(finalNurse);
            });
        });
    }

    // Cherche un Nurse par email.
    public void findByEmail(String email, ResultCallback<Nurse> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Nurse nurse = null;

            try {
                nurse = nurseDao.findByEmail(email);
            } catch (Exception ignored) {}

            Nurse finalNurse = nurse;
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(finalNurse);
            });
        });
    }

    //Met à jour le mot de passe (ResetPassword).
    public void updatePassword(String email, String newPassword, ResultCallback<Boolean> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean ok = false;

            try {
                int rows = nurseDao.updatePassword(email, newPassword);
                ok = rows > 0;
            } catch (Exception ignored) {}

            boolean finalOk = ok;
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(finalOk);
            });
        });
    }
    public void update(Nurse nurse, ResultCallback<Boolean> callback) {
        ApiClient.getService().updateNurse(nurse.getId(), nurse).enqueue(new Callback<Nurse>() {
            @Override
            public void onResponse(Call<Nurse> call, Response<Nurse> response) {
                if (response.isSuccessful()) {
                    AppDatabase.databaseWriteExecutor.execute(() ->
                            nurseDao.update(nurse));
                    mainHandler.post(() -> {
                        if (callback != null) callback.onResult(true);
                    });
                } else {
                    mainHandler.post(() -> {
                        if (callback != null) callback.onResult(false);
                    });
                }
            }
            @Override
            public void onFailure(Call<Nurse> call, Throwable t) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    int rows = nurseDao.update(nurse);
                    mainHandler.post(() -> {
                        if (callback != null) callback.onResult(rows > 0);
                    });
                });
            }
        });
    }
}