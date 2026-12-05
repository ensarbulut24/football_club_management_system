package application;

import domain.entity.RegisteredFan;
import domain.entity.Ticket;
import domain.entity.Match;
import domain.enums.SeatStatus;
import domain.entity.Seat;
import domain.enums.TicketStatus;
import domain.repository.SeatRepository;
import domain.repository.TicketRepository;
import domain.repository.UserRepository;
import domain.repository.MatchRepository;
import infrastructure.PaymentGatewayAPI;
import java.time.LocalDateTime;
import java.time.Duration;

public class RefundService {

    private TicketRepository ticketRepository;
    private UserRepository userRepository;
    private SeatRepository seatRepository;
    private PaymentGatewayAPI paymentGateway;
    private MatchRepository matchRepository;

    // Injected mock now purely for testing time-based scenarios
    private LocalDateTime mockNow = null;

    public RefundService(TicketRepository ticketRepo, UserRepository userRepo, 
                         SeatRepository seatRepo, PaymentGatewayAPI paymentAPI,
                         MatchRepository matchRepo) {
        this.ticketRepository = ticketRepo;
        this.userRepository = userRepo;
        this.seatRepository = seatRepo;
        this.paymentGateway = paymentAPI;
        this.matchRepository = matchRepo;
    }

    public void setMockNow(LocalDateTime mockNow) {
        this.mockNow = mockNow;
    }

    /**
     * Executes the refund workflow.
     * 
     * @param ticketId the ID of the ticket to be cancelled
     * @return true if refund successfully processed, false if denied (e.g. not found)
     * @throws domain.exception.RefundRejectedException if 24-hour kickoff check fails
     */
    public boolean processRefund(String ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId);
        if (ticket == null) {
            return false;
        }

        domain.entity.User user = userRepository.findById(ticket.getUserId());
        if (!(user instanceof RegisteredFan)) {
            return false;
        }

        RegisteredFan fan = (RegisteredFan) user;

        Match match = matchRepository.findById(ticket.getMatchId());
        if (match == null) {
            return false;
        }

        LocalDateTime now = (this.mockNow != null) ? this.mockNow : LocalDateTime.now();
        LocalDateTime kickoff = match.getMatchDateTime();
        long hoursUntilMatch = Duration.between(now, kickoff).toHours();

        if (hoursUntilMatch < 24) {
            throw new domain.exception.RefundRejectedException("Iade islemi reddedildi: Mac saatine 24 saatten az sure kalmistir.");
        }

        // Delegate to Domain Entity
        boolean policyApproved = fan.requestRefund(ticketId, kickoff, now);

        if (policyApproved) {
            boolean refundProcessed = ticket.isSeasonTicket() || paymentGateway.processRefund(ticket.getTransactionId());
            
            if (refundProcessed) {
                ticket.setStatus(TicketStatus.CANCELLED);
                ticketRepository.save(ticket);
                
                // Issue 3: Restore seat base price upon cancellation of season tickets
                Seat seat = seatRepository.findById(ticket.getSeatId());
                if (seat != null) {
                    if (ticket.isSeasonTicket()) {
                        seat.setPrice(seat.getBasePrice()); // Restore price to original base price
                    }
                    seat.setStatus(SeatStatus.EMPTY);
                    seatRepository.save(seat);
                } else {
                    seatRepository.updateStatus(ticket.getSeatId(), SeatStatus.EMPTY);
                }
                
                fan.removeTicket(ticketId);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}
