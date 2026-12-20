package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code start()} method of {@link CyclicBufferAppender}.
 * The method should initialise the internal {@link CyclicBuffer} with the
 * configured {@code maxSize} and mark the appender as started.
 */
public class CyclicBufferAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create an appender and configure a custom maxSize
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        int expectedMaxSize = 7;
        appender.setMaxSize(expectedMaxSize);

        // Pre‑condition: the appender must not be started and the buffer must be null
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Act: invoke the method under test
        appender.start();

        // Assert: the appender is now started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Use reflection to obtain the protected 'cb' field
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbObject = cbField.get(appender);
        assertNotNull("CyclicBuffer should be initialised by start()", cbObject);
        assertTrue("CyclicBuffer field should be of type CyclicBuffer", cbObject instanceof CyclicBuffer);

        // Verify that the CyclicBuffer was created with the expected maxSize
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int actualMaxSize = (int) maxSizeField.get(cbObject);
        assertEquals("CyclicBuffer should be created with the configured maxSize",
                     expectedMaxSize, actualMaxSize);
    }
}
