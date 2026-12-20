package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_SBTest {

    @Test
    public void testIsLeftTruncate() {
        // By default leftTruncate should be false
        FormatInfo defaultInfo = new FormatInfo();
        assertFalse("Default leftTruncate should be false", defaultInfo.isLeftTruncate());

        // After setting to true, isLeftTruncate should return true
        FormatInfo trueInfo = new FormatInfo();
        trueInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting to true", trueInfo.isLeftTruncate());

        // Resetting to false should make isLeftTruncate return false again
        trueInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after resetting to false", trueInfo.isLeftTruncate());
    }
}
