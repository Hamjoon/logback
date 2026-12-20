package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_STest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBufferAppender instance (raw type is sufficient for this test)
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Verify the default max size is a positive integer (Logback defaults to 128)
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be > 0", defaultSize > 0);

        // Change the max size to a known value
        int newSize = 256;
        appender.setMaxSize(newSize);
        assertEquals("getMaxSize should return the value set via setMaxSize", newSize, appender.getMaxSize());

        // Edge case: set max size to 0 (meaning no buffering) and verify getter reflects it
        appender.setMaxSize(0);
        assertEquals("getMaxSize should reflect a zero size when set", 0, appender.getMaxSize());

        // Edge case: set max size to a negative value.
        // Logback does not normalize negative values; the getter returns exactly what was set.
        appender.setMaxSize(-5);
        assertEquals("Negative max size should be returned as‑is", -5, appender.getMaxSize());
    }
}
