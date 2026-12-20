// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// ch.qos.logback.core.util.OptionHelper
// final public static boolean isNotEmtpy(Object[] array)
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNotEmtpy_19_STest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → false
        assertFalse(OptionHelper.isNotEmtpy(null));

        // empty array should be considered empty → false
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));

        // array with a non‑null element should be considered not empty → true
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { "value" }));

        // array containing only null elements is still not empty because length > 0 → true
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { null }));

        // mixed content array should also be not empty → true
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { null, "a", 42 }));
    }
}
