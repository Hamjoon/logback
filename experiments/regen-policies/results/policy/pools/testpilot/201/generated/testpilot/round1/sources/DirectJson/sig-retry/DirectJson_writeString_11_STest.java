package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeString_11_STest {

    /**
     * Helper that extracts the JSON text produced by {@link DirectJson}.
     * <p>
     * In recent Logback versions {@code DirectJson} overrides {@code toString()},
     * but older releases expose the generated JSON via {@code getJson()}.
     * This helper works with both APIs, falling back to reflection if necessary.
     */
    private static String json(DirectJson dj) {
        // Prefer an explicit getJson() method if it exists.
        try {
            return (String) DirectJson.class.getMethod("getJson").invoke(dj);
        } catch (NoSuchMethodException ignored) {
            // No getJson() – try to use toString()
            try {
                return dj.toString();
            } catch (Exception e) {
                // As a last resort, read the private StringBuilder field via reflection.
                try {
                    java.lang.reflect.Field sbField = DirectJson.class.getDeclaredField("sb");
                    sbField.setAccessible(true);
                    Object sb = sbField.get(dj);
                    return sb.toString();
                } catch (Exception ex) {
                    throw new AssertionError("Unable to obtain JSON output from DirectJson", ex);
                }
            }
        } catch (Exception e) {
            throw new AssertionError("Failed to invoke DirectJson#getJson()", e);
        }
    }

    @Test
    public void testWriteString() {
        // simple string – no escaping required
        DirectJson dj1 = new DirectJson();
        dj1.writeString("simple");
        assertEquals("\"simple\"", json(dj1));

        // string containing a double‑quote – must be escaped as \"
        DirectJson dj2 = new DirectJson();
        dj2.writeString("He said \"Hello\"");
        assertEquals("\"He said \\\"Hello\\\"\"", json(dj2));

        // string containing a backslash – must be escaped as \\
        DirectJson dj3 = new DirectJson();
        dj3.writeString("C:\\path\\to\\file");
        assertEquals("\"C:\\\\path\\\\to\\\\file\"", json(dj3));

        // string containing control characters (newline, tab) – must be escaped as \n and \t
        DirectJson dj4 = new DirectJson();
        dj4.writeString("Line1\nLine2\tEnd");
        assertEquals("\"Line1\\nLine2\\tEnd\"", json(dj4));

        // string containing a mix of characters that need escaping
        DirectJson dj5 = new DirectJson();
        dj5.writeString("Quote:\" Backslash:\\ Newline:\n Tab:\t");
        assertEquals("\"Quote:\\\" Backslash:\\\\ Newline:\\n Tab:\\t\"", json(dj5));
    }
}
