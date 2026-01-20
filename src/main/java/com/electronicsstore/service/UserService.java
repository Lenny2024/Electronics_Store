package com.electronicsstore.service;

import com.electronicsstore.model.User;
import com.electronicsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getClients() {
        return userRepository.findAll().stream()
                .filter(u -> u.getUserType() == User.UserType.CLIENT)
                .toList();
    }

    public List<User> getSellers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getUserType() == User.UserType.SELLER)
                .toList();
    }

    public User createSeller(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        
        User seller = new User();
        seller.setUsername(username);
        seller.setEmail(email);
        seller.setPassword(password); // In production, hash the password
        seller.setUserType(User.UserType.SELLER);
        seller.setCreatedAt(java.time.LocalDateTime.now());
        
        return userRepository.save(seller);
    }

    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
}
