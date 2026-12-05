package infrastructure;

import domain.entity.Ticket;
import java.util.HashMap;
import java.util.Map;
import domain.repository.TicketRepository;

/**
 * In-Memory persistence implementation for Ticket entities.
 * 
 * Manages the storage and retrieval of tickets.
 * 
 * From Class Diagram (Figure 1):
 *   - Methods: save(ticket) : void
 *              findById(id) : Ticket
 * 
 * From Sequence Diagram (Figure 2, 4, 5):
 *   save(ticket) is called to persist state changes (e.g., after purchase, transfer, cancellation).
 * 
 * @see domain.entity.Ticket
 */
public class InMemoryTicketRepository implements TicketRepository {

    /** Simulates a database table for Tickets mapped by ticketId */
    private Map<String, Ticket> ticketDatabase = new HashMap<>();

    private int totalKombinesSold = 0;
    private double totalKombineRevenue = 0.0;

    public int getTotalKombinesSold() { return totalKombinesSold; }
    public double getTotalKombineRevenue() { return totalKombineRevenue; }
    public void recordKombineSale(double price) {
        totalKombinesSold++;
        totalKombineRevenue += price;
    }

    /**
     * Persists a Ticket object to the database.
     * 
     * From Class Diagram: save(ticket) : void
     *
     * @param ticket the ticket to save or update
     */
    public void save(Ticket ticket) {
        if (ticket == null || ticket.getTicketId() == null) {
            throw new IllegalArgumentException("[INFRA] Cannot save null ticket or ticket without ID.");
        }
        ticketDatabase.put(ticket.getTicketId(), ticket);
        // System.out.println("[INFRA] Saved Ticket: " + ticket.getTicketId() + " (Status: " + ticket.getStatus() + ")");
    }

    /**
     * Retrieves a Ticket by its ID.
     * 
     * From Class Diagram: findById(id) : Ticket
     *
     * @param id the ticket ID to search for
     * @return the Ticket object, or null if not found
     */
    public Ticket findById(String id) {
        Ticket ticket = ticketDatabase.get(id);
        if (ticket != null) {
            // System.out.println("[INFRA] Fetched Ticket by ID: " + id);
        } else {
            // System.out.println("[INFRA] Ticket not found by ID: " + id);
        }
        return ticket;
    }

    @Override
    public java.util.List<Ticket> findAll() {
        return new java.util.ArrayList<>(ticketDatabase.values());
    }
}
