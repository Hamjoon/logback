package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SDTest {

    @Test
    public void testGetMaxSize() {
        // Create an instance of the appender
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Define a custom max size and set it
        int expectedMaxSize = 256;
        appender.setMaxSize(expectedMaxSize);

        // Verify that getMaxSize returns the value we set
        assertEquals("The max size returned by getMaxSize() should match the value set via setMaxSize()", 
                     expectedMaxSize, appender.getMaxSize());
    }
}
