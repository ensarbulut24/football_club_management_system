package application;

import domain.entity.Match;
import domain.entity.Seat;
import domain.entity.Ticket;
import domain.entity.RegisteredFan;
import domain.entity.SeasonTicketHolder;
import domain.entity.SeasonPass;
import domain.enums.SeatStatus;
import domain.enums.TicketStatus;
import domain.repository.MatchRepository;
import domain.repository.SeatRepository;
import domain.repository.TicketRepository;
import domain.repository.UserRepository;
import domain.repository.SeasonPassRepository;
import infrastructure.PaymentGatewayAPI;
import domain.factory.TicketFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SeasonTicketService {

    private SeatRepository seatRepository;
    private PaymentGatewayAPI paymentGateway;
    private TicketFactory ticketFactory;
    private MatchRepository matchRepository;
    private TicketRepository ticketRepository;
    private UserRepository userRepository;
    private SeasonPassRepository seasonPassRepository;

    public SeasonTicketService(SeatRepository seatRepo, PaymentGatewayAPI paymentAPI, TicketFactory factory,
                               MatchRepository matchRepo, TicketRepository ticketRepo, UserRepository userRepo,
                               SeasonPassRepository seasonPassRepo) {
        this.seatRepository = seatRepo;
        this.paymentGateway = paymentAPI;
        this.ticketFactory = factory;
        this.matchRepository = matchRepo;
        this.ticketRepository = ticketRepo;
        this.userRepository = userRepo;
        this.seasonPassRepository = seasonPassRepo;
    }

    /**
     * Processes a deconstructed season ticket purchase.
     * Creates 17 individual Ticket objects — one for each home match of the selected team.
     * Also instantiates a SeasonPass domain entity, upgrades the fan to SeasonTicketHolder,
     * and persists the changes.
     *
     * @param userId     the purchasing user's ID
     * @param teamName   the team name to buy season ticket for
     * @param seatSuffix the seat suffix to auto-reserve across all 17 home matches (e.g., "V1")
     * @param paymentData payment information string
     * @return list of 17 Ticket objects if successful
     */
    public List<Ticket> processSeasonPurchase(String userId, String teamName, String seatSuffix, String paymentData) {
        // 1. Find all home matches for this team
        List<Match> homeMatches = matchRepository.findByHomeTeam(teamName);
        if (homeMatches.isEmpty()) {
            return null;
        }

        // Step 0: Kombine Rule 2 Validation & Two-Way Anti-Duplication
        domain.entity.User userObj = userRepository.findById(userId);
        if (userObj instanceof RegisteredFan) {
            RegisteredFan fan = (RegisteredFan) userObj;
            boolean alreadyOwnsKombine = fan.getTickets().stream()
                .anyMatch(t -> teamName.equals(t.getTeamName()) && t.getStatus() == TicketStatus.ACTIVE);
            if (alreadyOwnsKombine) {
                throw new IllegalArgumentException("Senin zaten bu takimin kombinesi var.");
            }

            boolean alreadyHasSingleHomeMatchTicket = fan.getTickets().stream()
                .filter(t -> t.getStatus() == TicketStatus.ACTIVE && !t.isSeasonTicket())
                .anyMatch(t -> homeMatches.stream().anyMatch(m -> m.getMatchId().equals(t.getMatchId())));
            
            if (alreadyHasSingleHomeMatchTicket) {
                throw new IllegalArgumentException("Bu takimin bazi ev sahibi maclarina zaten tekli biletiniz var. Kombine almak icin once onlari iptal etmelisiniz.");
            }
        }

        // 2. Verify that the seat exists and is available in the first match (representative check)
        Match firstMatch = homeMatches.get(0);
        String firstSeatId = "SEAT-" + firstMatch.getMatchId() + "-" + seatSuffix;
        Seat firstSeat = seatRepository.findById(firstSeatId);
        if (firstSeat == null) {
            return null;
        }

        // 3. Check all 17 seats are available before proceeding (Issue 6 fix: use isAvailable())
        for (Match match : homeMatches) {
            String seatId = "SEAT-" + match.getMatchId() + "-" + seatSuffix;
            Seat seat = seatRepository.findById(seatId);
            if (seat == null || !seat.isAvailable()) {
                return null; // At least one seat is not available
            }
        }

        // 4. Lock the first seat for payment verification
        firstSeat.lock(5);
        seatRepository.updateStatus(firstSeatId, SeatStatus.LOCKED);

        // 5. Process payment (single charge for entire season)
        boolean isAuthorized;
        try {
            isAuthorized = paymentGateway.authorize3DSecure(paymentData);
        } catch (IllegalArgumentException e) {
            firstSeat.setStatus(SeatStatus.EMPTY);
            seatRepository.updateStatus(firstSeatId, SeatStatus.EMPTY);
            throw new IllegalArgumentException(e.getMessage());
        }

        if (!isAuthorized) {
            firstSeat.setStatus(SeatStatus.EMPTY);
            seatRepository.updateStatus(firstSeatId, SeatStatus.EMPTY);
            throw new domain.exception.PaymentFailedException("Odeme reddedildi.");
        }

        // 6. Calculate dynamic pricing based on team and seat category
        boolean isBig4 = teamName.equalsIgnoreCase("Besiktas") || teamName.equalsIgnoreCase("Fenerbahce") ||
                         teamName.equalsIgnoreCase("Galatasaray") || teamName.equalsIgnoreCase("Trabzonspor");
        String category = firstSeat.getCategory(); // e.g. "VIP", "Maraton", "Kale Arkasi"
        double totalSeasonPrice;
        if (isBig4) {
            if (category.equalsIgnoreCase("VIP")) {
                totalSeasonPrice = 18000.0;
            } else if (category.equalsIgnoreCase("Maraton")) {
                totalSeasonPrice = 12000.0;
            } else {
                totalSeasonPrice = 5000.0; // Kale Arkasi
            }
        } else {
            if (category.equalsIgnoreCase("VIP")) {
                totalSeasonPrice = 12000.0;
            } else if (category.equalsIgnoreCase("Maraton")) {
                totalSeasonPrice = 8000.0;
            } else {
                totalSeasonPrice = 2500.0; // Kale Arkasi
            }
        }

        // Record kombine sale in repository ledger
        ticketRepository.recordKombineSale(totalSeasonPrice);

        // 7. Create 17 individual tickets and prepare SeasonPass (Issue 4 Integration Gap fix)
        List<Ticket> seasonTickets = new ArrayList<>();
        int homeMatchIndex = 1;

        String passId = "SP-" + (System.currentTimeMillis() % 10000);
        SeasonPass seasonPass = new SeasonPass(passId, "2026-2027", userId);

        for (Match match : homeMatches) {
            String seatId = "SEAT-" + match.getMatchId() + "-" + seatSuffix;
            Seat seat = seatRepository.findById(seatId);

            if (seat != null) {
                seat.setStatus(SeatStatus.SOLD);
                seat.setPrice(0.0); // Set price to 0.0 TL to show it's part of season pass
                seatRepository.save(seat);
                seatRepository.updateStatus(seatId, SeatStatus.SOLD);
            }

            Ticket ticket = ticketFactory.createSeasonTicket(userId, match.getMatchId(), seatId,
                                                             0.0, teamName, homeMatchIndex);
            ticketRepository.save(ticket);
            
            // Add seat ID directly to the SeasonPass
            seasonPass.addReservedSeat(seatId);

            seasonTickets.add(ticket);
            homeMatchIndex++;
        }

        // Upgrade user to SeasonTicketHolder if currently RegisteredFan (Issue 4 Architecture Gap fix)
        SeasonTicketHolder sth;
        if (userObj instanceof SeasonTicketHolder) {
            sth = (SeasonTicketHolder) userObj;
        } else if (userObj instanceof RegisteredFan) {
            RegisteredFan fan = (RegisteredFan) userObj;
            sth = new SeasonTicketHolder(
                fan.getUserId(),
                fan.getNationalId_TCKN(),
                fan.getFullName(),
                fan.getUsername(),
                fan.getPassword()
            );
            // Copy existing tickets
            fan.getTickets().forEach(t -> sth.addTicket(t));
        } else {
            return null; // Invalid user type
        }

        // Associate SeasonPass and add the new 17 tickets to user consistency model
        sth.setSeasonPass(seasonPass);
        for (Ticket t : seasonTickets) {
            sth.addTicket(t);
        }

        // Persist upgraded user
        userRepository.save(sth);

        // Persist SeasonPass in infrastructure
        if (seasonPassRepository != null) {
            seasonPassRepository.save(seasonPass);
        }

        return seasonTickets;
    }
}
