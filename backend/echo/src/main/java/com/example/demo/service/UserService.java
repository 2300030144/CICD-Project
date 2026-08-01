package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    public List<User> getAllUsers() {
        return repo.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return repo.findById(id);
    }

    public User updateUser(Long id, User updatedUser) {
        return repo.findById(id).map(user -> {

            if (updatedUser.getFullName() != null) {
                user.setFullName(updatedUser.getFullName());
            }

            if (updatedUser.getEmail() != null) {
                user.setEmail(updatedUser.getEmail());
            }

            return repo.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void deleteUser(Long id) {
        repo.deleteById(id);
    }
}
