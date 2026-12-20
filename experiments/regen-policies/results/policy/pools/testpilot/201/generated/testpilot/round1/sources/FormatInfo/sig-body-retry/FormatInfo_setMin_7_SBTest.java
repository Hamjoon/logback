package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMin_7_SBTest {

    @Test
    public void testSetMin() {
        // Create a fresh instance and verify the default minimum is Integer.MIN_VALUE
        FormatInfo formatInfo = new FormatInfo();
        assertEquals("Default min should be Integer.MIN_VALUE",
                Integer.MIN_VALUE, formatInfo.getMin());

        // Set a positive minimum and verify
        formatInfo.setMin(7);
        assertEquals("Min should be updated to 7", 7, formatInfo.getMin());

        // Set the minimum to zero and verify
        formatInfo.setMin(0);
        assertEquals("Min should be updated to 0", 0, formatInfo.getMin());

        // Set a negative value (the setter should store it)
        formatInfo.setMin(-4);
        assertEquals("Min should be updated to -4", -4, formatInfo.getMin());
    }
}
