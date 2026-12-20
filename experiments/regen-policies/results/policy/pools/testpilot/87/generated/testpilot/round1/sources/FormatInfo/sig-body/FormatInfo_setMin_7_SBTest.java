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
        // Create a fresh instance
        FormatInfo fi = new FormatInfo();

        // Default min should be 0 (as per Logback's implementation)
        assertEquals("Default min should be 0", 0, fi.getMin());

        // Set a positive minimum width and verify
        fi.setMin(7);
        assertEquals("Min should be set to 7", 7, fi.getMin());

        // Set zero and verify
        fi.setMin(0);
        assertEquals("Min should be set to 0", 0, fi.getMin());

        // Set a larger value and verify
        fi.setMin(123);
        assertEquals("Min should be set to 123", 123, fi.getMin());

        // Verify that setting a negative value does not throw but stores the value
        // (Logback's FormatInfo allows negative values; they are treated as 0 during formatting)
        fi.setMin(-5);
        assertEquals("Min should be set to -5 (internal state)", -5, fi.getMin());
    }
}
