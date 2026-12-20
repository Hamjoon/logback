package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SDTest {

    @Test
    public void testGetMaxSize() {
        // Create an instance of the appender with a generic type (raw type is acceptable for the test)
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Define the size we want to test
        int expectedSize = 256;

        // Set the max size using the public setter
        appender.setMaxSize(expectedSize);

        // Verify that getMaxSize returns the value we set
        assertEquals("The max size returned by getMaxSize() should match the value set via setMaxSize()", 
                     expectedSize, appender.getMaxSize());
    }
}
