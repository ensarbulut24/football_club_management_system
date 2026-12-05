package domain.enums;

/**
 * Enumeration representing the lifecycle states of a Seat entity.
 * 
 * States:
 * - EMPTY: Seat is available for public sale (initial state after match creation).
 * - LOCKED: Seat is temporarily held during the checkout/payment process to prevent double-booking.
 * - SOLD: Seat has been successfully purchased and is no longer available.
 * 
 * State Transitions (from Statechart Diagram - Figure 6):
 *   [Init] --> EMPTY (via SystemAdmin.createMatch)
 *   EMPTY --> LOCKED (via Seat.lock(minutes) + updateStatus)
 *   LOCKED --> SOLD (via Seat.markAsSold() + updateStatus, when payment authorized)
 *   LOCKED --> EMPTY (via updateStatus, when payment failed - Rollback)
 *   SOLD --> EMPTY (via updateStatus, when refund approved)
 * 
 * @see domain.entity.Seat
 */
public enum SeatStatus {
    EMPTY,
    LOCKED,
    SOLD
}
