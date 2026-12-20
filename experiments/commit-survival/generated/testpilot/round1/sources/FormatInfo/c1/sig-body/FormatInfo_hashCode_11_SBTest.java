package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Create a FormatInfo instance with known field values
        FormatInfo fi1 = new FormatInfo(1, 2, true, false);

        // Manually compute the expected hash code using the same algorithm as in FormatInfo
        int expected = 1;                 // min
        expected = 31 * expected + 2;     // max
        expected = 31 * expected + (true ? 1 : 0);   // leftPad
        expected = 31 * expected + (false ? 1 : 0);  // leftTruncate

        // Verify that the actual hashCode matches the expected value
        assertEquals("Hash code should match the manually computed value", expected, fi1.hashCode());

        // Verify that two equal objects produce the same hash code
        FormatInfo fi2 = new FormatInfo(1, 2, true, false);
        assertEquals("Equal objects must have identical hash codes", fi1.hashCode(), fi2.hashCode());

        // Verify that a different configuration yields a different hash code (highly likely)
        FormatInfo fi3 = new FormatInfo(3, 4, false, true);
        assertNotEquals("Different objects should usually have different hash codes", fi1.hashCode(), fi3.hashCode());
    }
}
