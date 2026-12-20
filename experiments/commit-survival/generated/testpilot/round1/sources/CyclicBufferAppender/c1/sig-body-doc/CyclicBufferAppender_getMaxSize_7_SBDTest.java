package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SBDTest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBufferAppender instance (raw type is sufficient for this test)
        CyclicBufferAppender<?> appender = new CyclicBufferAppender<>();

        // Verify the default max size is a non‑negative value (the exact default is not part of the contract)
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be >= 0", defaultSize >= 0);

        // Change the max size using the public setter
        int newSize = 256;
        appender.setMaxSize(newSize);

        // The getter should now return the value we just set
        assertEquals("getMaxSize() should return the value set via setMaxSize()", newSize, appender.getMaxSize());
    }
}
