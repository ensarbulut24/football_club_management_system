package infrastructure;

import domain.entity.SeasonPass;
import domain.repository.SeasonPassRepository;

import java.util.HashMap;
import java.util.Map;

public class InMemorySeasonPassRepository implements SeasonPassRepository {

    private Map<String, SeasonPass> database = new HashMap<>();

    @Override
    public void save(SeasonPass seasonPass) {
        database.put(seasonPass.getPassId(), seasonPass);
        // System.out.println("[INFRA] SeasonPass saved: " + seasonPass.getPassId());
    }

    @Override
    public SeasonPass findById(String passId) {
        return database.get(passId);
    }
}
