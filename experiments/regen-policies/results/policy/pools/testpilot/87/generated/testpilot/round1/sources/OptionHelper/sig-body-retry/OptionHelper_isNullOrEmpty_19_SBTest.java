package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_19_SBTest {

    @Test
    public void testIsNullOrEmpty() {
        // null array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));

        // empty array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));

        // array containing a single null element is NOT empty (length > 0)
        Object[] singleNull = new Object[] { null };
        assertFalse(OptionHelper.isNullOrEmpty(singleNull));

        // array with non‑null elements is also NOT empty
        Object[] mixed = new Object[] { "text", 42, new Object() };
        assertFalse(OptionHelper.isNullOrEmpty(mixed));
    }
}
