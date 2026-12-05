package domain.entity;

import java.util.List;

/**
 * Represents a system administrator responsible for managing the football club's
 * match fixtures, ticket prices, and overall system settings.
 * 
 * From Class Diagram (Figure 1):
 *   - Inherits from: User
 *   - Methods: createMatch(metadata) : Match
 * 
 * From Use Case 4 (Define & Publish New Match):
 *   The admin enters match metadata (Teams, Date, Time, Venue),
 *   configures stadium layout with category-based pricing,
 *   sets sale schedule, and publishes the match for sale.
 * 
 * @see User
 * @see Match
 */
public class SystemAdmin extends User {

    /**
     * Constructs a new SystemAdmin with the specified attributes.
     *
     * @param userId         unique identifier for this admin
     * @param nationalId_TCKN national ID (TCKN) for identity verification
     * @param fullName       full name of the administrator
     * @param username       username for login
     * @param password       password for login authentication
     */
    public SystemAdmin(String userId, String nationalId_TCKN, String fullName, String username, String password) {
        super(userId, nationalId_TCKN, fullName, username, password);
    }

    /**
     * Creates a new match and initializes its seat inventory.
     * 
     * From Class Diagram: createMatch(metadata) : Match
     * 
     * From Statechart Diagram (Figure 6 - Seat Lifecycle):
     *   SystemAdmin.createMatch(metadata) is the initial trigger that
     *   instantiates all seats in the default SeatStatus.EMPTY state.
     * 
     * From Use Case 4: Admin enters match metadata, configures stadium layout
     * with category-based pricing, and publishes the match.
     *
     * @param matchId   unique identifier for the new match
     * @param homeTeam  name of the home team
     * @param awayTeam  name of the away team
     * @param matchDate date and time of the match
     * @param venue     stadium/venue name
     * @param seatConfigs list of seat configurations [category, count, price]
     * @return the newly created Match object with initialized seats
     */
    public Match createMatch(String matchId, String homeTeam, String awayTeam,
                              java.time.LocalDateTime matchDateTime, String venue, List<String[]> seatConfigs) {
        Match match = new Match(matchId, homeTeam, awayTeam, matchDateTime, venue);

        // Initialize seats based on configuration (stadium layout)
        int seatCounter = 1;
        for (String[] config : seatConfigs) {
            String category = config[0];          // e.g., "VIP", "Standard", "Tribune"
            int count = Integer.parseInt(config[1]); // number of seats in this category
            double price = Double.parseDouble(config[2]); // price per seat

            for (int i = 0; i < count; i++) {
                String seatId = "SEAT-" + matchId + "-" + category.charAt(0) + (i + 1);
                Seat seat = new Seat(seatId, price, category, matchId);
                match.addSeat(seat);
            }
        }

        // Publish the match for sale
        match.publish();

        // System.out.println("[DOMAIN] Admin '" + fullName + "' created match: " + homeTeam + " vs " + awayTeam +
        //         " with " + match.getSeats().size() + " seats.");

        return match;
    }

    @Override
    public String toString() {
        return "SystemAdmin{" +
                "userId='" + userId + '\'' +
                ", TCKN='" + nationalId_TCKN + '\'' +
                ", fullName='" + fullName + '\'' +
                '}';
    }
}
