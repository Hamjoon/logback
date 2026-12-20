package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_19_SBTest {

    @Test
    public void testIsNullOrEmpty() {
        // null array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(null));

        // empty array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));

        // array with a single non‑null element should NOT be considered null or empty
        assertFalse(OptionHelper.isNullOrEmpty(new Object[]{new Object()}));

        // array with multiple elements should also NOT be considered null or empty
        assertFalse(OptionHelper.isNullOrEmpty(new String[]{"a", "b"}));
    }
}
