package spring.stages.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class JwtUtilTest {

    @Test
    public void unSecretAbsentOuCourtEstRefuse() {
        for (String secret : new String[] { "", "change-me", "x".repeat(31) }) {
            Exception e = assertThrows(SecretInvalideException.class, () -> new JwtUtil(secret));
            assertTrue(e.getMessage().contains("JWT_SECRET est absent ou trop court"));
            assertFalse(e.getMessage().contains("change-me"));
        }
        assertDoesNotThrow(() -> new JwtUtil("x".repeat(32)));
    }
}
