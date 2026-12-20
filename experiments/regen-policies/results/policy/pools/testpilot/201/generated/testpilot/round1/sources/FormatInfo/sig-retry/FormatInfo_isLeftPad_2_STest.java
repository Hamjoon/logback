package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_isLeftPad_2_STest {

    @Test
    public void testIsLeftPad() {
        // Default constructor should initialise leftPad to false
        FormatInfo defaultInfo = new FormatInfo();
        assertFalse("Default leftPad should be false", defaultInfo.isLeftPad());

        // Explicitly set leftPad to true (four‑argument constructor, last argument can be false)
        FormatInfo leftPadInfo = new FormatInfo(0, Integer.MAX_VALUE, true, false);
        assertTrue("LeftPad set to true should be true", leftPadInfo.isLeftPad());

        // Explicitly set leftPad to false (four‑argument constructor, last argument can be false)
        FormatInfo rightPadInfo = new FormatInfo(0, Integer.MAX_VALUE, false, false);
        assertFalse("LeftPad set to false should be false", rightPadInfo.isLeftPad());
    }
}
