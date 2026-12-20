package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_setMax_5_SBTest {

    @Test
    public void testSetMax() {
        // Create a FormatInfo instance with its default configuration.
        FormatInfo formatInfo = new FormatInfo();

        // Verify the default max value (Logback uses Integer.MAX_VALUE as the default).
        assertEquals(Integer.MAX_VALUE, formatInfo.getMax());

        // Set a positive max value and verify it is stored correctly.
        formatInfo.setMax(42);
        assertEquals(42, formatInfo.getMax());

        // Change to zero and verify.
        formatInfo.setMax(0);
        assertEquals(0, formatInfo.getMax());

        // Set a negative value; the setter does not enforce constraints,
        // so the value should be stored as‑is.
        formatInfo.setMax(-7);
        assertEquals(-7, formatInfo.getMax());

        // Ensure that modifying max does not inadvertently change the min value.
        int originalMin = formatInfo.getMin();
        formatInfo.setMax(15);
        assertEquals(originalMin, formatInfo.getMin());
    }
}
