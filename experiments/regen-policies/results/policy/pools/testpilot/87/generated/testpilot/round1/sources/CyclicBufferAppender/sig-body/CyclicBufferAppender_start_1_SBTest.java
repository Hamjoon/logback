package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class CyclicBufferAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and configure a custom maxSize
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        int expectedMaxSize = 7;
        appender.setMaxSize(expectedMaxSize);

        // Act: start the appender
        appender.start();

        // Assert: the appender reports it has started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Use reflection to obtain the protected 'cb' field
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbObject = cbField.get(appender);

        // Verify that the cyclic buffer was created
        assertNotNull("CyclicBuffer should be instantiated in start()", cbObject);
        assertTrue("CyclicBuffer field should be of type CyclicBuffer",
                cbObject instanceof CyclicBuffer);

        // Verify that the buffer has the expected max size
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> cb = (CyclicBuffer<Object>) cbObject;
        assertEquals("CyclicBuffer should be created with the configured maxSize",
                expectedMaxSize, cb.getMaxSize());
    }
}
