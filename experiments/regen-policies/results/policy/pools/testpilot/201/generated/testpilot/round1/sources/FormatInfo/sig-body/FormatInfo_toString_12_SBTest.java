package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_toString_12_SBTest {

    @Test
    public void testToString() {
        // Test a typical combination of values
        FormatInfo fi = new FormatInfo(1, 2, true, false);
        assertEquals("FormatInfo(1, 2, true, false)", fi.toString());

        // Test edge values (zero, max int, and different boolean flags)
        FormatInfo fiEdge = new FormatInfo(0, Integer.MAX_VALUE, false, true);
        assertEquals("FormatInfo(0, " + Integer.MAX_VALUE + ", false, true)", fiEdge.toString());
    }
}
