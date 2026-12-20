package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SBTest {

    @Test
    public void testGetMaxSize() {
        // Create an instance of the appender (type parameter can be any Object)
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Verify the default max size is non‑negative (the exact default is not part of the contract)
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be >= 0", defaultSize >= 0);

        // Change the max size using the public setter
        int newSize = 42;
        appender.setMaxSize(newSize);

        // The getter should now return the value we set
        assertEquals("getMaxSize() should return the value set via setMaxSize()", newSize, appender.getMaxSize());
    }
}
