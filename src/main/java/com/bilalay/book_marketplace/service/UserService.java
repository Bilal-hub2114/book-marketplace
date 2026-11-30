package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }
    public User registerUser(User user){
        if(userRepository.existsByEmail(user.getEmail())){
            throw new IllegalArgumentException("Bu e-posta adersi zaten kayıtlı: " + user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User login(String email, String password){
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı"));
        if (!passwordEncoder.matches(password, user.getPassword())){
            throw new IllegalArgumentException("Hatalı şifre");
        }

        return user;
    }

    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunumadı, ID: "+id));
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

}
