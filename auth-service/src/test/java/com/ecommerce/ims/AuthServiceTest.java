package com.ecommerce.ims;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.ims.auth.entity.UserCredential;
import com.ecommerce.ims.auth.repository.UserCredentialRepository;
import com.ecommerce.ims.auth.service.AuthService;
import com.ecommerce.ims.auth.service.JwtService;

/**
 * Unit tests for the AuthService using Mockito.
 * We mock the database (repository) and the password encoder so we are 
 * ONLY testing the isolated business logic of the service.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserCredentialRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    // InjectMocks automatically injects the @Mock objects above into the authService
    @InjectMocks
    private AuthService authService;

    private UserCredential testUser;

    @BeforeEach
    void setUp() {
        // This runs before EVERY test to give us a fresh user object
        testUser = new UserCredential();
        testUser.setUsername("testuser");
        testUser.setPassword("rawpassword");
        testUser.setEmail("test@ecommerce.com");
    }

    @Test
    void saveUser_ShouldAssignDefaultRole_WhenRoleIsMissing() {
        // Arrange: Tell the mocks what to do when they are called
        when(passwordEncoder.encode("rawpassword")).thenReturn("encodedpassword");
        when(repository.save(any(UserCredential.class))).thenReturn(testUser);

        // Act: Actually call the method we are testing
        String result = authService.saveUser(testUser);

        // Assert: Verify the results are exactly what we expect
        assertEquals("USER", testUser.getRole());
        assertEquals("User added to the system successfully with role: USER", result);
        verify(repository, times(1)).save(testUser); // Verify the database save was called exactly once
    }

    @Test
    void saveUser_ShouldUppercaseRole_WhenRoleIsProvided() {
        // Arrange
        testUser.setRole("admin"); // Lowercase role
        when(passwordEncoder.encode("rawpassword")).thenReturn("encodedpassword");
        when(repository.save(any(UserCredential.class))).thenReturn(testUser);

        // Act
        String result = authService.saveUser(testUser);

        // Assert
        assertEquals("ADMIN", testUser.getRole()); // It should have been forced to uppercase
        assertEquals("User added to the system successfully with role: ADMIN", result);
    }

    @Test
    void generateToken_ShouldReturnToken_WhenCredentialsAreValid() {
        // Arrange
        testUser.setRole("USER");
        testUser.setPassword("encodedpassword"); // Simulate what's in the DB
        
        when(repository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("rawpassword", "encodedpassword")).thenReturn(true);
        when(jwtService.generateToken("testuser", "USER")).thenReturn("mock-jwt-token");

        // Act
        String token = authService.generateToken("testuser", "rawpassword");

        // Assert
        assertEquals("mock-jwt-token", token);
    }

    @Test
    void generateToken_ShouldThrowException_WhenCredentialsAreInvalid() {
        // Arrange
        when(repository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", testUser.getPassword())).thenReturn(false);

        // Act & Assert: Verify that a RuntimeException is thrown
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.generateToken("testuser", "wrongpassword");
        });

        assertEquals("Invalid Access: Incorrect Username or Password", exception.getMessage());
    }
}