package web;

import exception.InvalidInputException;

/**
 * Wrong recovery-code tries for "forgot password": 5 wrong codes in a row lock that
 * account's reset for 15 minutes, so a code cannot be found by guessing.
 * Parallel arrays + a counter (no Collections); kept in memory only.
 * Owner: Cheng
 */
public class PasswordResets {

    private static final int MAX_TRIES = 5;
    private static final int MAX_ENTRIES = 200;

    // ----- recovery code tries: 5 wrong in a row lock that username for 15 minutes -----

    private static final long LOCK_MS = 15L * 60 * 1000;
    private String[] failUser = new String[MAX_ENTRIES];
    private int[] failCount = new int[MAX_ENTRIES];
    private long[] failSince = new long[MAX_ENTRIES];
    private int failTotal = 0;

    /** Throws if this username had too many wrong recovery codes in the last 15 minutes. */
    public void checkNotLocked(String username) throws InvalidInputException {
        int i = findFail(username);
        if (i == -1) {
            return;
        }
        if (System.currentTimeMillis() - failSince[i] > LOCK_MS) {
            removeFail(i);     // the 15 minutes are over: start counting again
            return;
        }
        if (failCount[i] >= MAX_TRIES) {
            throw new InvalidInputException("Too many wrong recovery codes. Please wait 15 minutes and try again.");
        }
    }

    /** Counts one wrong recovery code for this username. */
    public void recoveryFailed(String username) {
        int i = findFail(username);
        if (i == -1) {
            if (failTotal >= MAX_ENTRIES) {
                removeFail(0);
            }
            i = failTotal;
            failTotal++;
            failUser[i] = username;
            failCount[i] = 0;
            failSince[i] = System.currentTimeMillis();
        }
        failCount[i]++;
    }

    /** A correct recovery code clears the wrong tries. */
    public void recoveryOk(String username) {
        int i = findFail(username);
        if (i != -1) {
            removeFail(i);
        }
    }

    private int findFail(String username) {
        for (int i = 0; i < failTotal; i++) {
            if (failUser[i].equals(username)) {
                return i;
            }
        }
        return -1;
    }

    private void removeFail(int i) {
        for (int j = i; j < failTotal - 1; j++) {
            failUser[j] = failUser[j + 1];
            failCount[j] = failCount[j + 1];
            failSince[j] = failSince[j + 1];
        }
        failTotal--;
        failUser[failTotal] = null;
    }
}
