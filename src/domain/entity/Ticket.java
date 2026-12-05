package domain.entity;

import domain.enums.TicketStatus;
import java.util.UUID;

/**
 * Represents a single-match entry ticket in the system.
 * 
 * A Ticket represents a single entry right and maintains an explicit
 * association to reserve exactly one Seat. Each ticket contains a unique
 * dynamically generated QR code for stadium entry.
 * 
 * From Class Diagram (Figure 1):
 *   - Attributes: ticketId (String), status (TicketStatus)
 *   - Methods: generateDynamicQR() : String
 *   - Relationship: reserves → 1 Seat
 * 
 * Lifecycle (from Statechart Diagram - Figure 6b):
 *   [Init] new Ticket() + generateDynamicQR() → ACTIVE
 *   ACTIVE → CANCELLED (via requestRefund or transferTicketRight)
 *   ACTIVE → USED (via QR scan at turnstile)
 * 
 * @see domain.enums.TicketStatus
 * @see Seat
 */
public class Ticket {

    /** Unique identifier for this ticket */
    private String ticketId;

    /** Current status of the ticket (ACTIVE, USED, or CANCELLED) */
    private TicketStatus status;

    /** The unique QR code for stadium entry */
    private String qrCode;

    /** The ID of the user who owns this ticket */
    private String userId;

    /** The ID of the match this ticket is for */
    private String matchId;

    /** The ID of the seat reserved by this ticket (reserves → 1 Seat) */
    private String seatId;

    /** Transaction ID for payment tracking and refund processing */
    private String transactionId;

    /** The price paid for this ticket */
    private double purchasePrice;

    private int homeMatchIndex;
    private String teamName;
    private boolean isSeasonTicket;

    /**
     * Constructs a new Ticket with the specified attributes.
     * Initial status is set to ACTIVE as per the Statechart Diagram.
     *
     * @param ticketId  unique identifier for this ticket
     * @param userId    ID of the user who owns this ticket
     * @param matchId   ID of the match this ticket is for
     * @param seatId    ID of the seat reserved by this ticket
     * @param purchasePrice the price paid for this ticket
     */
    public Ticket(String ticketId, String userId, String matchId, String seatId, double purchasePrice) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.matchId = matchId;
        this.seatId = seatId;
        this.purchasePrice = purchasePrice;
        this.homeMatchIndex = 0;
        this.teamName = null;
        this.isSeasonTicket = false;
        this.status = TicketStatus.ACTIVE; // Default state as per Statechart Diagram
        this.transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public boolean isSeasonTicket() { return isSeasonTicket; }
    public void setSeasonTicket(boolean isSeasonTicket) { this.isSeasonTicket = isSeasonTicket; }

    /**
     * Generates a unique dynamic QR code for secure stadium entry.
     * 
     * From Class Diagram: generateDynamicQR() : String
     * From Sequence Diagram (Figure 2): Called after new Ticket() instantiation
     * to assign a secure access code before persisting.
     *
     * @return the generated QR code string
     */
    public String generateDynamicQR() {
        this.qrCode = "QR-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        // System.out.println("[DOMAIN] Dynamic QR code generated for ticket '" + ticketId + "': " + qrCode);
        return this.qrCode;
    }

    public void cancel() {
        if (this.status != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE tickets can be cancelled");
        }
        this.status = TicketStatus.CANCELLED;
    }

    public void markAsUsed() {
        if (this.status != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE tickets can be marked as USED");
        }
        this.status = TicketStatus.USED;
    }

    // ==================== Getters & Setters ====================

    public String getTicketId() {
        return ticketId;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public String getQrCode() {
        return qrCode;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMatchId() {
        return matchId;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public int getHomeMatchIndex() { return homeMatchIndex; }
    public String getTeamName() { return teamName; }

    public void setHomeMatchIndex(int homeMatchIndex) { this.homeMatchIndex = homeMatchIndex; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId='" + ticketId + '\'' +
                ", status=" + status +
                ", qrCode='" + qrCode + '\'' +
                ", userId='" + userId + '\'' +
                ", matchId='" + matchId + '\'' +
                ", seatId='" + seatId + '\'' +
                '}';
    }
}
