package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_18_STest {

    @Test
    public void testIsNullOrEmpty() {
        // null array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty((Object[]) null));

        // empty array should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(new Object[0]));

        // array with a non‑null element should NOT be considered null or empty
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { "value" }));

        // array containing a null element is still a non‑empty array
        assertFalse(OptionHelper.isNullOrEmpty(new Object[] { null }));
    }
}
