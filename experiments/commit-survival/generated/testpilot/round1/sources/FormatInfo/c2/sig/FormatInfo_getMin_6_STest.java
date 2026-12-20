// Use this package and copy the imports your test needs.
package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_STest {

    @Test
    public void testGetMin() {
        // default constructor should initialise min to 0
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default min should be 0", 0, defaultInfo.getMin());

        // constructor with explicit min and max
        FormatInfo customInfo = new FormatInfo(5, 10);
        assertEquals("Custom min should be 5", 5, customInfo.getMin());

        // negative min values are allowed and should be returned unchanged
        FormatInfo negativeInfo = new FormatInfo(-3, 2);
        assertEquals("Negative min should be -3", -3, negativeInfo.getMin());
    }
}
