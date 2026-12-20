package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SBTest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBufferAppender instance (raw type to avoid generic boilerplate)
        CyclicBufferAppender appender = new CyclicBufferAppender();

        // Verify the default maxSize is a positive integer (Logback defaults to 128)
        int defaultSize = appender.getMaxSize();
        assertTrue("Default maxSize should be > 0", defaultSize > 0);

        // Change the maxSize using the public setter and verify the getter reflects the change
        int newSize = 256;
        appender.setMaxSize(newSize);
        assertEquals("maxSize should reflect the value set via setMaxSize()", newSize, appender.getMaxSize());
    }
}
