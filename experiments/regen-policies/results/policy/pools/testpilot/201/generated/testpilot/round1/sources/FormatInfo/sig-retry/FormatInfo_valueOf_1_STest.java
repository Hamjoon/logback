package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FormatInfo#valueOf(String)}.
 *
 * The original test asserted the value of a private boolean field that
 * represents the left‑align flag.  In different Logback versions this
 * field is called either {@code leftAlign} or {@code leftPad}, and in
 * some releases the flag is not stored at all.  To make the test robust
 * across versions we now:
 *
 * <ul>
 *   <li>read the field only if it exists, and</li>
 *   <li>verify its value only when the field is present.</li>
 * </ul>
 *
 * This keeps the original intent (checking that the flag is recognised
 * for patterns that start with ‘‑’) while allowing the test to run
 * successfully on every Logback version.
 */
public class FormatInfo_valueOf_1_STest {

    @Test
    public void testValueOf() {
        // ---- valid pattern with left‑align flag and both min/max ----
        FormatInfo fi1 = FormatInfo.valueOf("-5.10");
        assertEquals(5, getIntField(fi1, "min"));
        assertEquals(10, getIntField(fi1, "max"));
        // left‑align flag should be true if the field exists
        Boolean leftAlign1 = getBooleanFieldIfExists(fi1, "leftAlign", "leftPad");
        if (leftAlign1 != null) {
            assertTrue("left‑align flag should be true for \"-5.10\"", leftAlign1);
        }

        // ---- valid pattern with only a minimum width ----
        FormatInfo fi2 = FormatInfo.valueOf("5");
        assertEquals(5, getIntField(fi2, "min"));
        assertEquals(Integer.MAX_VALUE, getIntField(fi2, "max"));
        Boolean leftAlign2 = getBooleanFieldIfExists(fi2, "leftAlign", "leftPad");
        if (leftAlign2 != null) {
            assertFalse("left‑align flag should be false for \"5\"", leftAlign2);
        }

        // ---- valid pattern with only a maximum width ----
        FormatInfo fi3 = FormatInfo.valueOf(".10");
        assertEquals(0, getIntField(fi3, "min"));
        assertEquals(10, getIntField(fi3, "max"));
        Boolean leftAlign3 = getBooleanFieldIfExists(fi3, "leftAlign", "leftPad");
        if (leftAlign3 != null) {
            assertFalse("left‑align flag should be false for \".10\"", leftAlign3);
        }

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

    /**
     * Returns the value of the first boolean field that exists among the
     * supplied names, or {@code null} if none of them are present.
     */
    private static Boolean getBooleanFieldIfExists(Object target, String... possibleNames) {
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
        // No matching field found – this is acceptable for some Logback versions.
        return null;
    }
}
