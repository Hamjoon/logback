package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_SBTest {

    @Test
    public void testSetLeftPad() {
        // Create a fresh FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // By default leftPad should be false
        assertFalse("Default leftPad should be false", formatInfo.isLeftPad());

        // Set leftPad to true and verify
        formatInfo.setLeftPad(true);
        assertTrue("leftPad should be true after setLeftPad(true)", formatInfo.isLeftPad());

        // Set leftPad back to false and verify
        formatInfo.setLeftPad(false);
        assertFalse("leftPad should be false after setLeftPad(false)", formatInfo.isLeftPad());

        // Ensure that changing leftPad does not affect min and max values
        formatInfo.setMin(5);
        formatInfo.setMax(10);
        formatInfo.setLeftPad(true);
        assertEquals("Min value should remain unchanged", 5, formatInfo.getMin());
        assertEquals("Max value should remain unchanged", 10, formatInfo.getMax());
    }
}
