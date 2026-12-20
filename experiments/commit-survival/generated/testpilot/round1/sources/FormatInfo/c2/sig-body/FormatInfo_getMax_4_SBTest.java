package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMax_4_SBTest {

    @Test
    public void testGetMax() {
        // Arrange: create a FormatInfo with a known max value
        int expectedMax = 15;
        FormatInfo formatInfo = new FormatInfo(0, expectedMax);

        // Act: retrieve the max value
        int actualMax = formatInfo.getMax();

        // Assert: the retrieved max should match the one supplied to the constructor
        assertEquals("The max value returned by getMax() should match the constructor argument", 
                     expectedMax, actualMax);
    }
}
