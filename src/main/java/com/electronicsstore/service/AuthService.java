package com.electronicsstore.service;

import com.electronicsstore.model.User;
import com.electronicsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    // Simple session management (in production, use proper session management or JWT)
    private Map<String, User> sessions = new HashMap<>();

    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Simple password check (in production, use password hashing)
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }
        
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, user);
        return sessionId;
    }

    public String register(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password); // In production, hash the password
        user.setUserType(User.UserType.CLIENT);
        user.setCreatedAt(java.time.LocalDateTime.now());
        
        user = userRepository.save(user);
        
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, user);
        return sessionId;
    }

    public User getUserBySession(String sessionId) {
        return sessions.get(sessionId);
    }

    public void logout(String sessionId) {
        sessions.remove(sessionId);
    }

    public boolean isAuthenticated(String sessionId) {
        return sessions.containsKey(sessionId);
    }
}
