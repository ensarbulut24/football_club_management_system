package domain.factory;

import domain.entity.SeasonPass;
import domain.entity.Ticket;
import java.util.UUID;

/**
 * Factory for creating Ticket and SeasonPass entities.
 * Implements the Factory Method pattern.
 */
public class TicketFactory {

    public Ticket createTicket(String userId, String matchId, String seatId, double price) {
        String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Ticket ticket = new Ticket(ticketId, userId, matchId, seatId, price);
        ticket.generateDynamicQR();
        return ticket;
    }

    public Ticket createSeasonTicket(String userId, String matchId, String seatId, double price, String teamName, int homeMatchIndex) {
        String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Ticket ticket = new Ticket(ticketId, userId, matchId, seatId, price);
        ticket.setTeamName(teamName);
        ticket.setHomeMatchIndex(homeMatchIndex);
        ticket.setSeasonTicket(true);
        ticket.generateDynamicQR();
        return ticket;
    }

    public SeasonPass createSeasonPass(String userId, String seasonYear) {
        String passId = "SP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new SeasonPass(passId, seasonYear, userId);
    }
}
