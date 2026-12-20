package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 */
public class CyclicBufferAppender_setMaxSize_8_SBTest {

    @Test
    public void testSetMaxSize() throws Exception {
        // Create the appender and set a small max size before it is started.
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);
        appender.start(); // initialise the internal CyclicBuffer with the configured size

        // Append more events than the configured max size.
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        for (int i = 0```java
package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 */
public class CyclicBufferAppender_setMaxSize_8_SBTest {

    @Test
    public void testSetMaxSize() throws Exception {
        // Create the appender and set a small max size before it is started.
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);
        appender.start(); // initialise the internal CyclicBuffer with the configured size

        // Append more events than the configured max size.
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        for (int i = 0; i < 5; i++) {
            appender.doAppend(mockEvent);
        }

        // Use reflection to obtain the internal CyclicBuffer.
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> buffer = (CyclicBuffer<ILoggingEvent>) bufferField.get(appender);

        // The buffer should never contain more than the configured max size.
        assertEquals("CyclicBuffer should respect the maxSize set via setMaxSize()", 3, buffer.length());

        // Verify that the most recent events are retained (the buffer works as a ring).
        // The buffer stores events in order of insertion, with index 0 being the oldest retained.
        // Since we appended 5 events and the size is 3, the buffer should contain the last three.
        // All entries are the same mock, but we can still check the count.
        assertSame("First retained event should be the mock event", mockEvent, buffer.get(0));
        assertSame("Second retained event should be the mock event", mockEvent, buffer.get(1));
        assertSame("Third retained event should be the mock event", mockEvent, buffer.get(2));
    }
}
