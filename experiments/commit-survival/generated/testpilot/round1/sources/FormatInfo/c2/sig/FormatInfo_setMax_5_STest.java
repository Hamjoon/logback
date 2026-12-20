package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMax_5_STest {

    @Test
    public void testSetMax() {
        // Arrange: create a FormatInfo instance with default settings
        FormatInfo formatInfo = new FormatInfo();

        // Act: set the maximum field width to a specific value
        int expectedMax = 25;
        formatInfo.setMax(expectedMax);

        // Assert: the getter should return the value we just set
        assertEquals("setMax should store the provided max value", expectedMax, formatInfo.getMax());
    }
}
