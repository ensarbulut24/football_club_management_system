package infrastructure;

import domain.entity.Seat;
import domain.enums.SeatStatus;
import java.util.HashMap;
import java.util.Map;

import domain.repository.SeatRepository;

/**
 * In-Memory persistence implementation for Seat entities.
 * 
 * Essential for the concurrency and locking mechanism.
 * 
 * From Class Diagram (Figure 1):
 *   - Methods: findById(id) : Seat
 *              updateStatus(id, status) : void
 * 
 * From Sequence Diagram (Figure 2, 3, 5):
 *   updateStatus() is heavily used to synchronize domain state with the database,
 *   handling temporary locks, finalizing sales, and rolling back on failures.
 * 
 * @see domain.entity.Seat
 */
public class InMemorySeatRepository implements SeatRepository {

    /** Simulates a database table for Seats mapped by matchId, then by seatId */
    private Map<String, Map<String, Seat>> seatDatabase = new HashMap<>();

    /**
     * Helper method to parse matchId from seatId.
     * e.g., "SEAT-M-SL-01-V1" -> "M-SL-01"
     */
    private String parseMatchId(String seatId) {
        if (seatId == null) return null;
        String[] parts = seatId.split("-");
        if (parts.length >= 4) {
            StringBuilder matchId = new StringBuilder();
            for (int i = 1; i < parts.length - 1; i++) {
                if (i > 1) matchId.append("-");
                matchId.append(parts[i]);
            }
            return matchId.toString();
        }
        return null;
    }

    /**
     * Internal method to seed seats when a match is created.
     */
    public void save(Seat seat) {
        seatDatabase.computeIfAbsent(seat.getMatchId(), k -> new HashMap<>()).put(seat.getSeatId(), seat);
    }

    /**
     * Retrieves a Seat by its ID.
     * 
     * From Class Diagram: findById(id) : Seat
     *
     * @param id the seat ID to search for
     * @return the Seat object, or null if not found
     */
    public Seat findById(String id) {
        String matchId = parseMatchId(id);
        if (matchId != null) {
            Map<String, Seat> matchSeats = seatDatabase.get(matchId);
            if (matchSeats != null) {
                Seat seat = matchSeats.get(id);
                if (seat != null) {
                    return seat;
                }
            }
        }
        
        // Fallback: search all matches if matchId cannot be parsed or not found in the parsed match
        for (Map<String, Seat> matchSeats : seatDatabase.values()) {
            if (matchSeats.containsKey(id)) {
                return matchSeats.get(id);
            }
        }
        return null;
    }

    /**
     * Updates the persistence state of a specific seat.
     * 
     * From Class Diagram: updateStatus(id, status) : void
     * 
     * From Statechart Diagram (Figure 6):
     *   Ensures that database state matches the domain entity state.
     *
     * @param id     the ID of the seat to update
     * @param status the new SeatStatus (EMPTY, LOCKED, or SOLD)
     */
    public void updateStatus(String id, SeatStatus status) {
        Seat seat = findById(id);
        if (seat == null) {
            return;
        }
        seat.setStatus(status);
    }
}
