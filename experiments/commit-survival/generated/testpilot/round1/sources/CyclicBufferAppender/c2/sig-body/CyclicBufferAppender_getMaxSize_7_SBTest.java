package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SBTest {

    @Test
    public void testGetMaxSize() {
        // Create an instance of the appender (type parameter can be Object)
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Verify the default maxSize is non‑negative (the exact default is not part of the contract)
        assertTrue("Default maxSize should be >= 0", appender.getMaxSize() >= 0);

        // Set a custom maxSize and verify that getMaxSize returns the value we set
        int expectedSize = 256;
        appender.setMaxSize(expectedSize);
        assertEquals("getMaxSize should return the value set via setMaxSize", expectedSize, appender.getMaxSize());
    }
}
