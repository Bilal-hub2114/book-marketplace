package com.bilalay.book_marketplace.controller;

import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody User user){
        User createdUser= userService.registerUser(user);
        return new ResponseEntity<>(createdUser,HttpStatus.CREATED);
    }
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody Map<String,String> credentials){
        User user= userService.login(credentials.get("email"),credentials.get("password"));
        return ResponseEntity.ok(user);
    }
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id){
        return ResponseEntity.ok(userService.getUserById(id));
    }
    @GetMapping()
    public ResponseEntity<List<User>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }

}
