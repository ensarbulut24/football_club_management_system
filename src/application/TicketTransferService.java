package application;

import domain.entity.RegisteredFan;
import domain.entity.Ticket;
import domain.enums.TicketStatus;
import domain.repository.TicketRepository;
import domain.repository.UserRepository;
import domain.factory.TicketFactory;

public class TicketTransferService {

    private UserRepository userRepository;
    private TicketRepository ticketRepository;
    private TicketFactory ticketFactory;

    public TicketTransferService(UserRepository userRepo, TicketRepository ticketRepo, TicketFactory factory) {
        this.userRepository = userRepo;
        this.ticketRepository = ticketRepo;
        this.ticketFactory = factory;
    }

    /**
     * Transfers a specific ticket (by ticketId) from owner to recipient.
     * Returns the recipient's full name on success, null on failure.
     */
    public String processTransfer(String ownerId, String ticketId, String recipientTckn) {
        // Validate recipient
        domain.entity.User recipientObj = userRepository.findByTckn(recipientTckn);
        if (!(recipientObj instanceof RegisteredFan)) {
            return null;
        }
        RegisteredFan recipient = (RegisteredFan) recipientObj;

        // Validate owner
        domain.entity.User ownerObj = userRepository.findById(ownerId);
        if (!(ownerObj instanceof RegisteredFan)) {
            return null;
        }
        RegisteredFan owner = (RegisteredFan) ownerObj;

        // Find the specific ticket
        Ticket oldTicket = owner.getTicketById(ticketId);
        if (oldTicket == null || oldTicket.getStatus() != TicketStatus.ACTIVE) {
            return null;
        }

        // Cancel old ticket
        oldTicket.setStatus(TicketStatus.CANCELLED);
        ticketRepository.save(oldTicket);
        owner.removeTicket(ticketId);

        // Create new ticket for recipient
        Ticket newTicket = ticketFactory.createTicket(recipient.getUserId(), oldTicket.getMatchId(),
                                                      oldTicket.getSeatId(), oldTicket.getPurchasePrice());
        // Preserve season ticket metadata if present
        if (oldTicket.getTeamName() != null) {
            newTicket.setTeamName(oldTicket.getTeamName());
            newTicket.setHomeMatchIndex(oldTicket.getHomeMatchIndex());
        }
        newTicket.setSeasonTicket(oldTicket.isSeasonTicket());

        ticketRepository.save(newTicket);
        recipient.addTicket(newTicket);

        return recipient.getFullName();
    }
}
