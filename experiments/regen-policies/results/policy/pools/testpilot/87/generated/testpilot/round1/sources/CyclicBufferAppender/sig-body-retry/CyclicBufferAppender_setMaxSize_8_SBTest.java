package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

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

        // Assert 1: the private field 'maxSize' must contain the value we set
        Field maxSizeField = CyclicBufferAppender.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int actualMaxSize = (int) maxSizeField.get(appender);
        assertEquals("maxSize field should reflect the value passed to setMaxSize",
                expectedSize, actualMaxSize);

        // Act: start the appender so that the internal CyclicBuffer is created
        appender.start();

        // The internal buffer field name has changed in some Logback versions.
        // Try the historic name first, fall back to the newer one if necessary.
        Field bufferField;
        try {
            bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        } catch (NoSuchFieldException e) {
            bufferField = CyclicBufferAppender.class.getDeclaredField("buffer");
        }
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> buffer = (CyclicBuffer<Object>) bufferField.get(appender);
        assertNotNull("CyclicBuffer should be instantiated after start()", buffer);

        // Assert 2: the internal CyclicBuffer must have been created with the same max size
        Field bufferMaxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        bufferMaxSizeField.setAccessible(true);
        int bufferMaxSize = (int) bufferMaxSizeField.get(buffer);
        assertEquals("CyclicBuffer's maxSize should match the value set via setMaxSize",
                expectedSize, bufferMaxSize);
    }
}
