package web;

/**
 * Builds JSON text by hand with String methods (no JSON library is allowed).
 * Every method is static, so any class can call it without creating an object,
 * e.g. JsonUtil.field("coins", 56) gives "coins":56
 * Owner: Cheng
 */
public class JsonUtil {

    /**
     * Makes text safe to put inside a JSON string (between two double quotes).
     * Order matters: the backslash is replaced FIRST, otherwise the backslashes
     * we add for \" and \n would be doubled again.
     * Other invisible control characters (code below 32) become \\u00XX,
     * because JSON does not allow them raw inside a string.
     * A null value becomes an empty string so the JSON is never broken.
     */
    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        String result = "";
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') {
                result = result + "\\\\";
            } else if (c == '"') {
                result = result + "\\\"";
            } else if (c == '\n') {
                result = result + "\\n";
            } else if (c == '\r') {
                result = result + "\\r";
            } else if (c == '\t') {
                result = result + "\\t";
            } else if (c < 32) {
                // String.format("%04x", 7) gives "0007" (4 hex digits, padded with zeros)
                result = result + "\\u" + String.format("%04x", (int) c);
            } else {
                result = result + c;
            }
        }
        return result;
    }

    /** Wraps text in double quotes after escaping it: Mochi -> "Mochi" */
    public static String quote(String s) {
        return "\"" + escape(s) + "\"";
    }

    // ----- Method overloading: the same name field(...) for each value type. -----
    // Java picks the right version from the type of the second argument.

    /** "name":"text" */
    public static String field(String name, String value) {
        return quote(name) + ":" + quote(value);
    }

    /** "name":123 */
    public static String field(String name, int value) {
        return quote(name) + ":" + value;
    }

    /** "name":true */
    public static String field(String name, boolean value) {
        return quote(name) + ":" + value;
    }

    /** "name":1.5 */
    public static String field(String name, double value) {
        return quote(name) + ":" + value;
    }

    /**
     * "name":<json> for a value that is already JSON (an object {...},
     * an array [...] or null), so it must NOT be quoted again.
     */
    public static String fieldJson(String name, String json) {
        return quote(name) + ":" + json;
    }

    /**
     * Error reply for any exception:
     * {"ok":false,"error":"<exception class name>","message":"<message>"}
     * getSimpleName() gives the class name without the package,
     * e.g. "InsufficientCoinsException" instead of "exception.InsufficientCoinsException".
     */
    public static String error(Exception e) {
        return "{" + field("ok", false)
                + "," + field("error", e.getClass().getSimpleName())
                + "," + field("message", e.getMessage())
                + "}";
    }
}
