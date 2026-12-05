package model;

/**
 * The admin account. Stores nothing extra: only the login credentials
 * inherited from User. Admins manage the shop and view student statistics,
 * so they never own a companion, coins, or game progress.
 * Owner: Yunxian
 */
public class Admin extends User {

    /**
     * Credentials are handled by the parent class: super(...) calls
     * User's constructor, which stores them in its private fields.
     */
    public Admin(String username, String password) {
        super(username, password);
    }

    /** Polymorphism: same method as Student, different answer. */
    public String getRole() {
        return "ADMIN";
    }

    /**
     * One line for users.txt in the format: ADMIN|username|password
     * (game progress fields only exist on STUDENT lines).
     */
    public String toFileLine() {
        // getRole() instead of a hardcoded "ADMIN" keeps one source of truth
        String saveFileLine = getRole() + "|" + getUsername() + "|" + getPassword();
        return saveFileLine;
    }
}
