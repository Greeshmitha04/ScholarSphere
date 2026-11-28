
package com.scholarsphere.authservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AppUserRepository users;

    @Mock
    private JwtService jwt;

    @InjectMocks
    private AuthController controller;

    @Test
    void testHealth() {
        assertEquals("UP", controller.health().get("status"));
    }

    @Test
    void testInvalidLogin() {

        when(users.findByEmailIgnoreCase("wrong@gmail.com"))
            .thenReturn(Optional.empty());

        ResponseEntity<?> result = controller.login(
            new AuthController.LoginRequest(
                "wrong@gmail.com", "wrong123"
            )
        );

        assertEquals(401, result.getStatusCode().value());
    }

    @Test
    void testMissingCredentials() {

        ResponseEntity<?> result = controller.login(
            new AuthController.LoginRequest(null, null)
        );

        assertEquals(401, result.getStatusCode().value());
    }

    @Test
    void testInvalidRegistration() {

        ResponseEntity<?> result = controller.registerUser(
            new AuthController.RegisterRequest(
                "Test User", "test@gmail.com", "123"
            )
        );

        assertEquals(400, result.getStatusCode().value());
    }

    @Test
    void testDuplicateRegistration() {

        when(users.findByEmailIgnoreCase("test@gmail.com"))
            .thenReturn(Optional.of(
                new AppUser("Test User", "test@gmail.com",
                    "hashedPassword", "USER")
            ));

        ResponseEntity<?> result = controller.registerUser(
            new AuthController.RegisterRequest(
                "Test User", "test@gmail.com", "password123"
            )
        );

        assertEquals(409, result.getStatusCode().value());
    }
}
