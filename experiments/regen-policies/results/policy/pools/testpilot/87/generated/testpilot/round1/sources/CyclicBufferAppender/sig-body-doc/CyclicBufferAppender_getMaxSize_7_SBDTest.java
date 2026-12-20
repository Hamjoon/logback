package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SBDTest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBufferAppender instance (raw type to avoid generic boilerplate)
        CyclicBufferAppender appender = new CyclicBufferAppender();

        // Verify the default max size is a positive integer (Logback defaults to 128)
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be > 0", defaultSize > 0);

        // Change the max size using the public setter
        int newSize = 256;
        appender.setMaxSize(newSize);

        // Ensure getMaxSize reflects the new value
        assertEquals("getMaxSize should return the value set via setMaxSize", newSize, appender.getMaxSize());
    }
}
