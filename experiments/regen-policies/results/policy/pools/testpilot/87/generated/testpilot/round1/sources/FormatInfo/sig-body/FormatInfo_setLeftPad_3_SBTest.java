package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_SBTest {

    @Test
    public void testSetLeftPad() {
        // Create a new FormatInfo instance with default settings
        FormatInfo formatInfo = new FormatInfo();

        // Verify the default left‑pad flag (Logback defaults to true)
        assertTrue("Default leftPad should be true", formatInfo.isLeftPad());

        // Set leftPad to false and verify the change
        formatInfo.setLeftPad(false);
        assertFalse("leftPad should be false after setLeftPad(false)", formatInfo.isLeftPad());

        // Set leftPad back to true and verify again
        formatInfo.setLeftPad(true);
        assertTrue("leftPad should be true after setLeftPad(true)", formatInfo.isLeftPad());
    }
}
