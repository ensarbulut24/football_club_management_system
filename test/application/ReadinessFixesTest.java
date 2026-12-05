package application;

import domain.entity.Match;
import domain.entity.Seat;
import domain.entity.Ticket;
import domain.entity.RegisteredFan;
import domain.entity.SeasonTicketHolder;
import domain.enums.SeatStatus;
import domain.enums.TicketStatus;
import domain.factory.TicketFactory;
import infrastructure.InMemorySeatRepository;
import infrastructure.InMemoryTicketRepository;
import infrastructure.InMemoryUserRepository;
import infrastructure.InMemoryMatchRepository;
import infrastructure.InMemorySeasonPassRepository;
import infrastructure.PaymentGatewayAPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReadinessFixesTest {

    private TicketPurchaseService purchaseService;
    private SeasonTicketService seasonService;
    private RefundService refundService;

    private InMemorySeatRepository seatRepo;
    private InMemoryTicketRepository ticketRepo;
    private InMemoryUserRepository userRepo;
    private InMemoryMatchRepository matchRepo;
    private InMemorySeasonPassRepository seasonPassRepo;
    private PaymentGatewayAPI paymentAPI;
    private TicketFactory ticketFactory;

    private RegisteredFan fan;
    private Match testMatch;

    @BeforeEach
    public void setUp() {
        seatRepo = new InMemorySeatRepository();
        ticketRepo = new InMemoryTicketRepository();
        userRepo = new InMemoryUserRepository();
        matchRepo = new InMemoryMatchRepository();
        seasonPassRepo = new InMemorySeasonPassRepository();
        paymentAPI = new PaymentGatewayAPI();
        ticketFactory = new TicketFactory();

        purchaseService = new TicketPurchaseService(seatRepo, ticketRepo, paymentAPI, ticketFactory, userRepo, matchRepo);
        seasonService = new SeasonTicketService(seatRepo, paymentAPI, ticketFactory, matchRepo, ticketRepo, userRepo, seasonPassRepo);
        refundService = new RefundService(ticketRepo, userRepo, seatRepo, paymentAPI, matchRepo);

        // Standard Fan
        fan = new RegisteredFan("U-FAN-NEW", "11111111111", "New Fan", "newfan", "pass");
        userRepo.save(fan);

        // Standard Match
        testMatch = new Match("M-1", "Beşiktaş", "Galatasaray", LocalDateTime.now().plusHours(48), "Stadium");
        matchRepo.save(testMatch);
    }

    @Test
    public void testIssue6_ExpiredLockBypass_ShouldAllowRebooking() {
        // Arrange: Create a seat and lock it in the past (expired lock)
        Seat expiredLockSeat = new Seat("SEAT-M-1-S1", 150.0, "Standard", "M-1");
        expiredLockSeat.lock(-10); // lock is expired 10 mins ago
        seatRepo.save(expiredLockSeat);

        // Act: Standard Fan tries to buy this seat
        String paymentData = "4111111111111111,12/30,123";
        Ticket ticket = purchaseService.processPurchase(fan.getUserId(), "M-1", "SEAT-M-1-S1", paymentData);

        // Assert: Purchase should be successful
        assertNotNull(ticket, "Expired locked seat should be re-bookable and return a valid ticket.");
        assertEquals(150.0, ticket.getPurchasePrice(), "Purchased price should match original seat price.");
        assertEquals(SeatStatus.SOLD, seatRepo.findById("SEAT-M-1-S1").getStatus(), "Seat status should be updated to SOLD.");
    }

    @Test
    public void testIssue3_SeasonTicketCancellation_ShouldRestoreOriginalPrice() {
        // Arrange: Create a season ticket with 0.0 TL price under season ticket
        Seat seat = new Seat("SEAT-M-1-S2", 750.0, "Standard", "M-1");
        seat.setStatus(SeatStatus.SOLD);
        seat.setPrice(0.0); // Dynamic price is 0.0 TL for active Season Ticket
        seatRepo.save(seat);

        Ticket seasonTicket = new Ticket("T-SEASON", fan.getUserId(), "M-1", "SEAT-M-1-S2", 0.0);
        seasonTicket.setSeasonTicket(true);
        ticketRepo.save(seasonTicket);
        fan.addTicket(seasonTicket);

        // Act: Cancel the season ticket
        boolean refundResult = refundService.processRefund("T-SEASON");

        // Assert
        assertTrue(refundResult, "Season ticket cancellation should complete successfully.");
        Seat processedSeat = seatRepo.findById("SEAT-M-1-S2");
        assertEquals(SeatStatus.EMPTY, processedSeat.getStatus(), "Seat should transition back to EMPTY.");
        assertEquals(750.0, processedSeat.getPrice(), "Seat price should be restored back to its basePrice of 750.0.");
    }

    @Test
    public void testIssue4_SeasonTicketPurchase_ShouldUpgradeProfileAndCreateSeasonPass() {
        // Arrange: Create 17 home matches for a team
        List<Match> homeMatches = new ArrayList<>();
        for (int i = 1; i <= 17; i++) {
            Match m = new Match("M-HOME-" + i, "Besiktas", "AwayTeam-" + i, LocalDateTime.now().plusDays(i * 7), "Stadium");
            matchRepo.save(m);
            homeMatches.add(m);

            Seat seat = new Seat("SEAT-M-HOME-" + i + "-V1", 2500.0, "VIP", "M-HOME-" + i);
            seatRepo.save(seat);
        }

        // Act: Buy season ticket
        String paymentData = "4111111111111111,12/30,123";
        List<Ticket> seasonTickets = seasonService.processSeasonPurchase(fan.getUserId(), "Besiktas", "V1", paymentData);

        // Assert
        assertNotNull(seasonTickets, "Season ticket purchase should succeed.");
        assertEquals(17, seasonTickets.size(), "17 individual match tickets should be generated.");

        // Assert User Upgrade and SeasonPass Creation
        domain.entity.User updatedUser = userRepo.findById(fan.getUserId());
        assertTrue(updatedUser instanceof SeasonTicketHolder, "User profile must be dynamically upgraded to SeasonTicketHolder.");

        SeasonTicketHolder sth = (SeasonTicketHolder) updatedUser;
        assertNotNull(sth.getSeasonPass(), "SeasonPass domain object must be initialized.");
        assertEquals("2026-2027", sth.getSeasonPass().getSeasonYear(), "SeasonPass year must be set.");
        assertEquals(17, sth.getSeasonPass().getReservedSeatIds().size(), "SeasonPass must contain all 17 reserved seat IDs.");
        assertNotNull(seasonPassRepo.findById(sth.getSeasonPass().getPassId()), "SeasonPass must be persisted in the SeasonPassRepository.");
    }
}
