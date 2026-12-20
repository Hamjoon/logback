package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_STest {

    @Test
    public void testIsLeftPad() {
        // Instance with leftPad set to true
        FormatInfo leftPadTrue = new FormatInfo(1, 5, true);
        assertTrue("isLeftPad() should return true when leftPad is true", leftPadTrue.isLeftPad());

        // Instance with leftPad set to false
        FormatInfo leftPadFalse = new FormatInfo(1, 5, false);
        assertFalse("isLeftPad() should return false when leftPad is false", leftPadFalse.isLeftPad());
    }
}
