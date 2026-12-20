package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_toString_12_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a FormatInfo with non‑default values
        int min = 5;
        int max = 10;
        boolean leftPad = true;
        boolean leftTruncate = false;
        FormatInfo fi = new FormatInfo(min, max, leftPad, leftTruncate);

        // Act: obtain the string representation
        String result = fi.toString();

        // Assert: the format must match the expected pattern
        String expected = "FormatInfo(" + min + ", " + max + ", " + leftPad + ", " + leftTruncate + ")";
        assertEquals("FormatInfo.toString() should return the correct representation", expected, result);
    }
}
