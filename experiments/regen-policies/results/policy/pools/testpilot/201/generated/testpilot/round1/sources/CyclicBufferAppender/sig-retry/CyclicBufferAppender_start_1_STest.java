package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link CyclicBufferAppender#start()}.
 *
 * The original test used a non‑existent {@code setBufferSize(int)} method.
 * The buffer size is now set via reflection on the private {@code bufferSize}
 * field, which is the actual way the size is stored in the current Logback
 * implementation.
 */
public class CyclicBufferAppender_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and configure a known buffer size
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        int expectedSize = 13;

        // The public setter does not exist in the version under test, so set the
        // private field directly via reflection.
        Field sizeField = CyclicBufferAppender.class.getDeclaredField("bufferSize");
        sizeField.setAccessible(true);
        sizeField.setInt(appender, expectedSize);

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
