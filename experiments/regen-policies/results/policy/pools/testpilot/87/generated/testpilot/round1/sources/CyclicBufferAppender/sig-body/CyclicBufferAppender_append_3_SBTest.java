package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code append(E)} method of {@link CyclicBufferAppender}.
 * The test verifies that:
 * <ul>
 *   <li>When the appender is not started, {@code append} does nothing (the internal buffer stays {@code null}).</li>
 *   <li>When the appender is started, {@code append} stores the event in the cyclic buffer.</li>
 * </ul>
 */
public class CyclicBufferAppender_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create an appender but do NOT start it.
        // -----------------------------------------------------------------
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // The buffer size is irrelevant for this test; use a small size for clarity.
        appender.setMaxSize(5);

        // Invoke the public API that eventually calls the protected append(E) method.
        appender.doAppend("event-before-start");

        // The internal CyclicBuffer should still be null because the appender
        // was never started.
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbBeforeStart = cbField.get(appender);
        assertNull("CyclicBuffer must be null when appender is not started", cbBeforeStart);

        // -----------------------------------------------------------------
        // 2. Start the appender and append an event.
        // -----------------------------------------------------------------
        appender.start();
        appender.doAppend("event-after-start");

        // After start the internal buffer must have been created.
        Object cbAfterStart = cbField.get(appender);
        assertNotNull("CyclicBuffer must be created after start()", cbAfterStart);
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> cyclicBuffer = (CyclicBuffer<String>) cbAfterStart;

        // The buffer should contain exactly one element – the event we just appended.
        assertEquals("CyclicBuffer should contain one event", 1, cyclicBuffer.length());
        assertEquals("Stored event must match the appended one",
                "event-after-start", cyclicBuffer.get(0));

        // -----------------------------------------------------------------
        // 3. Append a second event and verify that the buffer grows correctly.
        // -----------------------------------------------------------------
        appender.doAppend("second-event");
        assertEquals("CyclicBuffer should contain two events", 2, cyclicBuffer.length());
        assertEquals("First event must stay unchanged", "event-after-start", cyclicBuffer.get(0));
        assertEquals("Second event must be stored", "second-event", cyclicBuffer.get(1));

        // Clean up
        appender.stop();
    }
}
