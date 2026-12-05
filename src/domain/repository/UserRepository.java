package domain.repository;

import domain.entity.User;

public interface UserRepository {
    void save(User user);
    User findById(String id);
    User findByTckn(String tckn);
    User findByUsername(String username);
}
