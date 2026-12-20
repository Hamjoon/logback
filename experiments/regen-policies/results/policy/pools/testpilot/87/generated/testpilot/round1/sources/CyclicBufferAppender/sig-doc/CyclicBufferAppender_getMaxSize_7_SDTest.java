package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SDTest {

    @Test
    public void testGetMaxSize() {
        // Use a raw CyclicBufferAppender to avoid dealing with the generic type parameter.
        CyclicBufferAppender appender = new CyclicBufferAppender();

        // Verify the default max size is a positive number (the exact default is not part of the contract).
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be > 0", defaultSize > 0);

        // Change the max size and verify that getMaxSize reflects the new value.
        int newSize = 256;
        appender.setMaxSize(newSize);
        assertEquals("getMaxSize should return the value set via setMaxSize", newSize, appender.getMaxSize());
    }
}
