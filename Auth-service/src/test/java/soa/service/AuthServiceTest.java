
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import soa.Auth_service.entity.User;
import soa.repo.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
            "Shaik Poonisha",
            "poonisha.test@example.com",
            "Test@12345",
            "USER"
        );
    }

    // Test 1: Successful registration
    @Test
    void testRegisterSuccess() {

        when(userRepository.existsByEmail(user.getEmail()))
            .thenReturn(false);

        when(passwordEncoder.encode("Test@12345"))
            .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        User result = authService.register(user);

        assertNotNull(result);
        assertEquals("encodedPassword", result.getPassword());
        assertEquals("USER", result.getRole());

        verify(userRepository).save(user);
    }

    // Test 2: Duplicate email registration
    @Test
    void testRegisterDuplicateEmail() {

        when(userRepository.existsByEmail(user.getEmail()))
            .thenReturn(true);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> authService.register(user)
        );

        assertEquals(
            "Email already registered",
            exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // Test 3: Default role assignment
    @Test
    void testRegisterWithDefaultRole() {

        user.setRole(null);

        when(userRepository.existsByEmail(user.getEmail()))
            .thenReturn(false);

        when(passwordEncoder.encode("Test@12345"))
            .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        User result = authService.register(user);

        assertEquals("USER", result.getRole());
    }

    // Test 4: Successful login
    @Test
    void testLoginSuccess() {

        when(userRepository.findByEmail(user.getEmail()))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            "Test@12345", "Test@12345"
        )).thenReturn(true);

        User result = authService.login(
            "poonisha.test@example.com",
            "Test@12345"
        );

        assertNotNull(result);
        assertEquals("poonisha.test@example.com", result.getEmail());
    }

    // Test 5: Login with incorrect password
    @Test
    void testLoginInvalidPassword() {

        when(userRepository.findByEmail(user.getEmail()))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            "WrongPassword123", "Test@12345"
        )).thenReturn(false);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> authService.login(
                "poonisha.test@example.com",
                "WrongPassword123"
            )
        );

        assertEquals("Invalid password", exception.getMessage());
    }

    // Test 6: Login with unregistered email
    @Test
    void testLoginUserNotFound() {

        when(userRepository.findByEmail(user.getEmail()))
            .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> authService.login(
                "poonisha.test@example.com",
                "Test@12345"
            )
        );

        assertEquals("User not found", exception.getMessage());
    }
}
