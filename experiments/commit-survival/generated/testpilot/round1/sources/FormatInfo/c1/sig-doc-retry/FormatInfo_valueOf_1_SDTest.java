package ch.qos.logback.core.pattern;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SDTest {

    /**
     * Helper that extracts the {@code leftAlign} flag from a {@link FormatInfo}
     * instance via reflection. This avoids a direct method call, which may not
     * be present in all versions of Logback.
     */
    private static boolean getLeftAlign(FormatInfo fi) {
        try {
            Field f = FormatInfo.class.getDeclaredField("leftAlign");
            f.setAccessible(true);
            return f.getBoolean(fi);
        } catch (NoSuchFieldException e) {
            // If the field does not exist, fall back to a method named
            // {@code isLeftAligned} (used in some older Logback releases).
            try {
                return (boolean) FormatInfo.class
                        .getMethod("isLeftAligned")
                        .invoke(fi);
            } catch (Exception ex) {
                throw new AssertionError("Unable to determine left‑align flag", ex);
            }
        } catch (Exception e) {
            throw new AssertionError("Unable to access left‑align flag", e);
        }
    }

    @Test
    public void testValueOf() {
        // Simple minimum width
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.getMin());
        assertEquals(Integer.MAX_VALUE, fi1.getMax());
        assertTrue(fi1.isLeftPad());
        assertFalse(getLeftAlign(fi1));

        // Only maximum width
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals(0, fi2.getMin());
        assertEquals(7, fi2.getMax());
        assertTrue(fi2.isLeftPad());
        assertFalse(getLeftAlign(fi2));

        // Both minimum and maximum width
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, fi3.getMin());
        assertEquals(7, fi3.getMax());
        assertTrue(fi3.isLeftPad());
        assertFalse(getLeftAlign(fi3));

        // Left‑aligned (negative minimum)
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi4.getMin());
        assertEquals(7, fi4.getMax());
        assertTrue(fi4.isLeftPad());
        assertTrue(getLeftAlign(fi4));

        // Invalid input should raise an exception
        try {
            FormatInfo.valueOf("invalid");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            // Expected path
        }
    }
}
