package com.example.proxymed.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;
import androidx.room.OnConflictStrategy;


import com.example.proxymed.data.entity.Nurse;
import java.util.List;

@Dao
public interface NurseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Nurse nurse);

    @Query("SELECT * FROM Nurse WHERE email = :email LIMIT 1")
    Nurse findByEmail(String email);

    @Query("SELECT * FROM Nurse WHERE id = :id LIMIT 1")
    Nurse findById(int id);

    @Query("SELECT * FROM Nurse WHERE email = :email AND password = :password LIMIT 1")
    Nurse signIn(String email, String password);

    @Query("SELECT * FROM Nurse ORDER BY id DESC")
    List<Nurse> getAll();

    @Query("UPDATE Nurse SET password = :newPassword WHERE email = :email")
    int updatePassword(String email, String newPassword);

    @Delete
    void delete(Nurse nurse);

    @Update
    int update(Nurse nurse);
}