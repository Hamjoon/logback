package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_STest {

    @Test
    public void testGetMin() {
        // 1. Default instance should have a minimum of Integer.MIN_VALUE
        // (this is the actual default value used by FormatInfo)
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default min should be Integer.MIN_VALUE",
                Integer.MIN_VALUE, defaultInfo.getMin());

        // 2. Constructor‑provided minimum should be returned unchanged
        int expectedMin = 7;
        FormatInfo ctorInfo = new FormatInfo(expectedMin, 15);
        assertEquals("Constructor min should be returned", expectedMin, ctorInfo.getMin());

        // 3. After using the setter, getMin should reflect the new value
        FormatInfo setterInfo = new FormatInfo();
        setterInfo.setMin(3);
        assertEquals("Setter min should be returned", 3, setterInfo.getMin());
    }
}
