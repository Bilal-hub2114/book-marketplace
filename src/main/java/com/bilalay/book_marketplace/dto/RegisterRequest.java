package com.bilalay.book_marketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message ="Ad soyad boş bırakılamaz")
    private String fullName;

    @NotBlank(message = "E-posta boş bırakılamaz")
    @Email(message ="Geçerli bir e-posta adresi giriniz")
    private String email;

    @NotBlank(message="Şifre boş bırakılamaz")
    @Size(min= 6,message = "Şifre en az 6 karakter olmalıdır")
    private String password;

    @NotBlank(message="Şehir boş bırakılamaz")
    private String city;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
