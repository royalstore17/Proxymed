package com.example.proxymed.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.proxymed.data.entity.Visit;

import java.util.List;

@Dao
public interface VisitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Visit visit);

    @Update
    int update(Visit visit);

    @Delete
    void delete(Visit visit);

    @Query("SELECT * FROM Visit ORDER BY id DESC")
    List<Visit> getAllVisits();

    @Query("DELETE FROM Visit WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM Visit WHERE id = :id LIMIT 1")
    Visit getById(int id);

    @Query("UPDATE Visit SET doctorNote = :note WHERE id = :id")
    int updateDoctorNote(int id, String note);

    @Query("UPDATE Visit SET archived = 1 WHERE id = :id")
    int archiveVisit(int id);
}