package spring.stages.exception;

// The requested object does not exist
public class IntrouvableException extends RuntimeException {

    public IntrouvableException(String message) {
        super(message);
    }
}
