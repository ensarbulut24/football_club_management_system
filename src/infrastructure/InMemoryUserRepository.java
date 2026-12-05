package infrastructure;

import domain.entity.User;
import domain.entity.RegisteredFan;
import domain.entity.SeasonTicketHolder;
import domain.entity.SystemAdmin;
import domain.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;

/**
 * In-Memory persistence implementation for User entities.
 * 
 * Simulates a database for storing and retrieving users (RegisteredFan,
 * SeasonTicketHolder, SystemAdmin) using high-speed RAM operations.
 * 
 * From Class Diagram (Figure 1):
 *   - Methods: findByTckn(tckn) : User
 *              findById(id) : User
 * 
 * From Sequence Diagram (Figure 4 - Ticket Transfer):
 *   findByTckn(recipientTckn) is used to validate the recipient fan.
 *   findById(ownerId) is used to validate the ticket owner.
 * 
 * @see domain.entity.User
 */
public class InMemoryUserRepository implements UserRepository {

    /** Simulates a database table mapped by userId */
    private Map<String, User> userDatabaseById = new HashMap<>();

    /** Simulates an index table mapped by national ID (TCKN) */
    private Map<String, User> userDatabaseByTckn = new HashMap<>();

    /** Simulates an index table mapped by username */
    private Map<String, User> userDatabaseByUsername = new HashMap<>();

    public InMemoryUserRepository() {
        // Pre-populating System Admins
        SystemAdmin admin1 = new SystemAdmin("U-ADMIN-1", "10265954574", "Arda Bilgi", "arda", "arda");
        SystemAdmin admin2 = new SystemAdmin("U-ADMIN-2", "10259990106", "Mert Biyik", "mert", "mert");
        SystemAdmin admin3 = new SystemAdmin("U-ADMIN-3", "10061975896", "Ensar Bulut", "ensar", "ensar");
        save(admin1);
        save(admin2);
        save(admin3);

        RegisteredFan fan1 = new RegisteredFan("U-FAN-1", "22222222220", "Ahmet Yilmaz", "ahmetyilmaz", "pass123");
        save(fan1);

        SeasonTicketHolder fan2 = new SeasonTicketHolder("U-STH-1", "33333333330", "Mehmet Demir", "mehmetdemir", "pass456");
        save(fan2);
    }

    /**
     * Internal helper to persist a user.
     * @param user the user to save
     */
    public void save(User user) {
        userDatabaseById.put(user.getUserId(), user);
        userDatabaseByTckn.put(user.getNationalId_TCKN(), user);
        if (user.getUsername() != null && !user.getUsername().isEmpty()) {
            userDatabaseByUsername.put(user.getUsername(), user);
        }
    }

    /**
     * Retrieves a user by their National ID (TCKN).
     * 
     * From Class Diagram: findByTckn(tckn) : User
     *
     * @param tckn the national ID to search for
     * @return the User object, or null if not found
     */
    public User findByTckn(String tckn) {
        User user = userDatabaseByTckn.get(tckn);
        /*
        if (user != null) {
            System.out.println("[INFRA] Fetched User by TCKN: " + tckn);
        } else {
            System.out.println("[INFRA] User not found by TCKN: " + tckn);
        }
        */
        return user;
    }

    /**
     * Retrieves a user by their unique User ID.
     * 
     * From Class Diagram: findById(id) : User
     *
     * @param id the user ID to search for
     * @return the User object, or null if not found
     */
    public User findById(String id) {
        User user = userDatabaseById.get(id);
        /*
        if (user != null) {
            System.out.println("[INFRA] Fetched User by ID: " + id);
        } else {
            System.out.println("[INFRA] User not found by ID: " + id);
        }
        */
        return user;
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username the username to search for
     * @return the User object, or null if not found
     */
    public User findByUsername(String username) {
        User user = userDatabaseByUsername.get(username);
        /*
        if (user != null) {
            System.out.println("[INFRA] Fetched User by Username: " + username);
        } else {
            System.out.println("[INFRA] User not found by Username: " + username);
        }
        */
        return user;
    }
}
