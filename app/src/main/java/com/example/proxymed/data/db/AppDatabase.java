package com.example.proxymed.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.proxymed.data.dao.NurseDao;
import com.example.proxymed.data.dao.PatientDao;
import com.example.proxymed.data.dao.VisitDao;
import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.data.entity.Visit;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Nurse.class, Visit.class, Patient.class},
        version = 5,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract NurseDao nurseDao();
    public abstract VisitDao visitDao();
    public abstract PatientDao patientDao();

    private static volatile AppDatabase INSTANCE;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "proxymed"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}