package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CyclicBufferAppender_setMaxSize_8_STest {

    @Test
    public void testSetMaxSize() throws Exception {
        // Create the appender and start it so that the internal CyclicBuffer is initialised
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.start();

        // Sanity‑check the default size (Logback uses 128 by default, but we only need it > 0)
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be positive", defaultSize > 0);

        // Append a single event and verify that it is stored using the public API
        appender.doAppend("first-event");
        assertEquals("Buffer should contain one element before size change",
                1, appender.getLength());

        // Change the maximum size
        int newSize = 5;
        appender.setMaxSize(newSize);

        // The appender must now report the new size
        assertEquals("Appender's reported max size must be updated",
                newSize, appender.getMaxSize());

        // Use reflection to inspect the internal CyclicBuffer
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        Object cyclicBuffer = bufferField.get(appender);
        assertNotNull("CyclicBuffer should not be null after setMaxSize", cyclicBuffer);

        // Verify the internal buffer's max size
        Method getMaxSizeMethod = cyclicBuffer.getClass().getMethod("getMaxSize");
        int internalMaxSize = (Integer) getMaxSizeMethod.invoke(cyclicBuffer);
        assertEquals("CyclicBuffer's max size must match the new size",
                newSize, internalMaxSize);

        // Verify that the buffer has been cleared (new instance created)
        Method lengthMethod = cyclicBuffer.getClass().getMethod("length");
        int length = (Integer) lengthMethod.invoke(cyclicBuffer);
        assertEquals("CyclicBuffer should be empty after recreation", 0, length);
    }
}
