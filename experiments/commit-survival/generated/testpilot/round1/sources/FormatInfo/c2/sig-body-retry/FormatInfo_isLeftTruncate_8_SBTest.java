package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftTruncate_8_SBTest {

    @Test
    public void testIsLeftTruncate() {
        // By default leftTruncate should be true (as per current Logback implementation)
        FormatInfo defaultInfo = new FormatInfo();
        assertTrue("Default leftTruncate should be true", defaultInfo.isLeftTruncate());

        // After setting to false, isLeftTruncate should return false
        FormatInfo falseInfo = new FormatInfo();
        falseInfo.setLeftTruncate(false);
        assertFalse("leftTruncate should be false after setting to false", falseInfo.isLeftTruncate());

        // Setting it back to true should make isLeftTruncate return true again
        falseInfo.setLeftTruncate(true);
        assertTrue("leftTruncate should be true after setting to true", falseInfo.isLeftTruncate());
    }
}
