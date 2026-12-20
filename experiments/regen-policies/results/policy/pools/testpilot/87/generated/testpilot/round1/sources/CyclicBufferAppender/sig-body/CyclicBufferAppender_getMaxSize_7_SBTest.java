package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SBTest {

    @Test
    public void testGetMaxSize() {
        // Create the appender using the raw type to avoid dealing with the generic parameter.
        CyclicBufferAppender appender = new CyclicBufferAppender();

        // Verify the default maxSize is a positive number (the actual default is 128 in Logback).
        int defaultSize = appender.getMaxSize();
        assertTrue("Default maxSize should be positive", defaultSize > 0);

        // Change the maxSize and verify that the getter reflects the new value.
        int newSize = 512;
        appender.setMaxSize(newSize);
        assertEquals("getMaxSize should return the value set via setMaxSize", newSize, appender.getMaxSize());
    }
}
