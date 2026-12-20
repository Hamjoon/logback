package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_STest {

    @Test
    public void testSetLeftPad() {
        // Create a new FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // The default value of leftPad in Logback's FormatInfo is true.
        // Verify the default state.
        assertTrue("Default leftPad should be true", formatInfo.isLeftPad());

        // Change leftPad to false and verify.
        formatInfo.setLeftPad(false);
        assertFalse("leftPad should be false after setLeftPad(false)", formatInfo.isLeftPad());

        // Change leftPad back to true and verify.
        formatInfo.setLeftPad(true);
        assertTrue("leftPad should be true after setLeftPad(true)", formatInfo.isLeftPad());
    }
}
