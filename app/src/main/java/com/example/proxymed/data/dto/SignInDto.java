package com.example.proxymed.data.dto;

public class SignInDto {
    public String email;
    public String password;

    public SignInDto(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
