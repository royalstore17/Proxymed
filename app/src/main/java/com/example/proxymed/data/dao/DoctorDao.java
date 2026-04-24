package com.example.proxymed.data.dao;

import androidx.room.ColumnInfo;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proxymed.data.entity.Doctor;

import java.util.List;

@Dao
public interface DoctorDao {

    @Query("SELECT * FROM Doctor WHERE id = :id LIMIT 1")
    Doctor findById(int id);

    @Query("SELECT * FROM Doctor WHERE numeroPraticien = :numero LIMIT 1")
    Doctor findByNumero(String numero);

    @Query("SELECT * FROM Doctor")
    List<Doctor> getAllDoctors();

    @Query("SELECT COUNT(*) FROM Doctor")
    int countDoctors();

    @Insert
    long insert(Doctor doctor);
}