package com.ecommerce.ims.auth.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce.ims.auth.entity.UserCredential;
import com.ecommerce.ims.auth.repository.UserCredentialRepository;

@Service
public class AuthService {

    @Autowired
    private UserCredentialRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    public String saveUser(UserCredential credential) {
        credential.setPassword(passwordEncoder.encode(credential.getPassword()));
        
        // Default to "USER" if they didn't specify a role during registration
        if (credential.getRole() == null || credential.getRole().trim().isEmpty()) {
            credential.setRole("USER");
        } else {
            // Force uppercase for consistency (e.g., "admin" -> "ADMIN")
            credential.setRole(credential.getRole().toUpperCase());
        }
        
        repository.save(credential);
        return "User added to the system successfully with role: " + credential.getRole();
    }

    public String generateToken(String username, String rawPassword) {
        Optional<UserCredential> userOpt = repository.findByUsername(username);
        
        if(userOpt.isPresent() && passwordEncoder.matches(rawPassword, userOpt.get().getPassword())) {
            // Pass BOTH the username and their database role to the JWT generator
            return jwtService.generateToken(username, userOpt.get().getRole());
        } else {
            throw new RuntimeException("Invalid Access: Incorrect Username or Password");
        }
    }

    public void validateToken(String token) {
        jwtService.validateToken(token);
    }
}