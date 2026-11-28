
package soa.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private final String email = "poonisha.test@example.com";
    private final String role = "USER";

    @BeforeEach
    void setUp() {

        jwtUtil = new JwtUtil();

        // Generate a test-only 256-bit signing key
        byte[] key = new byte[32];

        for (int i = 0; i < key.length; i++) {
            key[i] = (byte) (i + 1);
        }

        String testSecret = Base64.getEncoder()
                .encodeToString(key);

        ReflectionTestUtils.setField(
                jwtUtil, "secret", testSecret);

        ReflectionTestUtils.setField(
                jwtUtil, "expiration", 60000L);
    }

    // Test 1: Generate JWT token
    @Test
    void testGenerateToken() {

        String token = jwtUtil.generateToken(email, role);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // Test 2: Extract email from token
    @Test
    void testExtractEmail() {

        String token = jwtUtil.generateToken(email, role);

        String extractedEmail = jwtUtil.extractEmail(token);

        assertEquals(email, extractedEmail);
    }

    // Test 3: Extract role from token
    @Test
    void testExtractRole() {

        String token = jwtUtil.generateToken(email, role);

        String extractedRole = jwtUtil.extractRole(token);

        assertEquals(role, extractedRole);
    }

    // Test 4: Validate correct token
    @Test
    void testValidateTokenSuccess() {

        String token = jwtUtil.generateToken(email, role);

        boolean result = jwtUtil.validateToken(token, email);

        assertTrue(result);
    }

    // Test 5: Validate token with wrong email
    @Test
    void testValidateTokenWrongEmail() {

        String token = jwtUtil.generateToken(email, role);

        boolean result = jwtUtil.validateToken(
                token, "wrong@example.com");

        assertFalse(result);
    }

    // Test 6: Validate malformed token
    @Test
    void testValidateInvalidToken() {

        boolean result = jwtUtil.validateToken(
                "invalid.token.value", email);

        assertFalse(result);
    }

    // Test 7: Reject invalid role
    @Test
    void testGenerateTokenWithInvalidRole() {

        assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.generateToken(email, "GUEST"));
    }
}
