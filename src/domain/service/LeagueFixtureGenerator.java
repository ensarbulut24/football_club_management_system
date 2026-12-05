package domain.service;

import domain.value.Team;
import domain.value.MatchSlot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LeagueFixtureGenerator {

    private static final LocalTime[] KICKOFF_TIMES = {
        LocalTime.of(14, 0),
        LocalTime.of(17, 0),
        LocalTime.of(19, 0),
        LocalTime.of(20, 45)
    };

    public static List<MatchSlot> generateFixture(List<Team> teams, LocalDate seasonStartDate) {
        if (teams.size() != 18) {
            throw new IllegalArgumentException("League requires exactly 18 teams.");
        }

        int n = teams.size();
        List<MatchSlot> firstHalf = new ArrayList<>();
        Random random = new Random(42);

        // Circle method: fix teams[0], rotate teams[1..17]
        int[] circle = new int[n - 1];
        for (int i = 0; i < n - 1; i++) {
            circle[i] = i + 1;
        }

        for (int round = 0; round < n - 1; round++) {
            int week = round + 1;
            LocalDate matchDay = seasonStartDate.plusWeeks(round);

            // Match 1: fixed team (index 0) vs last in circle
            Team home, away;
            if (round % 2 == 0) {
                home = teams.get(0);
                away = teams.get(circle[n - 2]);
            } else {
                home = teams.get(circle[n - 2]);
                away = teams.get(0);
            }
            LocalTime kickoff = KICKOFF_TIMES[random.nextInt(KICKOFF_TIMES.length)];
            firstHalf.add(new MatchSlot(week, home, away, LocalDateTime.of(matchDay, kickoff)));

            // Remaining 8 matches: circle[i] vs circle[n-3-i]
            for (int i = 0; i < (n - 2) / 2; i++) {
                int firstIdx = circle[i];
                int secondIdx = circle[n - 3 - i];

                if (i % 2 == 0) {
                    home = teams.get(firstIdx);
                    away = teams.get(secondIdx);
                } else {
                    home = teams.get(secondIdx);
                    away = teams.get(firstIdx);
                }
                kickoff = KICKOFF_TIMES[random.nextInt(KICKOFF_TIMES.length)];
                firstHalf.add(new MatchSlot(week, home, away, LocalDateTime.of(matchDay, kickoff)));
            }

            // Rotate circle right by 1
            int last = circle[n - 2];
            System.arraycopy(circle, 0, circle, 1, n - 2);
            circle[0] = last;
        }

        // Second half: mirror with swapped home/away, weeks 18-34
        List<MatchSlot> allMatches = new ArrayList<>(firstHalf);
        for (MatchSlot slot : firstHalf) {
            int newWeek = slot.getWeekNumber() + 17;
            LocalDate newDate = seasonStartDate.plusWeeks(newWeek - 1);
            LocalTime kickoff = KICKOFF_TIMES[random.nextInt(KICKOFF_TIMES.length)];
            allMatches.add(new MatchSlot(newWeek, slot.getAwayTeam(), slot.getHomeTeam(),
                                         LocalDateTime.of(newDate, kickoff)));
        }

        return allMatches;
    }
}
