package com.authservice.service;

import com.authservice.dto.AuthResponse;
import com.authservice.dto.LoginRequest;
import com.authservice.dto.RegisterRequest;
import com.authservice.entity.User;
import com.authservice.exception.InvalidTokenException;
import com.authservice.exception.UserAlreadyExistsException;
import com.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    public AuthResponse register(RegisterRequest request) {
        // Check if user already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            User existingUser = userRepository.findByEmail(request.getEmail()).orElse(null);
            if (existingUser != null && existingUser.isVerified()) {
                throw new UserAlreadyExistsException("Email already registered and verified");
            } else if (existingUser != null) {
                // Resend verification email
                String verificationToken = UUID.randomUUID().toString();
                existingUser.setVerificationToken(verificationToken);
                userRepository.save(existingUser);
                emailService.sendVerificationEmail(existingUser.getEmail(), verificationToken);
                return new AuthResponse("Verification email resent. Please check your inbox.");
            }
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        String verificationToken = UUID.randomUUID().toString();
        user.setVerificationToken(verificationToken);
        
        userRepository.save(user);
        
        // Send verification email
        emailService.sendVerificationEmail(user.getEmail(), verificationToken);
        
        return new AuthResponse("Registration successful! Please check your email to verify your account.");
    }
    
    public AuthResponse login(LoginRequest request) {
        try {
            // Authenticate user
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            
            User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
            
            // Check if user is verified
            if (!user.isVerified()) {
                throw new DisabledException("Please verify your email before logging in");
            }
            
            // Generate JWT token
            String token = jwtService.generateToken(user);
            
            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(), 
                user.getUsername(), 
                user.getEmail()
            );
            
            return new AuthResponse("Login successful", token, userInfo);
            
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid username or password");
        } catch (DisabledException e) {
            throw new DisabledException("Please verify your email before logging in");
        }
    }
    
    public AuthResponse verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
            .orElseThrow(() -> new InvalidTokenException("Invalid or expired verification token"));
        
        user.setVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);
        
        return new AuthResponse("Email verified successfully! You can now log in.");
    }
    
    public AuthResponse forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
            .orElse(null);
        
        if (user == null) {
            // Don't reveal if email exists for security
            return new AuthResponse("If the email exists, a password reset link has been sent.");
        }
        
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // 1 hour expiry
        userRepository.save(user);
        
        emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
        
        return new AuthResponse("If the email exists, a password reset link has been sent.");
    }
    
    public AuthResponse resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetTokenAndExpiryAfter(token, LocalDateTime.now())
            .orElseThrow(() -> new InvalidTokenException("Invalid or expired reset token"));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        
        return new AuthResponse("Password reset successfully!");
    }
}