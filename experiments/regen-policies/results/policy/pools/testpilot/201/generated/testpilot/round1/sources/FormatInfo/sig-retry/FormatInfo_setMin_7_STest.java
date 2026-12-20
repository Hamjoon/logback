package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link FormatInfo#setMin(int)}.
 */
public class FormatInfo_setMin_7_STest {

    @Test
    public void testSetMin() {
        // Arrange: create a fresh FormatInfo instance and verify its defaults
        FormatInfo fi = new FormatInfo();
        assertEquals("Default min should be 0", 0, fi.getMin());
        int defaultMax = fi.getMax();

        // Act: set a new minimum width
        int newMin = 7;
        fi.setMin(newMin);

        // Assert: the min field is updated, max remains unchanged
        assertEquals("Min should be updated to the value passed to setMin", newMin, fi.getMin());
        assertEquals("Max should remain unchanged after setMin", defaultMax, fi.getMax());
    }
}
