package domain.entity;

import domain.enums.TicketStatus;
import java.util.UUID;

/**
 * Represents a season ticket holder in the system.
 * 
 * A SeasonTicketHolder is a privileged fan who owns a season pass and can
 * manage their reserved seats, including transferring their match rights
 * to other registered users when needed.
 * 
 * From Class Diagram (Figure 1):
 *   - Inherits from: RegisteredFan (which inherits from User)
 *   - Methods: transferTicketRight(matchId, recipientTckn) : boolean
 * 
 * From Sequence Diagram (Figure 4 - Ticket Transfer):
 *   The transferTicketRight() method is invoked directly on the domain entity
 *   by the TicketTransferService. This method:
 *     1. Revokes (CANCELS) the old ticket
 *     2. Instantiates a new Ticket for the recipient
 *     3. Generates a new dynamic QR code for the recipient
 *   This follows the Rich Domain Model / DDD principle.
 * 
 * @see RegisteredFan
 * @see User
 * @see Ticket
 * @see SeasonPass
 */
public class SeasonTicketHolder extends RegisteredFan {

    /** The season pass owned by this holder */
    private SeasonPass seasonPass;

    /**
     * Constructs a new SeasonTicketHolder with the specified attributes.
     *
     * @param userId         unique identifier for this user
     * @param nationalId_TCKN national ID (TCKN) for identity verification
     * @param fullName       full name of the holder
     * @param username       username for login
     * @param password       password for login authentication
     */
    public SeasonTicketHolder(String userId, String nationalId_TCKN, String fullName, String username, String password) {
        super(userId, nationalId_TCKN, fullName, username, password);
    }

    /**
     * Transfers the ticket right for a specific match to another registered fan.
     * 
     * From Class Diagram: transferTicketRight(matchId, recipientTckn) : boolean
     * 
     * From Sequence Diagram (Figure 4 - Ticket Transfer):
     *   Step 7: transferTicketRight(matchId, recipientTckn) is called on HolderEntity
     *   Step 8: oldTicket.status = TicketStatus.CANCELLED
     *   Step 9: void (old ticket revoked)
     *   Step 10: new Ticket() → newTicket: Ticket
     *   Step 11: newTicket.generateDynamicQR()
     *   Step 12: newTicket initialized
     *   Step 13: return boolean (true)
     * 
     * From Statechart Diagram (Figure 6b - Ticket Lifecycle):
     *   ACTIVE → CANCELLED via transferTicketRight() returning true
     * 
     * @param matchId       the ID of the match to transfer the ticket for
     * @param recipientTckn the national ID (TCKN) of the recipient
     * @param recipientUserId the user ID of the recipient
     * @return the newly created Ticket for the recipient, or null if transfer fails
     */
    public Ticket transferTicketRight(String matchId, String recipientTckn, String recipientUserId, domain.factory.TicketFactory ticketFactory) {
        // Find the active ticket for this match
        Ticket oldTicket = getTicketByMatchId(matchId);

        if (oldTicket == null) {
            // No active ticket for this match
            return null;
        }

        // Step 8: Revoke the original ticket (status = TicketStatus.CANCELLED)
        oldTicket.setStatus(TicketStatus.CANCELLED);

        // Step 10 & 11: Instantiate a new Ticket for the recipient using Factory Method
        Ticket newTicket = ticketFactory.createTicket(recipientUserId, matchId, oldTicket.getSeatId(), oldTicket.getPurchasePrice());

        // Step 13: return boolean (true) - we return the new ticket for persistence
        return newTicket;
    }

    // ==================== Getters & Setters ====================

    public SeasonPass getSeasonPass() {
        return seasonPass;
    }

    public void setSeasonPass(SeasonPass seasonPass) {
        this.seasonPass = seasonPass;
    }

    @Override
    public String toString() {
        return "SeasonTicketHolder{" +
                "userId='" + userId + '\'' +
                ", TCKN='" + nationalId_TCKN + '\'' +
                ", fullName='" + fullName + '\'' +
                ", ticketCount=" + tickets.size() +
                ", hasSeasonPass=" + (seasonPass != null) +
                '}';
    }
}
