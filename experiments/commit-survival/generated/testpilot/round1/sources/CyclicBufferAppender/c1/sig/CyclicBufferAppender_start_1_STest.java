package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#start()}.
 */
public class CyclicBufferAppender_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and configure a custom buffer size
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        int expectedSize = 7;
        appender.setMaxSize(expectedSize);

        // Pre‑condition: the appender should not be started and the buffer should be null
        assertFalse(appender.isStarted());

        // Act: start the appender
        appender.start();

        // Assert: the appender is now started
        assertTrue(appender.isStarted());

        // Use reflection to obtain the protected 'cyclicBuffer' field
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(appender);

        // The buffer must have been created
        assertNotNull("CyclicBuffer should be instantiated after start()", bufferObj);
        assertTrue(bufferObj instanceof CyclicBuffer);

        // Verify that the buffer's max size matches the configured value
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> cyclicBuffer = (CyclicBuffer<ILoggingEvent>) bufferObj;
        assertThat(cyclicBuffer.getMaxSize(), Matchers.is(expectedSize));
    }
}
