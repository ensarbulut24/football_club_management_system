package application;

import domain.entity.RegisteredFan;
import domain.entity.Seat;
import domain.entity.Ticket;
import domain.entity.Match;
import domain.enums.SeatStatus;
import domain.enums.TicketStatus;
import infrastructure.InMemorySeatRepository;
import infrastructure.InMemoryTicketRepository;
import infrastructure.InMemoryUserRepository;
import infrastructure.InMemoryMatchRepository;
import infrastructure.PaymentGatewayAPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class RefundServiceTest {

    private RefundService refundService;
    private InMemoryTicketRepository ticketRepo;
    private InMemoryUserRepository userRepo;
    private InMemorySeatRepository seatRepo;
    private InMemoryMatchRepository matchRepo;
    private PaymentGatewayAPI paymentAPI;

    private RegisteredFan testFan;
    private Ticket testTicket;
    private Seat testSeat;
    private Match testMatch;

    @BeforeEach
    public void setUp() {
        ticketRepo = new InMemoryTicketRepository();
        userRepo = new InMemoryUserRepository();
        seatRepo = new InMemorySeatRepository();
        matchRepo = new InMemoryMatchRepository();
        paymentAPI = new PaymentGatewayAPI();

        refundService = new RefundService(ticketRepo, userRepo, seatRepo, paymentAPI, matchRepo);

        // Setup Test Data
        testFan = new RegisteredFan("U-FAN-TEST", "12312312312", "Test Fan", "testfan", "password");
        userRepo.save(testFan);

        testSeat = new Seat("S-TEST", 100.0, "Standard", "M-TEST");
        testSeat.markAsSold();
        seatRepo.save(testSeat);

        testTicket = new Ticket("T-TEST", testFan.getUserId(), "M-TEST", "S-TEST", 100.0);
        ticketRepo.save(testTicket);
        
        testFan.addTicket(testTicket);

        // Save a mock match to repository
        testMatch = new Match("M-TEST", "Home", "Away", LocalDateTime.now().plusHours(48), "Stadium");
        matchRepo.save(testMatch);
    }

    @Test
    public void testProcessRefund_Success_WhenMoreThan24Hours() {
        // Arrange: Match is 48 hours in the future
        testMatch.setMatchDateTime(LocalDateTime.now().plusHours(48));
        matchRepo.save(testMatch);

        // Act
        boolean result = refundService.processRefund("T-TEST");

        // Assert
        assertTrue(result, "Refund should be approved if match is more than 24 hours away.");
        assertEquals(TicketStatus.CANCELLED, testTicket.getStatus(), "Ticket status should be changed to CANCELLED.");
        assertEquals(SeatStatus.EMPTY, testSeat.getStatus(), "Seat status should revert to EMPTY.");
    }

    @Test
    public void testProcessRefund_Failure_WhenLessThan24Hours() {
        // Arrange: Match is only 12 hours in the future
        testMatch.setMatchDateTime(LocalDateTime.now().plusHours(12));
        matchRepo.save(testMatch);

        // Act & Assert
        assertThrows(domain.exception.RefundRejectedException.class, () -> {
            refundService.processRefund("T-TEST");
        }, "Refund should strictly throw RefundRejectedException if match is less than 24 hours away.");

        // Assert state remains unchanged
        assertEquals(TicketStatus.ACTIVE, testTicket.getStatus(), "Ticket status should remain ACTIVE.");
        assertEquals(SeatStatus.SOLD, testSeat.getStatus(), "Seat status should remain SOLD.");
    }

    @Test
    public void testProcessRefund_Failure_WhenMatchNotFound() {
        // Arrange: remove match from repository or use a ticket with invalid match
        Ticket badTicket = new Ticket("T-BAD", testFan.getUserId(), "M-MISSING", "S-TEST", 100.0);
        ticketRepo.save(badTicket);
        testFan.addTicket(badTicket);

        // Act
        boolean result = refundService.processRefund("T-BAD");

        // Assert
        assertFalse(result, "Refund should fail cleanly when match is not found in repository.");
    }
}
