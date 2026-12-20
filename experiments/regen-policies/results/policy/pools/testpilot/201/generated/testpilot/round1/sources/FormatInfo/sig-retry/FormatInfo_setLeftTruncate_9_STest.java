package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftTruncate_9_STest {

    @Test
    public void testSetLeftTruncate() {
        // Create a fresh instance – check the actual default value of leftTruncate
        FormatInfo formatInfo = new FormatInfo();

        // The current implementation of FormatInfo initializes leftTruncate to true,
        // so we assert that as the default.
        assertTrue("Default leftTruncate should be true", formatInfo.isLeftTruncate());

        // Set to false and verify
        formatInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting false", formatInfo.isLeftTruncate());

        // Set back to true and verify again
        formatInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting true", formatInfo.isLeftTruncate());
    }
}
