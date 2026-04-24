package com.example.proxymed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.proxymed.data.dao.VisitDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Visit;

import java.util.List;

public class VisitListRepository {

    public interface ResultCallback<T> { void onResult(T result); }

    private final VisitDao visitDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public VisitListRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        visitDao = db.visitDao();
    }

    public void getById(int id, ResultCallback<Visit> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Visit result = visitDao.getById(id);
            mainHandler.post(() -> { if (callback != null) callback.onResult(result); });
        });
    }

    public void getAllVisits(ResultCallback<List<Visit>> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Visit> result = visitDao.getAllVisits();
            mainHandler.post(() -> { if (callback != null) callback.onResult(result); });
        });
    }

    public void update(Visit visit, Runnable onDone) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            visitDao.update(visit);
            mainHandler.post(() -> { if (onDone != null) onDone.run(); });
        });
    }

    public void insert(Visit visit, Runnable onDone) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            visitDao.insert(visit);
            mainHandler.post(() -> { if (onDone != null) onDone.run(); });
        });
    }

    public void delete(Visit visit, Runnable onDone) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            visitDao.delete(visit);
            mainHandler.post(() -> { if (onDone != null) onDone.run(); });
        });
    }
}