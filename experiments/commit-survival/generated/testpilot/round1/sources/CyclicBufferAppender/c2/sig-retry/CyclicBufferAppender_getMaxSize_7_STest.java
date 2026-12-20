package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_STest {

    @Test
    public void testGetMaxSize() {
        // Create a new appender instance
        CyclicBufferAppender appender = new CyclicBufferAppender();

        // Verify the default max size (Logback's default is 512 in recent versions)
        assertEquals("Default max size should be 512", 512, appender.getMaxSize());

        // Change the max size and verify the getter reflects the new value
        int newSize = 256;
        appender.setMaxSize(newSize);
        assertEquals("Max size should reflect the value set via setMaxSize()", newSize, appender.getMaxSize());
    }
}
