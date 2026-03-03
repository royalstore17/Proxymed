package com.example.proxymed.data.dto;

public class SignUpDto {
    public String nom;
    public String prenom;
    public String adresse;
    public String email;
    public String telephone;
    public String password;

    public SignUpDto(String nom, String prenom, String adresse,
                     String email, String telephone, String password) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
        this.password = password;
    }
}