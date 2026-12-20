package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FormatInfo#valueOf(String)}.
 */
public class FormatInfo_valueOf_1_SDTest {

    @Test
    public void testValueOf() throws Exception {
        // "5"  -> min=5, max=Integer.MAX_VALUE, leftAlign=false
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, getIntField(fi1, "min"));
        assertEquals(Integer.MAX_VALUE, getIntField(fi1, "max"));
        assertFalse(getBooleanField(fi1, "leftAlign"));

        // ".7" -> min=0, max=7, leftAlign=false
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals(0, getIntField(fi2, "min"));
        assertEquals(7, getIntField(fi2, "max"));
        assertFalse(getBooleanField(fi2, "leftAlign"));

        // "5.7" -> min=5, max=7, leftAlign=false
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, getIntField(fi3, "min"));
        assertEquals(7, getIntField(fi3, "max"));
        assertFalse(getBooleanField(fi3, "leftAlign"));

        // "-5.7" -> min=5, max=7, leftAlign=true (the leading '-' indicates left‑alignment)
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, getIntField(fi4, "min"));
        assertEquals(7, getIntField(fi4, "max"));
        assertTrue(getBooleanField(fi4, "leftAlign"));

        // Invalid input should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("invalid");
            fail("Expected IllegalArgumentException for input \"invalid\"");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }

    // -------------------------------------------------------------------------
    // Helper methods to read private fields via reflection
    // -------------------------------------------------------------------------

    private static int getIntField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(obj);
    }

    private static boolean getBooleanField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(obj);
    }
}
