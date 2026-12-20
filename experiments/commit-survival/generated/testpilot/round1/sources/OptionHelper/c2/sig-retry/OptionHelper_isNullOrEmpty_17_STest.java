package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_STest {

    @Test
    public void testIsNullOrEmpty() {
        // Null should be considered null or empty – cast to String to avoid overload ambiguity
        assertTrue("null should be null or empty", OptionHelper.isNullOrEmpty((String) null));

        // Empty string should be considered null or empty
        assertTrue("empty string should be null or empty", OptionHelper.isNullOrEmpty(""));

        // Non‑empty strings should not be considered null or empty
        assertFalse("non‑empty string should not be null or empty", OptionHelper.isNullOrEmpty("test"));
        assertFalse("string with whitespace should not be null or empty", OptionHelper.isNullOrEmpty(" "));
        assertFalse("string with multiple characters should not be null or empty", OptionHelper.isNullOrEmpty("  abc  "));
    }
}
