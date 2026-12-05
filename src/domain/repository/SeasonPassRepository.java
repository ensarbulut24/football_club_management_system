package domain.repository;

import domain.entity.SeasonPass;

public interface SeasonPassRepository {
    void save(SeasonPass seasonPass);
    SeasonPass findById(String passId);
}
