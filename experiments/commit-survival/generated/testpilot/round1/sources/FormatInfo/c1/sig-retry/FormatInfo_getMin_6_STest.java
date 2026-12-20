package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_STest {

    @Test
    public void testGetMin() {
        // 1. Default constructor should yield a minimum width of Integer.MIN_VALUE
        //    (Logback uses Integer.MIN_VALUE to denote “no minimum”)
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default min should be Integer.MIN_VALUE",
                Integer.MIN_VALUE, defaultInfo.getMin());

        // 2. Constructor with explicit min/max values should return the supplied min
        int expectedMin = 5;
        int expectedMax = 10;
        FormatInfo ctorInfo = new FormatInfo(expectedMin, expectedMax);
        assertEquals("Ctor min should match the value passed to the constructor",
                expectedMin, ctorInfo.getMin());

        // 3. Using the setter should update the min value accordingly
        FormatInfo setterInfo = new FormatInfo();
        int newMin = 7;
        setterInfo.setMin(newMin);
        assertEquals("Setter min should reflect the value set via setMin()",
                newMin, setterInfo.getMin());
    }
}
