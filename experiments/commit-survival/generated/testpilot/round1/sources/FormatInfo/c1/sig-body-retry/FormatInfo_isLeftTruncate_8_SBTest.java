package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_SBTest {

    @Test
    public void testIsLeftTruncate() {
        // Create a new FormatInfo instance – we only care about the setter/getter behavior,
        // not about the default value (which may differ between Logback versions).
        FormatInfo formatInfo = new FormatInfo();

        // Enable left truncation and verify the getter reflects the change
        formatInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting it to true", formatInfo.isLeftTruncate());

        // Disable left truncation again and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting it back to false", formatInfo.isLeftTruncate());
    }
}
