package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_SBTest {

    @Test
    public void testIsLeftTruncate() {
        // Create a new FormatInfo instance – by default leftTruncate should be false
        FormatInfo formatInfo = new FormatInfo();
        assertFalse("Default leftTruncate should be false", formatInfo.isLeftTruncate());

        // Enable left truncation and verify the getter reflects the change
        formatInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting it to true", formatInfo.isLeftTruncate());

        // Disable left truncation again and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting it back to false", formatInfo.isLeftTruncate());
    }
}
