package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMax_5_SBTest {

    @Test
    public void testSetMax() {
        // Verify the default max value
        FormatInfo formatInfo = new FormatInfo();
        assertEquals(Integer.MAX_VALUE, formatInfo.getMax());

        // Set a positive max and verify
        formatInfo.setMax(10);
        assertEquals(10, formatInfo.getMax());

        // Set zero and verify
        formatInfo.setMax(0);
        assertEquals(0, formatInfo.getMax());

        // Set a negative value and verify (no validation in setter)
        formatInfo.setMax(-5);
        assertEquals(-5, formatInfo.getMax());
    }
}
