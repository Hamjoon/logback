package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMin_7_STest {

    @Test
    public void testSetMin() {
        // Create a fresh FormatInfo instance; its default minimum width is Integer.MIN_VALUE.
        FormatInfo formatInfo = new FormatInfo();
        assertEquals("Default min should be Integer.MIN_VALUE",
                Integer.MIN_VALUE, formatInfo.getMin());

        // Set a new minimum width and verify that the getter reflects the change.
        int expectedMin = 7;
        formatInfo.setMin(expectedMin);
        assertEquals("setMin should update the min field", expectedMin, formatInfo.getMin());
    }
}
