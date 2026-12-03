package model;

/**
 * STUB - base class for every account (Student or Admin).
 * Owner: Yunxian
 */
public abstract class User {

    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    /** "STUDENT" or "ADMIN" */
    public abstract String getRole();

    /** One line for users.txt (format: FRAMEWORK.md section 8) */
    public abstract String toFileLine();
}
