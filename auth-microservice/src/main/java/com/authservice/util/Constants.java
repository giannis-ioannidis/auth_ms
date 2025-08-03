package com.authservice.util;

public class Constants {
    
    // JWT Constants
    public static final String JWT_HEADER = "Authorization";
    public static final String JWT_TOKEN_PREFIX = "Bearer ";
    
    // API Endpoints
    public static final String AUTH_BASE_URL = "/api/auth";
    public static final String USER_BASE_URL = "/api/user";
    
    // Email Templates
    public static final String VERIFICATION_EMAIL_SUBJECT = "Verify Your Email Address";
    public static final String PASSWORD_RESET_EMAIL_SUBJECT = "Password Reset Request";
    
    // Token Expiry Times (in milliseconds)
    public static final long VERIFICATION_TOKEN_EXPIRY = 24 * 60 * 60 * 1000; // 24 hours
    public static final long PASSWORD_RESET_TOKEN_EXPIRY = 60 * 60 * 1000; // 1 hour
    
    // Validation Messages
    public static final String USERNAME_REQUIRED = "Username is required";
    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String PASSWORD_REQUIRED = "Password is required";
    public static final String INVALID_EMAIL = "Please provide a valid email address";
    public static final String PASSWORD_MIN_LENGTH = "Password must be at least 6 characters";
    
    private Constants() {
        // Utility class
    }
}