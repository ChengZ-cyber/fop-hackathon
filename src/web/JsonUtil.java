package web;

/**
 * STUB - builds JSON strings by hand (no JSON library allowed).
 * Owner: Cheng (Phase 1)
 */
public class JsonUtil {

    /** Escapes \ " newline tab \r so the text is safe inside a JSON string */
    public static String escape(String s) {
        // TODO(Cheng): Phase 1
        return s;
    }

    // Method overloading: one field(...) for each value type
    public static String field(String name, String value) {
        // TODO(Cheng): Phase 1
        return "";
    }

    public static String field(String name, int value) {
        // TODO(Cheng): Phase 1
        return "";
    }

    public static String field(String name, boolean value) {
        // TODO(Cheng): Phase 1
        return "";
    }

    public static String field(String name, double value) {
        // TODO(Cheng): Phase 1
        return "";
    }

    /** {"ok":false,"error":"<exception class name>","message":"<message>"} */
    public static String error(Exception e) {
        // TODO(Cheng): Phase 1
        return "{\"ok\":false}";
    }
}
