package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_19_STest {

    @Test
    public void testIsNullOrEmpty() {
        // null array should be considered null or empty
        Object[] nullArray = null;
        assertTrue("null array must be reported as null or empty", OptionHelper.isNullOrEmpty(nullArray));

        // empty array should be considered null or empty
        Object[] emptyArray = new Object[0];
        assertTrue("empty array must be reported as null or empty", OptionHelper.isNullOrEmpty(emptyArray));

        // array with a single non‑null element should NOT be considered null or empty
        Object[] singleElement = new Object[] { "value" };
        assertFalse("array with one non‑null element must not be reported as null or empty",
                OptionHelper.isNullOrEmpty(singleElement));

        // array with a single null element should also NOT be considered null or empty
        Object[] singleNull = new Object[] { null };
        assertFalse("array containing a null element is not empty; should return false",
                OptionHelper.isNullOrEmpty(singleNull));

        // larger array with mixed null / non‑null values should also return false
        Object[] mixed = new Object[] { null, "a", null };
        assertFalse("non‑empty array with mixed values must not be reported as null or empty",
                OptionHelper.isNullOrEmpty(mixed));
    }
}
