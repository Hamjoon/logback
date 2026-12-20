package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftTruncate_9_STest {

    @Test
    public void testSetLeftTruncate() {
        // Create a fresh FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // By default leftTruncate should be false
        assertFalse("Default leftTruncate should be false", formatInfo.isLeftTruncate());

        // Set leftTruncate to true and verify
        formatInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting to true", formatInfo.isLeftTruncate());

        // Set leftTruncate back to false and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting to false", formatInfo.isLeftTruncate());

        // Ensure that other properties remain at their defaults (no side‑effects)
        // The fields minLength and maxLength are package‑private, so they are directly accessible here.
        assertEquals("Default minLength should be 0", 0, formatInfo.minLength);
        assertEquals("Default maxLength should be 0", 0, formatInfo.maxLength);
        assertFalse("Default leftPad should be false", formatInfo.isLeftPad());
    }
}
