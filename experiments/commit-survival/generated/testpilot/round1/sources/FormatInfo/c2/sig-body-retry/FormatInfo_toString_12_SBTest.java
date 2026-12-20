package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_toString_12_SBTest {

    @Test
    public void testToString() {
        // Test a typical non‑default configuration
        FormatInfo fi = new FormatInfo(5, 10, true, false);
        assertEquals("FormatInfo(5, 10, true, false)", fi.toString());

        // Test the default constructor values
        FormatInfo defaultFi = new FormatInfo();
        assertEquals("FormatInfo(-2147483648, 2147483647, true, true)", defaultFi.toString());
    }
}
