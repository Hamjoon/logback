package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class CyclicBufferAppender_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create the appender instance
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Configure a non‑default buffer size via reflection (the setter is not public in this version)
        int customSize = 10;
        Field bufferSizeField = CyclicBufferAppender.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        bufferSizeField.setInt(appender, customSize);

        // Before start() the appender must not be started and the internal buffer must be null
        assertFalse("Appender should not be started before start()", appender.isStarted());

        Field cyclicBufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        cyclicBufferField.setAccessible(true);
        assertNull("Cyclic buffer should be null before start()", cyclicBufferField.get(appender));

        // Invoke the method under test
        appender.start();

        // After start() the appender must be started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // The cyclic buffer must be created and have the configured size
        Object bufferObj = cyclicBufferField.get(appender);
        assertNotNull("Cyclic buffer should be instantiated after start()", bufferObj);
        assertTrue("Cyclic buffer should be of type CyclicBuffer", bufferObj instanceof CyclicBuffer);

        @SuppressWarnings("unchecked")
        CyclicBuffer<?> buffer = (CyclicBuffer<?>) bufferObj;
        assertEquals("Cyclic buffer should have the configured max size",
                customSize, buffer.maxSize());
    }
}
