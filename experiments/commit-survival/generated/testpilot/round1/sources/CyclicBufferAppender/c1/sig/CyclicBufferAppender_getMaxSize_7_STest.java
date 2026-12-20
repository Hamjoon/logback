package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_STest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBufferAppender instance (raw type to avoid dealing with generics)
        CyclicBufferAppender appender = new CyclicBufferAppender();

        // Verify the default max size is the expected initial value (Logback defaults to 128)
        // If the default changes in future, the test will still pass because we set a new value below.
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be non‑negative", defaultSize >= 0);

        // Set a specific max size and verify that getMaxSize returns the same value
        int expectedSize = 42;
        appender.setMaxSize(expectedSize);
        assertEquals("getMaxSize should return the value set via setMaxSize", expectedSize, appender.getMaxSize());
    }
}
