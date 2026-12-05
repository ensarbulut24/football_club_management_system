package application;

import domain.entity.Seat;
import domain.entity.Ticket;
import domain.entity.Match;
import domain.entity.RegisteredFan;
import domain.enums.SeatStatus;
import domain.enums.TicketStatus;
import domain.exception.PaymentFailedException;
import domain.repository.SeatRepository;
import domain.repository.TicketRepository;
import domain.repository.MatchRepository;
import infrastructure.PaymentGatewayAPI;
import domain.factory.TicketFactory;

public class TicketPurchaseService {

    private SeatRepository seatRepository;
    private TicketRepository ticketRepository;
    private PaymentGatewayAPI paymentGateway;
    private TicketFactory ticketFactory;
    private domain.repository.UserRepository userRepository;
    private MatchRepository matchRepository;

    public TicketPurchaseService(SeatRepository seatRepo, TicketRepository ticketRepo, PaymentGatewayAPI paymentAPI, TicketFactory factory, domain.repository.UserRepository userRepo, MatchRepository matchRepo) {
        this.seatRepository = seatRepo;
        this.ticketRepository = ticketRepo;
        this.paymentGateway = paymentAPI;
        this.ticketFactory = factory;
        this.userRepository = userRepo;
        this.matchRepository = matchRepo;
    }

    /**
     * Executes the ticket purchase workflow.
     * 
     * @param userId      the purchasing user's ID
     * @param matchId     the match ID
     * @param seatId      the selected seat ID
     * @param paymentData simulated payment information
     * @return the generated Ticket if successful
     * @throws PaymentFailedException if payment is declined
     */
    public Ticket processPurchase(String userId, String matchId, String seatId, String paymentData) throws PaymentFailedException {
        // Step 0: Duplication and Kombine Rules validation
        domain.entity.User userObj = userRepository.findById(userId);
        if (userObj instanceof RegisteredFan) {
            RegisteredFan fan = (RegisteredFan) userObj;
            
            // Rule 1: Single Ticket Rule
            boolean alreadyHasTicket = fan.getTickets().stream()
                .anyMatch(t -> matchId.equals(t.getMatchId()) && t.getStatus() == TicketStatus.ACTIVE);
            if (alreadyHasTicket) {
                throw new IllegalArgumentException("Senin zaten bu maca biletin var.");
            }

            // Rule 2: Kombine Rule 1
            Match match = matchRepository.findById(matchId);
            if (match != null) {
                String homeTeam = match.getHomeTeam();
                boolean ownsKombineForHomeTeam = fan.getTickets().stream()
                    .anyMatch(t -> homeTeam.equals(t.getTeamName()) && t.getStatus() == TicketStatus.ACTIVE);
                if (ownsKombineForHomeTeam) {
                    throw new IllegalArgumentException("Zaten bu takimin kombinesine sahipsiniz, ev sahibi maclarina tekli bilet alamazsiniz.");
                }
            }
        }

        // Step 1: Fetch seat from infrastructure
        Seat seat = seatRepository.findById(seatId);
        if (seat == null || !seat.isAvailable()) {
            return null;
        }

        // Step 2 & 3: Concurrency Control (Domain Lock & Persist)
        seat.lock(5); 
        seatRepository.updateStatus(seatId, SeatStatus.LOCKED);

        // Step 4: Payment Authorization
        boolean isAuthorized;
        try {
            isAuthorized = paymentGateway.authorize3DSecure(paymentData);
        } catch (IllegalArgumentException e) {
            seat.setStatus(SeatStatus.EMPTY);
            seatRepository.updateStatus(seatId, SeatStatus.EMPTY);
            throw new IllegalArgumentException(e.getMessage());
        }

        if (isAuthorized) {
            // Success Flow
            seat.markAsSold();
            seatRepository.updateStatus(seatId, SeatStatus.SOLD);

            // Fetch user to apply discount logic
            // user already fetched as userObj above
            double finalPrice = seat.getPrice();
            if (userObj instanceof domain.entity.SeasonTicketHolder) {
                finalPrice = finalPrice * 0.85; // 15% discount for Season Ticket Holders
            }

            // Use Factory Method to create the ticket
            Ticket newTicket = ticketFactory.createTicket(userId, matchId, seatId, finalPrice);
            
            // Persist new ticket
            ticketRepository.save(newTicket);

            // Add ticket to fan's in-memory ticket list for consistency
            if (userObj instanceof RegisteredFan) {
                ((RegisteredFan) userObj).addTicket(newTicket);
            }

            return newTicket;

        } else {
            // Alternative Flow
            seat.setStatus(SeatStatus.EMPTY);
            seatRepository.updateStatus(seatId, SeatStatus.EMPTY);
            throw new PaymentFailedException("Odeme islemi basarisiz (Banka Reddi).");
        }
    }
}
