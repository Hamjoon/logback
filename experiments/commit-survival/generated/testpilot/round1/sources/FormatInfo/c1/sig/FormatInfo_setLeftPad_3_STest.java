package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_STest {

    @Test
    public void testSetLeftPad() {
        // Create a new FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // Set leftPad to true and verify the state
        formatInfo.setLeftPad(true);
        assertTrue("LeftPad should be true after setting true", formatInfo.isLeftPad());

        // Set leftPad to false and verify the state
        formatInfo.setLeftPad(false);
        assertFalse("LeftPad should be false after setting false", formatInfo.isLeftPad());
    }
}
