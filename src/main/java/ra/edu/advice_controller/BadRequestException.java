package ra.edu.advice_controller;
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

