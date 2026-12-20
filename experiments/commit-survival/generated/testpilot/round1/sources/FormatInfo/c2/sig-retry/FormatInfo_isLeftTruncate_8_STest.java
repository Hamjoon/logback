package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_STest {

    @Test
    public void testIsLeftTruncate() {
        // Create a FormatInfo instance with default settings
        FormatInfo formatInfo = new FormatInfo();

        // By default, left truncation is enabled in the current Logback implementation
        assertTrue("Default left truncate should be true", formatInfo.isLeftTruncate());

        // Disable left truncation and verify the getter reflects the change
        formatInfo.setLeftTruncate(false);
        assertFalse("Left truncate should be false after setting to false", formatInfo.isLeftTruncate());

        // Enable left truncation again and verify
        formatInfo.setLeftTruncate(true);
        assertTrue("Left truncate should be true after setting to true", formatInfo.isLeftTruncate());
    }
}
