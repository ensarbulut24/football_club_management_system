package infrastructure;

/**
 * External API integration simulation for payment and refund processing.
 * 
 * Handles communication with the Bank/Payment system API.
 * 
 * From Class Diagram (Figure 1):
 *   - Methods: authorize3DSecure(data) : boolean
 *              processRefund(transactionId) : boolean
 * 
 * From Activity Diagram (Figure 7, 8):
 *   Acts as the decisive node for completing ticket purchases and refunds.
 */
public class PaymentGatewayAPI {

    /**
     * Simulates processing a 3D Secure payment.
     * 
     * From Class Diagram: authorize3DSecure(data) : boolean
     *
     * @param paymentData simulated credit card/payment details string
     * @return true if authorized, false if declined (simulated)
     */
    public boolean authorize3DSecure(String paymentData) {
        // Simulate network delay
        try { Thread.sleep(500); } catch (InterruptedException e) {}

        if (paymentData != null && paymentData.toUpperCase(java.util.Locale.ENGLISH).contains("DECLINE")) {
            return false; // Simulated Decline
        }

        if (paymentData == null || !paymentData.contains(",")) {
            throw new IllegalArgumentException("Invalid payment format. Expected 'cardNumber,expiry,cvv'.");
        }

        String[] parts = paymentData.split(",");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid payment details provided.");
        }

        String cardNumber = parts[0].trim();
        String expiry = parts[1].trim();
        String cvv = parts[2].trim();

        if (!shared.PaymentValidator.isValidLuhn(cardNumber)) {
            throw new IllegalArgumentException("Invalid card format (Luhn check failed).");
        }
        if (!shared.PaymentValidator.isValidExpiry(expiry)) {
            throw new IllegalArgumentException("Invalid expiry date. Must be MM/YY and not in the past.");
        }
        if (!shared.PaymentValidator.isValidCvv(cvv)) {
            throw new IllegalArgumentException("Invalid CVV/CVC format.");
        }

        // Print clean detected card info
        System.out.println("  Detected Card: " + shared.PaymentValidator.detectNetworkAndType(cardNumber));

        return true;
    }

    /**
     * Simulates processing a refund with the bank.
     * 
     * From Class Diagram: processRefund(transactionId) : boolean
     *
     * @param transactionId the original payment transaction ID
     * @return true if refund is successful, false otherwise
     */
    public boolean processRefund(String transactionId) {
        // System.out.println("[API - PaymentGateway] Processing refund for transaction ID: " + transactionId);
        
        // Simulate network delay
        try { Thread.sleep(300); } catch (InterruptedException e) {}

        // For simulation, we assume refunds generally succeed unless transaction is malformed
        if (transactionId == null || transactionId.isEmpty()) {
            // System.out.println("[API - PaymentGateway] Refund FAILED: Invalid transaction ID.");
            return false;
        }

        // System.out.println("[API - PaymentGateway] Refund Processed SUCCESSFULLY.");
        return true;
    }
}
