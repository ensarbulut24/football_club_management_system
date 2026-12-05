package domain.enums;

/**
 * Enumeration representing the lifecycle states of a Ticket entity.
 * 
 * States:
 * - ACTIVE: Ticket is valid for stadium entry (initial state after purchase).
 * - USED: Ticket has been scanned at the stadium turnstile (terminal state).
 * - CANCELLED: Ticket has been revoked via refund or transfer (terminal state).
 * 
 * State Transitions (from Statechart Diagram - Figure 6b):
 *   [Init] --> ACTIVE (via new Ticket() + generateDynamicQR())
 *   ACTIVE --> CANCELLED (via RegisteredFan.requestRefund() returning true)
 *   ACTIVE --> CANCELLED (via SeasonTicketHolder.transferTicketRight() returning true)
 *   ACTIVE --> USED (via QR Code scanned at turnstile)
 *   USED --> [Terminal]
 *   CANCELLED --> [Terminal]
 * 
 * @see domain.entity.Ticket
 */
public enum TicketStatus {
    ACTIVE,
    USED,
    CANCELLED
}
