package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 */
public class CyclicBufferAppender_setMaxSize_8_SBTest {

    @Test
    public void testSetMaxSize() throws Exception {
        // Arrange: create the appender and set a custom max size
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        int expectedSize = 42;
        appender.setMaxSize(expectedSize);

        // Act & Assert 1: the private field 'maxSize' must contain the value we set
        Field maxSizeField = CyclicBufferAppender.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int actualMaxSize = (int) maxSizeField.get(appender);
        assertEquals("maxSize field should reflect the value passed to setMaxSize", expectedSize, actualMaxSize);

        // Act: start the appender so that the internal CyclicBuffer is created
        appender.start();

        // Assert 2: the internal CyclicBuffer must have been created with the same max size
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> buffer = (CyclicBuffer<Object>) bufferField.get(appender);
        assertNotNull("CyclicBuffer should be instantiated after start()", buffer);

        Field bufferMaxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        bufferMaxSizeField.setAccessible(true);
        int bufferMaxSize = (int) bufferMaxSizeField.get(buffer);
        assertEquals("CyclicBuffer's maxSize should match the value set via setMaxSize", expectedSize, bufferMaxSize);
    }
}
