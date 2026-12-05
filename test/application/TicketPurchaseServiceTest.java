package application;

import domain.entity.RegisteredFan;
import domain.entity.SeasonTicketHolder;
import domain.entity.Seat;
import domain.entity.Ticket;
import domain.factory.TicketFactory;
import infrastructure.InMemorySeatRepository;
import infrastructure.InMemoryTicketRepository;
import infrastructure.InMemoryUserRepository;
import infrastructure.InMemoryMatchRepository;
import infrastructure.PaymentGatewayAPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TicketPurchaseServiceTest {

    private TicketPurchaseService purchaseService;
    private InMemorySeatRepository seatRepo;
    private InMemoryTicketRepository ticketRepo;
    private InMemoryUserRepository userRepo;
    private InMemoryMatchRepository matchRepo;
    private PaymentGatewayAPI paymentAPI;
    private TicketFactory ticketFactory;

    private RegisteredFan fan;
    private SeasonTicketHolder sth;
    private Seat seat1;
    private Seat seat2;

    @BeforeEach
    public void setUp() {
        seatRepo = new InMemorySeatRepository();
        ticketRepo = new InMemoryTicketRepository();
        userRepo = new InMemoryUserRepository();
        matchRepo = new InMemoryMatchRepository();
        paymentAPI = new PaymentGatewayAPI();
        ticketFactory = new TicketFactory();

        purchaseService = new TicketPurchaseService(seatRepo, ticketRepo, paymentAPI, ticketFactory, userRepo, matchRepo);

        // Setup Test Users
        fan = new RegisteredFan("U-FAN", "11111111111", "Normal Fan", "normalfan", "pass");
        sth = new SeasonTicketHolder("U-STH", "22222222222", "Season Holder", "seasonholder", "pass");
        userRepo.save(fan);
        userRepo.save(sth);

        // Setup Test Matches
        domain.entity.Match match = new domain.entity.Match("M-1", "Beşiktaş", "Galatasaray", java.time.LocalDateTime.now().plusHours(48), "Tüpraş Stadyumu");
        matchRepo.save(match);

        // Setup Test Seats (Price: 100.0)
        seat1 = new Seat("S-1", 100.0, "Standard", "M-1");
        seat2 = new Seat("S-2", 100.0, "Standard", "M-1");
        seatRepo.save(seat1);
        seatRepo.save(seat2);
    }

    @Test
    public void testProcessPurchase_RegisteredFan_ShouldPayFullPrice() {
        // Arrange
        String paymentData = "4111111111111111,12/30,123";

        // Act
        Ticket ticket = purchaseService.processPurchase(fan.getUserId(), "M-1", "S-1", paymentData);

        // Assert
        assertNotNull(ticket, "Purchase should be successful and return a Ticket.");
        assertEquals(100.0, ticket.getPurchasePrice(), "RegisteredFan should pay the full price of 100.0.");
        
        // Verify state changes
        Seat savedSeat = seatRepo.findById("S-1");
        assertEquals(domain.enums.SeatStatus.SOLD, savedSeat.getStatus(), "Seat should be marked as SOLD.");
    }

    @Test
    public void testProcessPurchase_SeasonTicketHolder_ShouldGetDiscount() {
        // Arrange
        String paymentData = "4111111111111111,12/30,123";

        // Act
        Ticket ticket = purchaseService.processPurchase(sth.getUserId(), "M-1", "S-2", paymentData);

        // Assert
        assertNotNull(ticket, "Purchase should be successful and return a Ticket.");
        assertEquals(85.0, ticket.getPurchasePrice(), "SeasonTicketHolder should get 15% discount (100 * 0.85 = 85.0).");
        
        // Verify state changes
        Seat savedSeat = seatRepo.findById("S-2");
        assertEquals(domain.enums.SeatStatus.SOLD, savedSeat.getStatus(), "Seat should be marked as SOLD.");
    }

    @Test
    public void testProcessPurchase_DeclinedPayment_ShouldRollbackSeat() {
        // Arrange
        String paymentData = "decline";

        // Act & Assert
        domain.exception.PaymentFailedException exception = assertThrows(
            domain.exception.PaymentFailedException.class,
            () -> purchaseService.processPurchase(fan.getUserId(), "M-1", "S-1", paymentData),
            "Purchase should throw PaymentFailedException when payment is declined."
        );
        
        // Verify rollback
        Seat savedSeat = seatRepo.findById("S-1");
        assertEquals(domain.enums.SeatStatus.EMPTY, savedSeat.getStatus(), "Seat should be rolled back to EMPTY after failed payment.");
    }

    @Test
    public void testProcessPurchase_InvalidFormat_ShouldThrowIllegalArgumentAndRollback() {
        // Arrange
        String paymentData = "INVALID_CARD,12/30,123";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> purchaseService.processPurchase(fan.getUserId(), "M-1", "S-1", paymentData),
            "Purchase should throw IllegalArgumentException when payment format is invalid."
        );
        
        // Verify rollback
        Seat savedSeat = seatRepo.findById("S-1");
        assertEquals(domain.enums.SeatStatus.EMPTY, savedSeat.getStatus(), "Seat should be rolled back to EMPTY after invalid format.");
    }
}
