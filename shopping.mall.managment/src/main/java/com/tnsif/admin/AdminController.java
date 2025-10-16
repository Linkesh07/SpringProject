package com.tnsif.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/users")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    // 1️⃣ GET - Retrieve all users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }

    // 2️⃣ GET - Retrieve user by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Collections.singletonMap("error", "❌ User not found with ID " + id)));
    }

    // 3️⃣ POST - Create a new user
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        userRepository.save(user);
        return ResponseEntity.ok(Collections.singletonMap("message", "✅ User created successfully!"));
    }

    // 4️⃣ PUT - Update an existing user (full update)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        return userRepository.findById(id).map(user -> {
            user.setUsername(updatedUser.getUsername());
            user.setPassword(updatedUser.getPassword());
            user.setRole(updatedUser.getRole());
            userRepository.save(user);
            return ResponseEntity.ok(Collections.singletonMap("message", "✅ User updated successfully!"));
        }).orElseGet(() -> ResponseEntity.status(404)
                .body(Collections.singletonMap("error", "❌ User not found with ID " + id)));
    }

    // 5️⃣ PATCH - Partial update (only selected fields)
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchUser(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Collections.singletonMap("error", "❌ User not found with ID " + id));
        }

        User user = optionalUser.get();
        updates.forEach((key, value) -> {
            switch (key) {
                case "username":
                    user.setUsername((String) value);
                    break;
                case "password":
                    user.setPassword((String) value);
                    break;
                case "role":
                    user.setRole((String) value);
                    break;
            }
        });
        userRepository.save(user);
        return ResponseEntity.ok(Collections.singletonMap("message", "✏️ User partially updated!"));
    }

    // 6️⃣ DELETE - Delete user by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok(Collections.singletonMap("message", "🗑️ User deleted successfully!"));
        } else {
            return ResponseEntity.status(404)
                    .body(Collections.singletonMap("error", "❌ User not found with ID " + id));
        }
    }
}