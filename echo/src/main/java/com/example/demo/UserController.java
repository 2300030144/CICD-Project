package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin 
public class UserController {

    @Autowired
    private UserRepository repo;

    @PostMapping("/signup")
    public String signup(@RequestBody User user) {
        if (repo.existsByEmail(user.getEmail())) {
            return "Email already registered";
        }

        repo.save(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody User user) {
        User existingUser = repo.findByEmail(user.getEmail());  

        if (existingUser != null && existingUser.getPassword().equals(user.getPassword())) {
            return "Login successful";
        }

        return "Invalid email or password";
    }
}