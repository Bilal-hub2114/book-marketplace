package com.bilalay.book_marketplace.service;

import java.util.Locale;
import com.bilalay.book_marketplace.dto.LoginRequest;
import com.bilalay.book_marketplace.dto.RegisterRequest;
import com.bilalay.book_marketplace.dto.UserResponse;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.exception.DuplicateEmailException;
import com.bilalay.book_marketplace.exception.InvalidCredentialsException;
import com.bilalay.book_marketplace.exception.ResourceNotFoundException;
import com.bilalay.book_marketplace.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public UserResponse registerUser(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("Bu e-posta adresi zaten kayıtlı.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCity(request.getCity().trim());

        User savedUser = userRepository.save(user);
        return UserResponse.fromEntity(savedUser);
    }

    public UserResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("E-posta veya şifre hatalı."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("E-posta veya şifre hatalı.");
        }

        return UserResponse.fromEntity(user);
    }

    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı, ID: " + id));
    }

    public UserResponse getUserById(Long id) {
        return UserResponse.fromEntity(getUserEntityById(id));
    }
}