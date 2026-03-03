package com.example.proxymed.data.dto;

public class ResetPasswordDto {
    public String email;
    public String newPassword;
    public String confirmPassword;

    public ResetPasswordDto(String email, String newPassword, String confirmPassword) {
        this.email = email;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
}
