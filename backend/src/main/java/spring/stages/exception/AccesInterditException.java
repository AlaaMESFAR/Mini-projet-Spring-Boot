package spring.stages.exception;

// The object belongs to someone else
public class AccesInterditException extends RuntimeException {

    public AccesInterditException(String message) {
        super(message);
    }
}
