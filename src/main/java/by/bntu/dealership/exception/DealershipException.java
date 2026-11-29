package by.bntu.dealership.exception;

public class DealershipException extends RuntimeException {
    public DealershipException(String message) {
        super(message);
    }

    public DealershipException(String message, Throwable cause) {
        super(message, cause);
    }
}

