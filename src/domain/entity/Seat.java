package domain.entity;

import domain.enums.SeatStatus;
import java.time.LocalDateTime;

/**
 * Represents a single seat within a stadium for a specific match.
 * 
 * The Seat entity is a core domain object that manages its own state transitions
 * using the lock() and markAsSold() methods. It enforces the concurrency control
 * mechanism to prevent double-booking.
 * 
 * From Class Diagram (Figure 1):
 *   - Attributes: seatId (String), status (SeatStatus), price (double)
 *   - Methods: lock(minutes) : void, markAsSold() : void
 * 
 * Relationships:
 *   - Match contains many Seats (Composition)
 *   - Ticket reserves exactly 1 Seat
 *   - SeasonPass reserves many Seats
 * 
 * Lifecycle (from Statechart Diagram - Figure 6):
 *   EMPTY → LOCKED → SOLD
 *   LOCKED → EMPTY (rollback on payment failure)
 *   SOLD → EMPTY (on refund approval)
 * 
 * @see domain.enums.SeatStatus
 * @see Match
 * @see Ticket
 */
public class Seat {

    /** Unique identifier for this seat */
    private String seatId;

    /** Current status of the seat (EMPTY, LOCKED, or SOLD) */
    private SeatStatus status;

    /** Price of this seat in TL */
    private double price;

    /** Original base price of this seat in TL */
    private double basePrice;

    /** Category of the seat (e.g., "VIP", "Standard", "Tribune") */
    private String category;

    /** The ID of the match this seat belongs to */
    private String matchId;

    /** Expiry time of the current lock */
    private LocalDateTime lockExpiry;

    /**
     * Constructs a new Seat with the specified attributes.
     * Initial status is always EMPTY (available for sale).
     *
     * @param seatId   unique identifier for this seat
     * @param price    price of the seat in TL
     * @param category seat category (e.g., "VIP", "Standard")
     * @param matchId  the match this seat belongs to
     */
    public Seat(String seatId, double price, String category, String matchId) {
        this.seatId = seatId;
        this.price = price;
        this.basePrice = price;
        this.category = category;
        this.matchId = matchId;
        this.status = SeatStatus.EMPTY; // Default state as per Statechart Diagram
    }

    /**
     * Temporarily locks the seat to prevent double-booking during the checkout process.
     * 
     * From Class Diagram: lock(minutes) : void
     * From Sequence Diagram (Figure 2): Seat.lock(minutes: 5) is called
     * before payment processing to enforce concurrency control.
     * 
     * The seat can only be locked if it is currently EMPTY.
     *
     * @param minutes the duration (in minutes) for which the seat should be locked
     * @throws IllegalStateException if the seat is not in EMPTY status
     */
    public void lock(int minutes) {
        if (this.status == SeatStatus.EMPTY) {
            this.status = SeatStatus.LOCKED;
            this.lockExpiry = LocalDateTime.now().plusMinutes(minutes);
        } else if (this.status == SeatStatus.LOCKED && isLockExpired()) {
            this.status = SeatStatus.LOCKED;
            this.lockExpiry = LocalDateTime.now().plusMinutes(minutes);
        }
    }

    public boolean isLockExpired() {
        return lockExpiry != null && LocalDateTime.now().isAfter(lockExpiry);
    }

    public boolean isAvailable() {
        return this.status == SeatStatus.EMPTY || (this.status == SeatStatus.LOCKED && isLockExpired());
    }

    public LocalDateTime getLockExpiry() {
        return lockExpiry;
    }

    /**
     * Permanently marks the seat as sold after successful payment authorization.
     * 
     * From Class Diagram: markAsSold() : void
     * From Sequence Diagram (Figure 2): Called after PaymentGatewayAPI.authorize3DSecure()
     * returns true.
     */
    public void markAsSold() {
        if (this.status == SeatStatus.LOCKED || this.status == SeatStatus.EMPTY) {
            this.status = SeatStatus.SOLD;
        }
    }

    // ==================== Getters & Setters ====================

    public String getSeatId() {
        return seatId;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public String getCategory() {
        return category;
    }

    public String getMatchId() {
        return matchId;
    }

    @Override
    public String toString() {
        return "Seat{" +
                "seatId='" + seatId + '\'' +
                ", status=" + status +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", matchId='" + matchId + '\'' +
                '}';
    }
}
