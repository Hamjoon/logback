package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_STest {

    @Test
    public void testIsLeftTruncate() {
        // Create a FormatInfo instance with default settings
        FormatInfo formatInfo = new FormatInfo();

        // By default, left truncation should be disabled
        assertFalse("Default left truncate should be false", formatInfo.isLeftTruncate());

        // Enable left truncation and verify the getter reflects the change
        formatInfo.setLeftTruncate(true);
        assertTrue("Left truncate should be true after setting to true", formatInfo.isLeftTruncate());

        // Disable left truncation again and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("Left truncate should be false after setting to false", formatInfo.isLeftTruncate());
    }
}
