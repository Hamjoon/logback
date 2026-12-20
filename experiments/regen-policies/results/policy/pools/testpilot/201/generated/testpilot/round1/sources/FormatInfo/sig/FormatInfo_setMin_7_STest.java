package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        boolean defaultLeftAlign = fi.isLeftAlign();

        // Act: set a new minimum width
        int newMin = 7;
        fi.setMin(newMin);

        // Assert: the min field is updated, other fields remain unchanged
        assertEquals("Min should be updated to the value passed to setMin", newMin, fi.getMin());
        assertEquals("Max should remain unchanged after setMin", defaultMax, fi.getMax());
        assertEquals("LeftAlign flag should remain unchanged after setMin", defaultLeftAlign, fi.isLeftAlign());
    }
}
