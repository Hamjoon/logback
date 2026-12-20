package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_setMin_7_SBTest {

    @Test
    public void testSetMin() {
        // Create a new FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // Verify the default minimum (the default constructor sets it to 0)
        assertEquals(0, formatInfo.getMin());

        // Set a positive minimum and verify it is stored correctly
        formatInfo.setMin(10);
        assertEquals(10, formatInfo.getMin());

        // Set the minimum to zero and verify
        formatInfo.setMin(0);
        assertEquals(0, formatInfo.getMin());

        // Set a negative minimum and verify (setMin does not enforce a range)
        formatInfo.setMin(-5);
        assertEquals(-5, formatInfo.getMin());
    }
}
