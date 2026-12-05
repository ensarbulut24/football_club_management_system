package domain.value;

import java.util.Objects;

public class Team {
    private final String teamId;
    private final String name;
    private final String homeStadium;

    public Team(String teamId, String name, String homeStadium) {
        this.teamId = teamId;
        this.name = name;
        this.homeStadium = homeStadium;
    }

    public String getTeamId() { return teamId; }
    public String getName() { return name; }
    public String getHomeStadium() { return homeStadium; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Team team = (Team) o;
        return Objects.equals(teamId, team.teamId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(teamId);
    }

    @Override
    public String toString() {
        return name + " (" + homeStadium + ")";
    }
}
