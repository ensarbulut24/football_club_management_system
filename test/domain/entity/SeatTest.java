package domain.entity;

import domain.enums.SeatStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SeatTest {

    private Seat seat;

    @BeforeEach
    public void setUp() {
        // matchId: "M1", seatId: "S1", category: "Standard", price: 100.0
        seat = new Seat("S1", 100.0, "Standard", "M1");
    }

    @Test
    public void testInitialState_ShouldBeEmpty() {
        assertEquals(SeatStatus.EMPTY, seat.getStatus(), "Seat should be EMPTY upon creation.");
    }

    @Test
    public void testLockSeat_ShouldChangeStateToLocked() {
        // Arrange is done in setUp

        // Act
        seat.lock(5);

        // Assert
        assertEquals(SeatStatus.LOCKED, seat.getStatus(), "Seat should transition from EMPTY to LOCKED.");
    }

    @Test
    public void testLockSeat_WhenAlreadyLocked_ShouldNotChangeState() {
        // Arrange
        seat.lock(5);
        assertEquals(SeatStatus.LOCKED, seat.getStatus());

        // Act
        seat.lock(5); // Locking again

        // Assert
        assertEquals(SeatStatus.LOCKED, seat.getStatus(), "Seat should remain LOCKED if locked again.");
    }

    @Test
    public void testMarkAsSold_FromLocked_ShouldChangeStateToSold() {
        // Arrange
        seat.lock(5);
        
        // Act
        seat.markAsSold();

        // Assert
        assertEquals(SeatStatus.SOLD, seat.getStatus(), "Seat should transition from LOCKED to SOLD.");
    }

    @Test
    public void testMarkAsSold_FromEmpty_ShouldChangeStateToSold() {
        // Arrange - directly marking as sold (e.g., admin manual override or skipping lock)
        
        // Act
        seat.markAsSold();

        // Assert
        assertEquals(SeatStatus.SOLD, seat.getStatus(), "Seat should transition directly to SOLD.");
    }
}
