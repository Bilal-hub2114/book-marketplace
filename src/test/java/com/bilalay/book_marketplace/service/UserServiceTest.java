package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.dto.LoginRequest;
import com.bilalay.book_marketplace.dto.RegisterRequest;
import com.bilalay.book_marketplace.dto.UserResponse;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.exception.DuplicateEmailException;
import com.bilalay.book_marketplace.exception.InvalidCredentialsException;
import com.bilalay.book_marketplace.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

     @Mock
    private UserRepository userRepository;

     @InjectMocks
    private UserService userService;

     @Test
    void registerUser_shouldNormalizeEmailEncodePasswordAndSaveUser(){
         RegisterRequest request = new RegisterRequest();
         request.setFullName(" Bilal Ay ");
         request.setEmail(" bilal@Example.COM ");
         request.setPassword("secret123");
         request.setCity(" Istanbul ");

         when(userRepository.existsByEmail("bilal@example.com")).thenReturn(false);
         when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
             User u = invocation.getArgument(0);
             u.setId(1L);
             return u;
         });

         UserResponse response = userService.registerUser(request);

         ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
         verify(userRepository).save(userCaptor.capture());
         User savedEntity = userCaptor.getValue();

         assertEquals("bilal@example.com", savedEntity.getEmail());
         assertEquals("Bilal Ay", savedEntity.getFullName());
         assertNotEquals("secret123", savedEntity.getPassword());
         assertTrue(new  BCryptPasswordEncoder().matches("secret123", savedEntity.getPassword()));
         assertNotNull(response);
     }

     @Test
    void registerUser_whenEmailAlreadyExitsts_shouldThrowDuplicateEmailException(){
         RegisterRequest request = new RegisterRequest();
         request.setEmail("bilal@example.com");
         request.setPassword("secret123");
         request.setCity(" Istanbul ");
         request.setFullName(" Istanbul ");

         when(userRepository.existsByEmail("bilal@example.com")).thenReturn(true);

         assertThrows(DuplicateEmailException.class,()-> userService.registerUser(request));
         verify(userRepository, never()).save(any());
     }
     @Test
    void login_whenPasswordDoesNotMatch_shouldThrowInvalidCredentialsException(){
         User user = new User();
         user.setId(1L);
         user.setEmail("bilal@example.com");
         user.setPassword(new BCryptPasswordEncoder().encode("correctPassword"));

         LoginRequest request = new LoginRequest();
         request.setEmail("bilal@example.com");
         request.setPassword("wrongPassword");

         when(userRepository.findByEmail("bilal@example.com")).thenReturn(Optional.of(user));

         assertThrows(InvalidCredentialsException.class,()-> userService.login(request));
     }
}
