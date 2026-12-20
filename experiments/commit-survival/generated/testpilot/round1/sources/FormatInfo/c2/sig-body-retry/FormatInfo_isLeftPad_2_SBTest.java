package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_SBTest {

    @Test
    public void testIsLeftPad() {
        // leftPad = true (rightAlign = false)
        FormatInfo leftPadded = new FormatInfo(0, Integer.MAX_VALUE, true, false);
        assertTrue("isLeftPad() should return true when leftPad flag is true", leftPadded.isLeftPad());

        // leftPad = false (rightAlign = false)
        FormatInfo rightPadded = new FormatInfo(0, Integer.MAX_VALUE, false, false);
        assertFalse("isLeftPad() should return false when leftPad flag is false", rightPadded.isLeftPad());
    }
}
