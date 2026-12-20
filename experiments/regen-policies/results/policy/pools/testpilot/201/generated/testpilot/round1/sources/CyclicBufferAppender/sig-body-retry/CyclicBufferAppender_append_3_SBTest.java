package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_append_3_SBTest {

    /**
     * Verify that {@link CyclicBufferAppender#append(Object)} adds the event to the
     * internal {@link CyclicBuffer} only when the appender is started, and does
     * nothing when it is not started.
     */
    @Test
    public void testAppend() {
        // ----------- case 1: appender is started -----------------
        TestAppender startedAppender = new TestAppender();
        startedAppender.setMaxSize(3);   // configure buffer capacity
        startedAppender.start();        // mark the appender as started

        // invoke the protected append method via the public wrapper
        startedAppender.publicAppend("first-event");

        // the buffer should contain exactly one element, the one we just added
        CyclicBuffer<String> buf1 = startedAppender.getBuffer();
        assertNotNull("Buffer must be instantiated after start()", buf1);
        assertEquals("Buffer should contain one element after append", 1, buf1.length());
        assertEquals("Stored event should be the one appended", "first-event", buf1.get(0));

        // ----------- case 2: appender is NOT started ---------------
        TestAppender notStartedAppender = new TestAppender();
        notStartedAppender.setMaxSize(3);
        // deliberately do NOT call start()

        notStartedAppender.publicAppend("should-be-ignored");

        // the buffer must stay null because the appender was not started
        CyclicBuffer<String> buf2 = notStartedAppender.getBuffer();
        assertNull("Buffer must stay null when appender is not started", buf2);
    }

    /**
     * Small concrete subclass that exposes the protected {@code append} method
     * and the internal {@code CyclicBuffer} for verification.
     */
    private static class TestAppender extends CyclicBufferAppender<String> {
        /** expose protected {@code append} as a public method for the test */
        public void publicAppend(String event) {
            super.append(event);
        }

        /** expose the internal buffer so the test can inspect its contents */
        public CyclicBuffer<String> getBuffer() {
            return this.cb;
        }
    }
}
