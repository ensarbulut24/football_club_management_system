package domain.exception;

/**
 * Exception thrown when a ticket refund request is rejected due to
 * domain policy violation (e.g. within 24 hours of kickoff).
 */
public class RefundRejectedException extends RuntimeException {
    public RefundRejectedException(String message) {
        super(message);
    }
}
