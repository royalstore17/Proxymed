package com.example.projetandroid1.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface UserDao { //le fichier sert a mettre les query de base pour les commandes de BD

    @Insert
    void insert(User user);

    @Query("SELECT * FROM users") //@Query pour call une commande SQL
    List<User> getAll();
}
