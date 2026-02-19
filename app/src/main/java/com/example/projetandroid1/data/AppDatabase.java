package com.example.projetandroid1.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase { //la base de données, ca contient les entités et donne accès au DAO, une seule doit exister sinon erreur
    public abstract UserDao userDao();

    private static AppDatabase instance;

    public static AppDatabase getDatabase(Context context) {
        if(instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "app_database").build();
        }

        return instance;
    }
}
