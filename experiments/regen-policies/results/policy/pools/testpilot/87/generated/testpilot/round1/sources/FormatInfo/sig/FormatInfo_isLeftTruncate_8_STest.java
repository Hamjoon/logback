package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_STest {

    @Test
    public void testIsLeftTruncate() {
        // By default a newly created FormatInfo should not left‑truncate
        FormatInfo formatInfo = new FormatInfo();
        assertFalse("Default left truncate should be false", formatInfo.isLeftTruncate());

        // Enable left truncation and verify the flag is set
        formatInfo.setLeftTruncate(true);
        assertTrue("Left truncate should be true after setting it to true", formatInfo.isLeftTruncate());

        // Disable left truncation again and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("Left truncate should be false after setting it back to false", formatInfo.isLeftTruncate());
    }
}
