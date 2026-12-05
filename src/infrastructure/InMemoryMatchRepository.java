package infrastructure;

import domain.entity.Match;
import domain.repository.MatchRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryMatchRepository implements MatchRepository {
    private Map<String, Match> matchDatabase = new HashMap<>();

    @Override
    public void save(Match match) {
        matchDatabase.put(match.getMatchId(), match);
    }

    @Override
    public Match findById(String id) {
        return matchDatabase.get(id);
    }

    @Override
    public List<Match> findAll() {
        return new ArrayList<>(matchDatabase.values());
    }

    @Override
    public List<Match> findByHomeTeam(String homeTeam) {
        List<Match> result = new ArrayList<>();
        for (Match match : matchDatabase.values()) {
            if (match.getHomeTeam().equals(homeTeam)) {
                result.add(match);
            }
        }
        result.sort((a, b) -> a.getMatchDateTime().compareTo(b.getMatchDateTime()));
        return result;
    }
}
