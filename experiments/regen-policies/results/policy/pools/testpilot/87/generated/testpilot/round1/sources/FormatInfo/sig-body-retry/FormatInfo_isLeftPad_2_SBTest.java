package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_SBTest {

    @Test
    public void testIsLeftPad() {
        // Default constructor should leave leftPad as false
        FormatInfo defaultInfo = new FormatInfo();
        assertFalse("Default leftPad should be false", defaultInfo.isLeftPad());

        // Constructor with leftPad = true (truncate flag set to false)
        FormatInfo leftPadInfo = new FormatInfo(0, Integer.MAX_VALUE, true, false);
        assertTrue("leftPad set via constructor to true should be true", leftPadInfo.isLeftPad());

        // Constructor with leftPad = false (truncate flag set to false)
        FormatInfo rightPadInfo = new FormatInfo(0, Integer.MAX_VALUE, false, false);
        assertFalse("leftPad set via constructor to false should be false", rightPadInfo.isLeftPad());

        // Using the setter to change the flag
        FormatInfo setterInfo = new FormatInfo();
        setterInfo.setLeftPad(true);
        assertTrue("leftPad set via setter to true should be true", setterInfo.isLeftPad());

        setterInfo.setLeftPad(false);
        assertFalse("leftPad set via setter to false should be false", setterInfo.isLeftPad());
    }
}
