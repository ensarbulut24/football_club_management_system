package domain.entity;

/**
 * Abstract base class representing a system user.
 * 
 * This is the root of the User hierarchy in the Domain Layer.
 * Contains common attributes shared by all user types: RegisteredFan,
 * SeasonTicketHolder, and SystemAdmin.
 * 
 * From Class Diagram (Figure 1):
 *   - Attributes: userId (String), nationalId_TCKN (String), fullName (String)
 *   - Methods: login() : boolean
 * 
 * Inheritance Hierarchy:
 *   User (abstract)
 *     ├── RegisteredFan
 *     │     └── SeasonTicketHolder
 *     └── SystemAdmin
 * 
 * @see RegisteredFan
 * @see SeasonTicketHolder
 * @see SystemAdmin
 */
public abstract class User {

    /** Unique identifier for the user */
    protected String userId;

    /** National ID number (TCKN) used for identity verification */
    protected String nationalId_TCKN;

    /** Full name of the user */
    protected String fullName;

    /** Username for login */
    protected String username;

    /** Password for authentication */
    protected String password;

    /**
     * Constructs a new User with the specified attributes.
     *
     * @param userId         unique identifier for this user
     * @param nationalId_TCKN national ID (TCKN) for identity verification
     * @param fullName       full name of the user
     * @param username       username for login
     * @param password       password for login authentication
     */
    public User(String userId, String nationalId_TCKN, String fullName, String username, String password) {
        this.userId = userId;
        this.nationalId_TCKN = nationalId_TCKN;
        this.fullName = fullName;
        this.username = username;
        this.password = password;
    }

    /**
     * Authenticates the user by verifying the provided password.
     * 
     * From Class Diagram: login() : boolean
     *
     * @param inputPassword the password to verify
     * @return true if authentication is successful, false otherwise
     */
    public boolean login(String inputPassword) {
        if (inputPassword == null || inputPassword.isEmpty()) {
            // System.out.println("[AUTH] Login failed: Password cannot be empty.");
            return false;
        }
        if (this.password.equals(inputPassword)) {
            // System.out.println("[AUTH] User '" + fullName + "' logged in successfully.");
            return true;
        } else {
            // System.out.println("[AUTH] Login failed: Invalid password for user '" + fullName + "'.");
            return false;
        }
    }

    // ==================== Getters ====================

    public String getUserId() {
        return userId;
    }

    public String getNationalId_TCKN() {
        return nationalId_TCKN;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "userId='" + userId + '\'' +
                ", TCKN='" + nationalId_TCKN + '\'' +
                ", fullName='" + fullName + '\'' +
                '}';
    }
}
