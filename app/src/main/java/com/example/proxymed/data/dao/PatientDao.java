package com.example.proxymed.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.OnConflictStrategy;


import com.example.proxymed.data.entity.Patient;

import java.util.List;

@Dao
public interface PatientDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Patient patient);

    @Delete
    void delete(Patient patient);

    @Query("SELECT * FROM Patient ORDER BY id DESC")
    List<Patient> getAllPatients();
}