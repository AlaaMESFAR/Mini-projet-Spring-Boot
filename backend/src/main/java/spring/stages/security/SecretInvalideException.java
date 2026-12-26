package spring.stages.security;

// JWT_SECRET is missing or too short
public class SecretInvalideException extends RuntimeException {

    public SecretInvalideException(String message) {
        super(message);
    }
}
