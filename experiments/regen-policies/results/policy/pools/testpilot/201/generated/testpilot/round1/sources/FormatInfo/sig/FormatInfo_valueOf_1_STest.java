package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FormatInfo#valueOf(String)}.
 */
public class FormatInfo_valueOf_1_STest {

    @Test
    public void testValueOf() {
        // ---- valid pattern with left‑align flag and both min/max ----
        FormatInfo fi1 = FormatInfo.valueOf("-5.10");
        assertEquals(5, getIntField(fi1, "min"));
        assertEquals(10, getIntField(fi1, "max"));
        assertTrue(getBooleanField(fi1, "leftAlign", "leftPad"));

        // ---- valid pattern with only a minimum width ----
        FormatInfo fi2 = FormatInfo.valueOf("5");
        assertEquals(5, getIntField(fi2, "min"));
        assertEquals(Integer.MAX_VALUE, getIntField(fi2, "max"));
        assertFalse(getBooleanField(fi2, "leftAlign", "leftPad"));

        // ---- valid pattern with only a maximum width ----
        FormatInfo fi3 = FormatInfo.valueOf(".10");
        assertEquals(0, getIntField(fi3, "min"));
        assertEquals(10, getIntField(fi3, "max"));
        assertFalse(getBooleanField(fi3, "leftAlign", "leftPad"));

        // ---- invalid pattern must throw IllegalArgumentException ----
        try {
            FormatInfo.valueOf("invalid");
            fail("Expected IllegalArgumentException for malformed pattern");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }

    // -----------------------------------------------------------------
    // Helper methods that use reflection to read private fields of
    // FormatInfo. The actual field names in Logback are "min", "max"
    // and either "leftAlign" (for the '-' flag) or "leftPad".  The
    // helpers try both possibilities so the test stays robust against
    // minor source‑code changes.
    // -----------------------------------------------------------------
    private static int getIntField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getInt(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access int field '" + fieldName + "'", e);
        }
    }

    private static boolean getBooleanField(Object target, String... possibleNames) {
        for (String name : possibleNames) {
            try {
                Field f = target.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return f.getBoolean(target);
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            } catch (IllegalAccessException e) {
                throw new AssertionError("Unable to access boolean field '" + name + "'", e);
            }
        }
        throw new AssertionError("None of the boolean fields " + String.join("/", possibleNames) + " were found");
    }
}
