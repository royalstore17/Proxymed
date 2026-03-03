package com.example.proxymed.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.proxymed.data.entity.Visit;

import java.util.List;

@Dao
public interface VisitDao {

    @Insert
    void insert(Visit visit);

    @Delete
    void delete(Visit visit);

    @Query("SELECT * FROM Visit ORDER BY id DESC")
    List<Visit> getAllVisits();

    @Query("DELETE FROM Visit WHERE id = :id")
    void deleteById(int id);
}