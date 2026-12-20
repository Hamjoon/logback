package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#start()}.
 */
public class CyclicBufferAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and configure a custom maxSize
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        int expectedMaxSize = 5;
        appender.setMaxSize(expectedMaxSize);

        // Act: start the appender
        appender.start();

        // Assert: the appender reports it is started (super.start() was invoked)
        assertTrue("Appender should be started", appender.isStarted());

        // Use reflection to obtain the protected 'cb' field
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbObject = cbField.get(appender);
        assertNotNull("CyclicBuffer should have been created", cbObject);
        assertTrue("CyclicBuffer field should be of type CyclicBuffer",
                cbObject instanceof CyclicBuffer);

        // Verify that the CyclicBuffer was created with the expected maxSize
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int actualMaxSize = (int) maxSizeField.get(cbObject);
        assertEquals("CyclicBuffer should be created with the configured maxSize",
                expectedMaxSize, actualMaxSize);
    }
}
