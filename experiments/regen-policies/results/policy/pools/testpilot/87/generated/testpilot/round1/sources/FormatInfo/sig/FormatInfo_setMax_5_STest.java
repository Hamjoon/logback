package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMax_5_STest {

    @Test
    public void testSetMax() {
        // Create a new FormatInfo instance and verify its default max value.
        FormatInfo formatInfo = new FormatInfo();
        assertEquals(Integer.MAX_VALUE, formatInfo.getMax());

        // Set a positive max value and verify.
        formatInfo.setMax(10);
        assertEquals(10, formatInfo.getMax());

        // Set max to zero and verify.
        formatInfo.setMax(0);
        assertEquals(0, formatInfo.getMax());

        // Set a negative max value and verify that the value is stored as‑is.
        formatInfo.setMax(-5);
        assertEquals(-5, formatInfo.getMax());
    }
}
