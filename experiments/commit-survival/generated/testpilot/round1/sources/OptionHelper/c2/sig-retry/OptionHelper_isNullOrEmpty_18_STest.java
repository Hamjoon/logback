package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_18_STest {

    @Test
    public void testIsNullOrEmpty() {
        // null array should be considered null or empty (cast to Object[] to avoid ambiguity)
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));

        // empty array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));

        // array with a single null element is NOT empty
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{null}));

        // non‑empty array with actual values is NOT empty
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{"a", "b"}));
    }
}
