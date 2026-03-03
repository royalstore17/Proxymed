package com.example.proxymed.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.proxymed.data.dao.VisitDao;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.entity.Visit;
import com.example.proxymed.viewmodel.VisitListViewModel;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VisitListRepository {

    private final VisitDao visitDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public VisitListRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        visitDao = db.visitDao();
    }

    public void getAllVisits(VisitListViewModel.VisitsCallback callback) {
        executor.execute(() -> {
            List<Visit> result = visitDao.getAllVisits();
            mainHandler.post(() -> {
                if (callback != null) callback.onResult(result);
            });
        });
    }

    public void insert(Visit visit, Runnable onDone) {
        executor.execute(() -> {
            visitDao.insert(visit);
            mainHandler.post(() -> {
                if (onDone != null) onDone.run();
            });
        });
    }

    public void delete(Visit visit, Runnable onDone) {
        executor.execute(() -> {
            visitDao.delete(visit);
            mainHandler.post(() -> {
                if (onDone != null) onDone.run();
            });
        });
    }
}