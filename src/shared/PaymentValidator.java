package shared;

import java.util.Calendar;
import java.util.regex.Pattern;

public class PaymentValidator {

    /**
     * Validates the credit card number using the Luhn Algorithm (Mod 10).
     */
    public static boolean isValidLuhn(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty() || !cardNumber.matches("\\d+")) {
            return false;
        }

        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }

    /**
     * Analyzes the BIN (first 6 digits) and returns a detected network and type string.
     */
    public static String detectNetworkAndType(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 6) {
            return "Unknown - Unknown";
        }

        String network = "Unknown Network";
        if (cardNumber.startsWith("4")) {
            network = "Visa";
        } else if (cardNumber.matches("^5[1-5].*") || cardNumber.matches("^222[1-9].*") || cardNumber.matches("^22[3-9]\\d.*") || cardNumber.matches("^2[3-6]\\d{2}.*") || cardNumber.matches("^27[0-1]\\d.*") || cardNumber.matches("^2720.*")) {
            network = "Mastercard";
        } else if (cardNumber.startsWith("34") || cardNumber.startsWith("37")) {
            network = "American Express";
        }

        // Simple mock rule for Credit vs Debit detection for demonstration
        String type = "Credit";
        if (cardNumber.endsWith("0")) {
            type = "Debit";
        }

        return network + " - " + type;
    }

    /**
     * Validates Expiry Date (MM/YY format, not in the past).
     */
    public static boolean isValidExpiry(String expiry) {
        if (expiry == null) {
            return false;
        }

        // Kullanici '/' koymadan 0229 gibi 4 haneli girerse otomatik formatla
        if (Pattern.matches("^(0[1-9]|1[0-2])\\d{2}$", expiry)) {
            expiry = expiry.substring(0, 2) + "/" + expiry.substring(2);
        }

        if (!Pattern.matches("^(0[1-9]|1[0-2])/\\d{2}$", expiry)) {
            return false;
        }

        try {
            String[] parts = expiry.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]) + 2000;

            Calendar now = Calendar.getInstance();
            int currentYear = now.get(Calendar.YEAR);
            int currentMonth = now.get(Calendar.MONTH) + 1;

            if (year < currentYear) {
                return false;
            } else if (year == currentYear && month < currentMonth) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validates CVV (3 or 4 digits).
     */
    public static boolean isValidCvv(String cvv) {
        return cvv != null && Pattern.matches("^\\d{3,4}$", cvv);
    }
}
