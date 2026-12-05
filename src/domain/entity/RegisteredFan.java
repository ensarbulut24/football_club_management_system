package domain.entity;

import domain.enums.TicketStatus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Represents a registered fan in the system.
 * 
 * A RegisteredFan is a standard user who can buy single-match tickets,
 * check the stadium layout, join a waitlist, and request refunds.
 * Inherits from the abstract User class.
 * 
 * From Class Diagram (Figure 1):
 *   - Inherits from: User
 *   - Methods: requestRefund(ticketId) : boolean
 *   - Relationship: owns → many Ticket (1-to-many)
 * 
 * From Sequence Diagram (Figure 5 - Ticket Cancellation):
 *   The requestRefund() method encapsulates the vital business rule ensuring
 *   that cancellations are only authorized at least 24 hours prior to the match.
 *   This follows the Rich Domain Model / DDD principle.
 * 
 * @see User
 * @see SeasonTicketHolder
 * @see Ticket
 */
public class RegisteredFan extends User {

    /** List of tickets owned by this fan (owns → many Ticket) */
    protected List<Ticket> tickets;

    /**
     * Constructs a new RegisteredFan with the specified attributes.
     *
     * @param userId         unique identifier for this user
     * @param nationalId_TCKN national ID (TCKN) for identity verification
     * @param fullName       full name of the fan
     * @param username       username for login
     * @param password       password for login authentication
     */
    public RegisteredFan(String userId, String nationalId_TCKN, String fullName, String username, String password) {
        super(userId, nationalId_TCKN, fullName, username, password);
        this.tickets = new ArrayList<>();
    }

    /**
     * Evaluates whether a ticket refund request is approved based on the
     * 24-hour cancellation policy.
     * 
     * From Class Diagram: requestRefund(ticketId) : boolean
     * 
     * From Sequence Diagram (Figure 5):
     *   This method is the Core Domain Rule Validation. The Application Service
     *   (RefundService) delegates this check to the domain entity instead of
     *   evaluating the policy itself, adhering to DDD principles (Rich Domain Model).
     * 
     * Business Rule: Cancellations are only authorized at least 24 hours
     * prior to the match kick-off time.
     *
     * @param ticketId the ID of the ticket to evaluate for refund
     * @param matchDate the date of the match associated with this ticket
     * @return true if refund is approved (>= 24h before match), false otherwise
     */
    public boolean requestRefund(String ticketId, LocalDateTime matchDateTime, LocalDateTime now) {
        Ticket targetTicket = null;
        for (Ticket t : tickets) {
            if (t.getTicketId().equals(ticketId)) {
                targetTicket = t;
                break;
            }
        }

        if (targetTicket == null) {
            return false;
        }

        if (targetTicket.getStatus() != TicketStatus.ACTIVE) {
            return false;
        }

        // Core Business Rule: 24-hour cancellation policy
        long hoursUntilMatch = java.time.Duration.between(now, matchDateTime).toHours();

        if (hoursUntilMatch >= 24) {
            return true;
        } else {
            return false;
        }
    }

    public boolean requestRefund(String ticketId, LocalDateTime matchDateTime) {
        return requestRefund(ticketId, matchDateTime, java.time.LocalDateTime.now());
    }

    /**
     * Adds a ticket to this fan's owned tickets collection.
     *
     * @param ticket the ticket to add
     */
    public void addTicket(Ticket ticket) {
        this.tickets.add(ticket);
    }

    /**
     * Removes a ticket from this fan's owned tickets collection.
     *
     * @param ticketId the ID of the ticket to remove
     */
    public void removeTicket(String ticketId) {
        tickets.removeIf(t -> t.getTicketId().equals(ticketId));
    }

    /**
     * Retrieves a ticket by its ID from the fan's owned tickets.
     *
     * @param ticketId the ID of the ticket to find
     * @return the Ticket if found, null otherwise
     */
    public Ticket getTicketById(String ticketId) {
        for (Ticket t : tickets) {
            if (t.getTicketId().equals(ticketId)) {
                return t;
            }
        }
        return null;
    }

    /**
     * Gets a ticket for a specific match from the fan's owned tickets.
     *
     * @param matchId the ID of the match
     * @return the Ticket for the specified match if found, null otherwise
     */
    public Ticket getTicketByMatchId(String matchId) {
        for (Ticket t : tickets) {
            if (t.getMatchId().equals(matchId) && t.getStatus() == TicketStatus.ACTIVE) {
                return t;
            }
        }
        return null;
    }

    // ==================== Getters ====================

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    @Override
    public String toString() {
        return "RegisteredFan{" +
                "userId='" + userId + '\'' +
                ", TCKN='" + nationalId_TCKN + '\'' +
                ", fullName='" + fullName + '\'' +
                ", ticketCount=" + tickets.size() +
                '}';
    }
}
