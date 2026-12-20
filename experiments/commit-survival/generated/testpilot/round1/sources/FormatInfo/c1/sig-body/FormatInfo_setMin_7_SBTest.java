package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMin_7_SBTest {

    @Test
    public void testSetMin() {
        // Create a fresh instance
        FormatInfo formatInfo = new FormatInfo();

        // Verify that setting a positive value works
        formatInfo.setMin(5);
        assertEquals("Min should be set to 5", 5, formatInfo.getMin());

        // Verify that setting zero works
        formatInfo.setMin(0);
        assertEquals("Min should be set to 0", 0, formatInfo.getMin());

        // Verify that setting a negative value works (no validation in setter)
        formatInfo.setMin(-3);
        assertEquals("Min should be set to -3", -3, formatInfo.getMin());
    }
}
