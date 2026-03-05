package com.example.proxymed.data.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "Doctor",
        indices = {@Index(value = {"numeroPraticien"}, unique = true)}
)
public class Doctor {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nom;
    private String prenom;

    private String numeroPraticien;

    private String specialite;

    public Doctor() {}

    public Doctor(String nom, String prenom, String numeroPraticien, String specialite) {
        this.nom = nom;
        this.prenom = prenom;
        this.numeroPraticien = numeroPraticien;
        this.specialite = specialite;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNumeroPraticien() { return numeroPraticien; }
    public void setNumeroPraticien(String numeroPraticien) { this.numeroPraticien = numeroPraticien; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
}