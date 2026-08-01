package com.example.demo;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.UserService;

@RestController
@CrossOrigin
public class UserController {

    @Autowired
    private UserRepository repo;

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    // --------------------------
    // SIGNUP (REGISTER USER)
    // --------------------------
    @PostMapping("/signup")
    public Map<String, String> signup(@RequestBody User user) {

        Map<String, String> response = new HashMap<>();

        if (repo.existsByEmail(user.getEmail())) {
            response.put("message", "Email already registered");
            return response;
        }

        // Hash password
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        // Assign ROLE_USER by default
        Role roleUser = roleRepo.findByName("ROLE_USER")
                .orElseGet(() -> roleRepo.save(new Role("ROLE_USER")));

        Set<Role> roles = new HashSet<>();
        roles.add(roleUser);
        user.setRoles(roles);

        repo.save(user);

        response.put("message", "User registered successfully");
        return response;
    }

    // --------------------------
    // LOGIN (RETURN JWT TOKEN)
    // --------------------------
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User user) {

        Map<String, String> response = new HashMap<>();

        Optional<User> existingUserOpt = repo.findByEmail(user.getEmail());

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();

            // Compare hashed passwords
            if (passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {

                // Generate JWT
                String token = jwtUtil.generateToken(user.getEmail());

                response.put("message", "Login successful");
                response.put("token", token);

                return response;
            }
        }

        response.put("message", "Invalid email or password");
        return response;
    }

    // --------------------------
    // GET ALL USERS (ADMIN ONLY)
    // --------------------------
    @GetMapping("/admin/users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // --------------------------
    // GET USER BY ID (ADMIN OR SAME USER)
    // --------------------------
    @GetMapping("/users/{id}")
    public Object getUser(@PathVariable Long id,
                          @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);
        String loggedInEmail = jwtUtil.extractEmail(token);

        Optional<User> targetUser = userService.getUserById(id);

        if (!targetUser.isPresent()) {
            return "User not found";
        }

        User user = targetUser.get();

        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getFullName().equals("ROLE_ADMIN"));

        if (user.getEmail().equals(loggedInEmail) || isAdmin) {
            return user;
        }

        return "Unauthorized";
    }

    // --------------------------
    // UPDATE USER (USER ONLY)
    // --------------------------
    @PutMapping("/users/{id}")
    public Object updateUser(
            @PathVariable Long id,
            @RequestBody User updatedUser,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);
        String loggedInEmail = jwtUtil.extractEmail(token);

        Optional<User> target = userService.getUserById(id);
        if (!target.isPresent()) {
            return "User not found";
        }

        if (!target.get().getEmail().equals(loggedInEmail)) {
            return "Unauthorized";
        }

        return userService.updateUser(id, updatedUser);
    }

    // --------------------------
    // DELETE USER (ADMIN ONLY)
    // --------------------------
    @DeleteMapping("/admin/users/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "User deleted successfully";
    }
}
