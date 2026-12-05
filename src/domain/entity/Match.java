package domain.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a football match in the system.
 * 
 * A Match holds a strong composition relationship with the Seat class,
 * meaning one match contains multiple (many) seats. When a match is created
 * by the SystemAdmin, all associated seats are instantiated in the default
 * SeatStatus.EMPTY state.
 * 
 * From Class Diagram (Figure 1):
 *   - Attributes: matchId (String), homeTeam (String), awayTeam (String), matchDateTime (LocalDateTime)
 *   - Relationship: contains → many Seat (Composition)
 * 
 * @see Seat
 * @see SystemAdmin#createMatch
 */
public class Match {

    /** Unique identifier for this match */
    private String matchId;

    /** Name of the home team */
    private String homeTeam;

    /** Name of the away team */
    private String awayTeam;

    /** Date and time of the match */
    private LocalDateTime matchDateTime;

    /** Venue / stadium name */
    private String venue;

    /** List of seats for this match (Composition: Match contains many Seats) */
    private List<Seat> seats;

    /** Whether the match is published and available for ticket sales */
    private boolean isPublished;

    /**
     * Constructs a new Match with the specified metadata.
     *
     * @param matchId       unique identifier for this match
     * @param homeTeam      name of the home team
     * @param awayTeam      name of the away team
     * @param matchDateTime date and time of the match
     * @param venue         stadium/venue name
     */
    public Match(String matchId, String homeTeam, String awayTeam, LocalDateTime matchDateTime, String venue) {
        this.matchId = matchId;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.matchDateTime = matchDateTime;
        this.venue = venue;
        this.seats = new ArrayList<>();
        this.isPublished = false;
    }

    /**
     * Adds a seat to this match's seat inventory.
     * Enforces the composition relationship: Match contains many Seats.
     *
     * @param seat the seat to add to this match
     */
    public void addSeat(Seat seat) {
        this.seats.add(seat);
    }

    /**
     * Publishes the match, making it available for ticket sales.
     * From Use Case 4: Admin clicks "Publish" to make match visible.
     */
    public void publish() {
        this.isPublished = true;
    }

    // ==================== Getters & Setters ====================

    public String getMatchId() {
        return matchId;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public LocalDateTime getMatchDateTime() {
        return matchDateTime;
    }

    public void setMatchDateTime(LocalDateTime matchDateTime) {
        this.matchDateTime = matchDateTime;
    }

    public String getVenue() {
        return venue;
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    public boolean isPublished() {
        return isPublished;
    }

    public void setPublished(boolean published) {
        isPublished = published;
    }

    @Override
    public String toString() {
        return "Match{" +
                "matchId='" + matchId + '\'' +
                ", homeTeam='" + homeTeam + '\'' +
                ", awayTeam='" + awayTeam + '\'' +
                ", matchDateTime=" + matchDateTime +
                ", venue='" + venue + '\'' +
                ", seats=" + seats.size() +
                ", isPublished=" + isPublished +
                '}';
    }
}
