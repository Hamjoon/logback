package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftTruncate_9_STest {

    @Test
    public void testSetLeftTruncate() {
        // Create a fresh instance – leftTruncate should be false by default
        FormatInfo formatInfo = new FormatInfo();
        assertFalse("Default leftTruncate should be false", formatInfo.isLeftTruncate());

        // Set to true and verify
        formatInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting true", formatInfo.isLeftTruncate());

        // Set back to false and verify again
        formatInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting false", formatInfo.isLeftTruncate());
    }
}
