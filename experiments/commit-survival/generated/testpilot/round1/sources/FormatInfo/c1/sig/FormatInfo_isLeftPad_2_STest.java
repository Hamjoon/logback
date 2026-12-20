package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_STest {

    @Test
    public void testIsLeftPad() {
        // Case 1: leftPad set to true
        FormatInfo infoTrue = new FormatInfo();
        infoTrue.setLeftPad(true);
        assertTrue("isLeftPad() should return true when leftPad is set to true", infoTrue.isLeftPad());

        // Case 2: leftPad set to false
        FormatInfo infoFalse = new FormatInfo();
        infoFalse.setLeftPad(false);
        assertFalse("isLeftPad() should return false when leftPad is set to false", infoFalse.isLeftPad());
    }
}
