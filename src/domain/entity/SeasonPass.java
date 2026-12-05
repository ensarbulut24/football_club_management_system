package domain.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Represents a season-long pass granting access to all home matches.
 * 
 * A SeasonPass represents a long-term right and maintains an association
 * to reserve multiple (many) Seats across all matches in a season.
 * 
 * From Class Diagram (Figure 1):
 *   - Attributes: passId (String), seasonYear (String), isActive (boolean)
 *   - Relationship: reserves → many Seat
 * 
 * From Sequence Diagram (Figure 3 - Season Ticket Purchase):
 *   Created via new SeasonPass() after successful payment authorization
 *   in the SeasonTicketService.processSeasonPurchase() flow.
 * 
 * @see SeasonTicketHolder
 * @see Seat
 */
public class SeasonPass {

    /** Unique identifier for this season pass */
    private String passId;

    /** The season year this pass is valid for (e.g., "2025-2026") */
    private String seasonYear;

    /** Whether this season pass is currently active */
    private boolean isActive;

    /** The ID of the user who owns this season pass */
    private String userId;

    /** List of seat IDs reserved by this season pass (reserves → many Seats) */
    private List<String> reservedSeatIds;

    /** The QR code for this season pass */
    private String qrCode;

    /**
     * Constructs a new SeasonPass with the specified attributes.
     *
     * @param passId     unique identifier for this season pass
     * @param seasonYear the season year (e.g., "2025-2026")
     * @param userId     ID of the user who owns this pass
     */
    public SeasonPass(String passId, String seasonYear, String userId) {
        this.passId = passId;
        this.seasonYear = seasonYear;
        this.userId = userId;
        this.isActive = true;
        this.reservedSeatIds = new ArrayList<>();
        this.qrCode = "SEASON-QR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        // System.out.println("[DOMAIN] Season Pass created: " + passId + " for season " + seasonYear);
    }

    /**
     * Adds a reserved seat ID to this season pass.
     *
     * @param seatId the ID of the seat to reserve
     */
    public void addReservedSeat(String seatId) {
        this.reservedSeatIds.add(seatId);
    }

    // ==================== Getters & Setters ====================

    public String getPassId() {
        return passId;
    }

    public String getSeasonYear() {
        return seasonYear;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getUserId() {
        return userId;
    }

    public List<String> getReservedSeatIds() {
        return Collections.unmodifiableList(reservedSeatIds);
    }

    public String getQrCode() {
        return qrCode;
    }

    @Override
    public String toString() {
        return "SeasonPass{" +
                "passId='" + passId + '\'' +
                ", seasonYear='" + seasonYear + '\'' +
                ", isActive=" + isActive +
                ", userId='" + userId + '\'' +
                ", reservedSeats=" + reservedSeatIds.size() +
                '}';
    }
}
