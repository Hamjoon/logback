package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_STest {

    @Test
    public void testIsLeftTruncate() {
        // By default a newly created FormatInfo left‑truncates (as defined by the implementation)
        FormatInfo formatInfo = new FormatInfo();
        assertTrue("Default left truncate should be true", formatInfo.isLeftTruncate());

        // Enable left truncation and verify the flag is set
        formatInfo.setLeftTruncate(true);
        assertTrue("Left truncate should be true after setting it to true", formatInfo.isLeftTruncate());

        // Disable left truncation again and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("Left truncate should be false after setting it back to false", formatInfo.isLeftTruncate());
    }
}
