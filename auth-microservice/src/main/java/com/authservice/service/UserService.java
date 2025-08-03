package com.authservice.service;

import com.authservice.entity.User;
import com.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    public User updateProfile(Long userId, Map<String, String> updates) {
        User user = getUserById(userId);
        
        if (updates.containsKey("username")) {
            String newUsername = updates.get("username");
            if (userRepository.existsByUsername(newUsername) && !user.getUsername().equals(newUsername)) {
                throw new RuntimeException("Username already exists");
            }
            user.setUsername(newUsername);
        }
        
        if (updates.containsKey("email")) {
            String newEmail = updates.get("email");
            if (userRepository.existsByEmail(newEmail) && !user.getEmail().equals(newEmail)) {
                throw new RuntimeException("Email already exists");
            }
            user.setEmail(newEmail);
            user.setVerified(false); // Need to verify new email
            // TODO: Send verification email for new email
        }
        
        return userRepository.save(user);
    }
    
    public void deleteAccount(Long userId) {
        User user = getUserById(userId);
        userRepository.delete(user);
    }
    
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getUserById(userId);
        
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}