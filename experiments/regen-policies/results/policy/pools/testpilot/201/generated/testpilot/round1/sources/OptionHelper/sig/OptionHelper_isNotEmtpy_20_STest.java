package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNotEmtpy_20_STest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → false
        assertFalse("null array should return false", OptionHelper.isNotEmtpy((Object[]) null));

        // empty array should be considered empty → false
        assertFalse("empty array should return false", OptionHelper.isNotEmtpy(new Object[0]));

        // array with a single non‑null element → true
        assertTrue("non‑empty array should return true", OptionHelper.isNotEmtpy(new Object[] {"value"}));

        // array with multiple elements, including nulls, is still non‑empty → true
        assertTrue("array containing nulls but having length > 0 should return true",
                OptionHelper.isNotEmtpy(new Object[] {null, "another"}));
    }
}
