package domain.value;

import java.time.LocalDateTime;
import java.util.Objects;

public class MatchSlot {
    private final int weekNumber;
    private final Team homeTeam;
    private final Team awayTeam;
    private final LocalDateTime scheduledDateTime;

    public MatchSlot(int weekNumber, Team homeTeam, Team awayTeam, LocalDateTime scheduledDateTime) {
        this.weekNumber = weekNumber;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.scheduledDateTime = scheduledDateTime;
    }

    public int getWeekNumber() { return weekNumber; }
    public Team getHomeTeam() { return homeTeam; }
    public Team getAwayTeam() { return awayTeam; }
    public LocalDateTime getScheduledDateTime() { return scheduledDateTime; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MatchSlot matchSlot = (MatchSlot) o;
        return weekNumber == matchSlot.weekNumber &&
               Objects.equals(homeTeam, matchSlot.homeTeam) &&
               Objects.equals(awayTeam, matchSlot.awayTeam) &&
               Objects.equals(scheduledDateTime, matchSlot.scheduledDateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(weekNumber, homeTeam, awayTeam, scheduledDateTime);
    }

    @Override
    public String toString() {
        return "MatchSlot{" +
               "weekNumber=" + weekNumber +
               ", homeTeam=" + homeTeam +
               ", awayTeam=" + awayTeam +
               ", scheduledDateTime=" + scheduledDateTime +
               '}';
    }
}
