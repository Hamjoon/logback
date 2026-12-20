// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// ch.qos.logback.core.util.OptionHelper
// public static boolean isEmpty(String str)
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(OptionHelper.isEmpty(null));

        // empty string should be considered empty
        assertTrue(OptionHelper.isEmpty(""));

        // a string containing only whitespace is NOT empty
        assertFalse(OptionHelper.isEmpty(" "));

        // a regular non‑empty string is NOT empty
        assertFalse(OptionHelper.isEmpty("test"));

        // the literal "null" is just a normal string, not empty
        assertFalse(OptionHelper.isEmpty("null"));
    }
}
