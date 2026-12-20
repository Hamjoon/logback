package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_18_SBTest {

    @Test
    public void testIsNullOrEmpty() {
        // null array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));

        // empty array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));

        // array containing a single null element is NOT empty (length > 0)
        Object[] arrayWithNull = new Object[]{null};
        assertFalse(OptionHelper.isNullOrEmpty(arrayWithNull));

        // a regular non‑empty array should not be considered null or empty
        Object[] nonEmpty = new Object[]{"a", 1, new Object()};
        assertFalse(OptionHelper.isNullOrEmpty(nonEmpty));
    }
}
