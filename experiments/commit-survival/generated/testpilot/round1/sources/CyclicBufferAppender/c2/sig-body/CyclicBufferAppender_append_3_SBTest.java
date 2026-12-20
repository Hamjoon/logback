package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code append(E)} method of {@link CyclicBufferAppender}.
 * The test verifies that:
 * <ul>
 *   <li>When the appender is not started, the event is ignored.</li>
 *   <li>When the appender is started, the event is added to the internal {@link CyclicBuffer}.</li>
 * </ul>
 */
public class CyclicBufferAppender_append_3_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code append(E)} method
     * as a public method for testing purposes.
     */
    private static class TestAppender extends CyclicBufferAppender<String> {
        /** expose protected append */
        public void publicAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that append does nothing when the appender is NOT started.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setMaxSize(5);               // configure buffer size (required before start)

        // invoke append before start – should be a no‑op and must not create a buffer
        appender.publicAppend("event-before-start");

        // the internal CyclicBuffer field is named "cb" in CyclicBufferAppender
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbBeforeStart = cbField.get(appender);
        assertNull("CyclicBuffer should be null before the appender is started", cbBeforeStart);

        // --------------------------------------------------------------------
        // 2. Start the appender and verify that events are stored in the buffer.
        // --------------------------------------------------------------------
        appender.start();

        // after start the buffer must be instantiated
        Object cbAfterStart = cbField.get(appender);
        assertNotNull("CyclicBuffer should be created after start()", cbAfterStart);
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> buffer = (CyclicBuffer<String>) cbAfterStart;

        // buffer should be empty initially
        assertEquals("Buffer should be empty after start()", 0, buffer.length());

        // append a first event
        appender.publicAppend("first-event");
        assertEquals("Buffer should contain one element after first append", 1, buffer.length());
        assertEquals("Stored event should match the appended value", "first-event", buffer.get(0));

        // append a second event
        appender.publicAppend("second-event");
        assertEquals("Buffer should contain two elements after second append", 2, buffer.length());
        assertEquals("First stored event should remain unchanged", "first-event", buffer.get(0));
        assertEquals("Second stored event should match the appended value", "second-event", buffer.get(1));
    }
}
