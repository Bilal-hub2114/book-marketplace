package com.bilalay.book_marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message ="Ad soyad boş bırakılamaz")
    @Column(nullable=false)
    private String fullName;

    @Email(message = "Geçerli bir e-posta adresi giriniz")
    @Column(nullable=false, unique =true)
    private String email;

    @NotBlank(message = "Şifre boş bırakılamaz")
    @Column(nullable=false)
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String city;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }

    public User() {}

        public Long getId () {
            return id;
        }
        public void setId (Long id){
            this.id = id;
        }

        public String getFullName(){return fullName;}
        public void setFullName(String fullName){this.fullName=fullName;}

    public String getEmail(){return email;}
        public void setEmail(String email){this.email=email;}

    public String getPassword(){return password;}
    public void setPassword(String password){this.password=password;}

    public String getCity(){return city;}
    public void setCity(String city){this.city=city;}

    public LocalDateTime getCreatedAt(){return createdAt;}

}
