package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_STest {

    @Test
    public void testGetMin() {
        // default constructor should initialise min to Integer.MIN_VALUE as per implementation
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default min should be Integer.MIN_VALUE", Integer.MIN_VALUE, defaultInfo.getMin());

        // constructor with explicit min and max
        FormatInfo customInfo = new FormatInfo(5, 10);
        assertEquals("Custom min should be 5", 5, customInfo.getMin());

        // negative min values are allowed and should be returned unchanged
        FormatInfo negativeInfo = new FormatInfo(-3, 2);
        assertEquals("Negative min should be -3", -3, negativeInfo.getMin());
    }
}
