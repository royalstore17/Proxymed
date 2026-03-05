package com.example.proxymed.data.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.proxymed.data.dao.DoctorDao;
import com.example.proxymed.data.dao.NurseDao;
import com.example.proxymed.data.dao.PatientDao;
import com.example.proxymed.data.dao.VisitDao;
import com.example.proxymed.data.entity.Doctor;
import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.data.entity.Patient;
import com.example.proxymed.data.entity.Visit;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                Nurse.class,
                Doctor.class,
                Patient.class,
                Visit.class
        },
        version = 9,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // DAO
    public abstract NurseDao nurseDao();
    public abstract DoctorDao doctorDao();
    public abstract PatientDao patientDao();
    public abstract VisitDao visitDao();

    private static volatile AppDatabase INSTANCE;

    // Executor pour threads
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

                            // juste pour le développement
                            .fallbackToDestructiveMigration()

                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);

                                    databaseWriteExecutor.execute(() -> {
                                        AppDatabase database = getInstance(context);
                                        DoctorDao doctorDao = database.doctorDao();

                                        if (doctorDao.countDoctors() == 0) {
                                            doctorDao.insert(new Doctor("Fomkoung","Michael","DOC-1001","Médecine générale"));
                                            doctorDao.insert(new Doctor("Girad","Samuel","DOC-2002","Cardiologie"));
                                            doctorDao.insert(new Doctor("Kouki","Rayan","DOC-3003","Dermatologie"));
                                        }
                                    });
                                }
                            })

                            .build();
                }
            }
        }

        return INSTANCE;
    }
}