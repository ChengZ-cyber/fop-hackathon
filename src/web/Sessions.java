package web;

import java.security.SecureRandom;
import model.User;

/**
 * Who is logged in, one entry per browser (so many people can use StudyPal at the same time).
 * Login gives the browser a random "sid" cookie; every request brings it back and
 * find() turns it into the User. Stored as parallel arrays + a counter (no Collections).
 * Kept in memory only: restarting the server logs everyone out.
 * Owner: Cheng
 */
public class Sessions {

    /** How many browsers can be logged in at once; the oldest is dropped when full. */
    private static final int MAX_SESSIONS = 500;
    /** A login lasts 7 days without being used. */
    public static final long MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000;

    private String[] tokens = new String[MAX_SESSIONS];
    private User[] users = new User[MAX_SESSIONS];
    private long[] lastSeen = new long[MAX_SESSIONS];
    private int count = 0;

    // SecureRandom makes numbers that cannot be guessed (java.security, beyond the course):
    // a guessed sid would let someone use another person's account
    private SecureRandom random = new SecureRandom();

    /** Starts a session for a user and returns its new random token (64 hex characters). */
    public String create(User user) {
        if (count >= MAX_SESSIONS) {
            removeAt(oldestIndex());
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = toHex(bytes);
        tokens[count] = token;
        users[count] = user;
        lastSeen[count] = System.currentTimeMillis();
        count++;
        return token;
    }

    /** The user of a token, or null if the token is unknown or too old. */
    public User find(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        long now = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            if (tokens[i].equals(token)) {
                if (now - lastSeen[i] > MAX_AGE_MS) {
                    removeAt(i);
                    return null;
                }
                lastSeen[i] = now;
                return users[i];
            }
        }
        return null;
    }

    /** Ends one session (logout). */
    public void remove(String token) {
        for (int i = 0; i < count; i++) {
            if (tokens[i].equals(token)) {
                removeAt(i);
                return;
            }
        }
    }

    /** Ends every session of a user except one (e.g. after a password change, other browsers log out). */
    public void removeOthers(User user, String keepToken) {
        int i = 0;
        while (i < count) {
            if (users[i] == user && !tokens[i].equals(keepToken)) {
                removeAt(i);       // the next entry moves into slot i, so i stays
            } else {
                i++;
            }
        }
    }

    // ----- helpers -----

    /** Removes slot i and moves the later entries one place forward. */
    private void removeAt(int i) {
        for (int j = i; j < count - 1; j++) {
            tokens[j] = tokens[j + 1];
            users[j] = users[j + 1];
            lastSeen[j] = lastSeen[j + 1];
        }
        count--;
        tokens[count] = null;
        users[count] = null;
    }

    /** Index of the session that was used longest ago. */
    private int oldestIndex() {
        int oldest = 0;
        for (int i = 1; i < count; i++) {
            if (lastSeen[i] < lastSeen[oldest]) {
                oldest = i;
            }
        }
        return oldest;
    }

    /** Bytes -> hex text, e.g. {15, 255} -> "0fff". */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("%02x", bytes[i] & 0xff));
        }
        return sb.toString();
    }
}
