package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftTruncate_9_SBTest {

    @Test
    public void testSetLeftTruncate() {
        // Create a fresh FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // By default leftTruncate should be true (as per current implementation)
        assertTrue("Default leftTruncate should be true", formatInfo.isLeftTruncate());

        // Set leftTruncate to false and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting false", formatInfo.isLeftTruncate());

        // Set leftTruncate back to true and verify
        formatInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting true", formatInfo.isLeftTruncate());

        // Ensure that other formatting properties remain unchanged
        assertEquals("Default min should be 0", 0, formatInfo.getMin());
        assertEquals("Default max should be Integer.MAX_VALUE", Integer.MAX_VALUE, formatInfo.getMax());
    }
}
