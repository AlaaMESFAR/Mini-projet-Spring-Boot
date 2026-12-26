package spring.stages.exception;

// A business rule refuses the action
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
