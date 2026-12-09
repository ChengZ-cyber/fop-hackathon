package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Base class for every account (Student or Admin).
 * Owner: Yunxian
 */

public abstract class User {

    private String username;
    /**
     * The saved password is never the password itself but "sha256$salt$hash":
     * a random salt + the SHA-256 hash of (salt + password), repeated HASH_ROUNDS times.
     * Anyone who reads users.txt still cannot see or reuse the real passwords.
     */
    private String password;

    private static final String PREFIX = "sha256$";
    private static final int HASH_ROUNDS = 10000;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * password may be a plain password (new account) or an already saved "sha256$..." value
     * (loaded from users.txt). A plain one is hashed here, so old saves with plain passwords
     * are converted the first time they are loaded.
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password.startsWith(PREFIX) ? password : hash(password, newSalt());
    }

    public String getUsername() {
        return username;
    }

    /** The saved form "sha256$salt$hash" (for users.txt), never the real password. */
    public String getPassword() {
        return password;
    }

    /** True if plain is this user's password (hash it with the same salt and compare). */
    public boolean checkPassword(String plain) {
        return matches(password, plain);
    }

    /**
     * True if plain hashes to a saved "sha256$salt$hash" value (passwords and recovery codes).
     * protected = only User and its subclasses (Student, Admin) can use it.
     */
    protected static boolean matches(String saved, String plain) {
        if (plain == null || saved == null) {
            return false;
        }
        String[] parts = saved.split("\\$");   // "sha256", salt, hash ($ must be escaped in split)
        if (parts.length != 3) {
            return false;
        }
        // MessageDigest.isEqual compares in constant time (does not leak how many characters matched)
        return MessageDigest.isEqual(hash(plain, parts[1]).getBytes(StandardCharsets.UTF_8),
                saved.getBytes(StandardCharsets.UTF_8));
    }

    /** New password (plain); the rules are checked in UserManager first. Saved hashed with a new salt. */
    public void setPassword(String plain) {
        this.password = hash(plain, newSalt());
    }

    // ----- hashing (java.security is beyond the course: SHA-256 turns text into a fixed
    //       fingerprint that cannot be turned back into the text) -----

    /** "sha256$salt$hash" for a plain password and a salt. */
    protected static String hash(String plain, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = (salt + plain).getBytes(StandardCharsets.UTF_8);
            for (int i = 0; i < HASH_ROUNDS; i++) {   // many rounds make guessing slower
                md.reset();
                bytes = md.digest(bytes);
            }
            return PREFIX + salt + "$" + toHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            // every Java has SHA-256, so this never happens
            throw new IllegalStateException("SHA-256 is missing", e);
        }
    }

    /** A random 16-byte salt as hex, different for every password. */
    protected static String newSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return toHex(salt);
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("%02x", bytes[i] & 0xff));
        }
        return sb.toString();
    }

    /** "STUDENT" or "ADMIN" */
    public abstract String getRole();

    /** One line for users.txt (format: FRAMEWORK.md section 8) */
    public abstract String toFileLine();
}
