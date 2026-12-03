package model;

/**
 * STUB - the admin account (only username + password are saved).
 * Owner: Yunxian
 */
public class Admin extends User {

    public Admin(String username, String password) {
        super(username, password);
    }

    public String getRole() {
        return "ADMIN";
    }

    public String toFileLine() {
        // TODO(Yunxian): ADMIN|username|password
        return "";
    }
}
