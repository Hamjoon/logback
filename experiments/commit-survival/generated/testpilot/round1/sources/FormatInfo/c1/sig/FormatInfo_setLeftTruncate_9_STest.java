package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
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
    }
}
