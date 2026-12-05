package presentation;

import application.TicketManagementFacade;
import shared.Response;

/**
 * Controller handling ticket-related HTTP requests.
 * 
 * Serves as the entry point for fan actions (Purchase, Cancel, Transfer).
 * Does not contain business logic itself; routes requests to the Application Layer Facade.
 */
public class TicketController {

    private TicketManagementFacade ticketFacade;

    public TicketController(TicketManagementFacade facade) {
        this.ticketFacade = facade;
    }

    /**
     * Endpoint for purchasing a single-match ticket.
     * 
     * @param userId      the purchasing user's ID
     * @param matchId     the match ID
     * @param seatId      the selected seat ID
     * @param paymentData simulated payment information
     * @return standardized Response object
     */
    public Response purchaseTicket(String userId, String matchId, String seatId, String paymentData) {
        // System.out.println("\n[CONTROLLER - Ticket] Request received: Purchase Ticket (Seat: " + seatId + ")");
        return ticketFacade.purchaseTicket(userId, matchId, seatId, paymentData);
    }

    public Response purchaseSeasonTicket(String userId, String teamName, String seatSuffix, String paymentData) {
        return ticketFacade.purchaseSeasonTicket(userId, teamName, seatSuffix, paymentData);
    }

    public Response cancelTicket(String ticketId) {
        // System.out.println("\n[CONTROLLER - Ticket] Request received: Cancel Ticket (" + ticketId + ")");
        return ticketFacade.cancelTicket(ticketId);
    }

    public Response requestTransfer(String ownerId, String ticketId, String recipientTckn) {
        return ticketFacade.requestTransfer(ownerId, ticketId, recipientTckn);
    }
}
