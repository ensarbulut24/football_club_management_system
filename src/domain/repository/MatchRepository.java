package domain.repository;

import domain.entity.Match;
import java.util.List;

public interface MatchRepository {
    void save(Match match);
    Match findById(String id);
    List<Match> findAll();
    List<Match> findByHomeTeam(String homeTeam);
}
