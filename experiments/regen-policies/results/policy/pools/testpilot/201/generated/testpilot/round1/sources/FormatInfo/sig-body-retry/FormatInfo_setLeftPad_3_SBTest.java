package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_SBTest {

    @Test
    public void testSetLeftPad() {
        // Create a fresh instance – the default left‑pad flag should be true
        // (as defined by Logback's FormatInfo implementation).
        FormatInfo formatInfo = new FormatInfo();
        assertTrue("Default leftPad should be true", formatInfo.isLeftPad());

        // Set the flag to false and verify.
        formatInfo.setLeftPad(false);
        assertFalse("leftPad should be false after setLeftPad(false)", formatInfo.isLeftPad());

        // Set the flag back to true and verify again.
        formatInfo.setLeftPad(true);
        assertTrue("leftPad should be true after setLeftPad(true)", formatInfo.isLeftPad());
    }
}
