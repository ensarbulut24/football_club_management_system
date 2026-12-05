package domain.exception;

/**
 * Exception thrown when a payment fails during a transaction.
 * 
 * This ensures that atomic transactions (like ticket purchases)
 * are aborted correctly without creating "ghost" entities in the system.
 */
public class PaymentFailedException extends RuntimeException {

    public PaymentFailedException(String message) {
        super(message);
    }
}
