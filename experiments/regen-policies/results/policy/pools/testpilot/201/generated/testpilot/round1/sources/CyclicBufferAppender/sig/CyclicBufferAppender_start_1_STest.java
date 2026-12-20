package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CyclicBufferAppender_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and configure a known buffer size
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        int expectedSize = 13;
        appender.setBufferSize(expectedSize);

        // Act: start the appender
        appender.start();

        // Assert: the appender reports being started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Use reflection to obtain the private CyclicBuffer field
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(appender);

        // Verify the buffer was created and has the correct max size
        assertNotNull("CyclicBuffer should be instantiated during start()", bufferObj);
        assertTrue("CyclicBuffer field should be of type CyclicBuffer",
                bufferObj instanceof CyclicBuffer);
        CyclicBuffer<?> buffer = (CyclicBuffer<?>) bufferObj;
        assertEquals("CyclicBuffer max size should match the configured bufferSize",
                expectedSize, buffer.getMaxSize());
    }
}
