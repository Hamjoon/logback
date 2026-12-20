package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_SBTest {

    @Test
    public void testIsLeftPad() {
        // leftPad = true
        // The fourth argument (truncate) is not relevant for this test, so we set it to false.
        FormatInfo leftPadTrue = new FormatInfo(0, Integer.MAX_VALUE, true, false);
        assertTrue("isLeftPad() should return true when leftPad flag is true", leftPadTrue.isLeftPad());

        // leftPad = false
        FormatInfo leftPadFalse = new FormatInfo(0, Integer.MAX_VALUE, false, false);
        assertFalse("isLeftPad() should return false when leftPad flag is false", leftPadFalse.isLeftPad());
    }
}
