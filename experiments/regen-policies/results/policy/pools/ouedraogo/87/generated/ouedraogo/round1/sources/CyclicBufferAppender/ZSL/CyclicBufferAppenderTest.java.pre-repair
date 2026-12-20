package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /**
     * Verify that before the appender is started, no events are stored
     * and the public query methods behave as documented.
     */
    @Test
    public void testInitialStateBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // The appender has not been started yet.
        assertFalse("Appender should not be started", appender.isStarted());

        // Length must be reported as 0.
        assertEquals("Length should be 0 before start", 0, appender.getLength());

        // get(i) must return null for any index.
        assertNull("get() should return null before start", appender.get(0));

        // Append via doAppend must be ignored.
        appender.doAppend("first");
        assertEquals("Length must stay 0 after attempted append before start", 0, appender.getLength());
    }

    /**
     * After start, events are stored in the underlying CyclicBuffer.
     * Verify that length and retrieval work for a number of events
     * smaller than the buffer capacity.
     */
    @Test
    public void testAppendAndGetLength() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // Append three distinct events.
        appender.doAppend("event-1");
        appender.doAppend("event-2");
        appender.doAppend("event-3");

        // Length must reflect the three events.
        assertEquals("Length should be 3 after three appends", 3, appender.getLength());

        // Verify that each event can be retrieved by its index.
        assertThat(appender.get(0), is("event-1"));
        assertThat(appender.get(1), is("event-2"));
        assertThat(appender.get(2), is("event-3"));
    }

    /**
     * Verify the cyclic nature of the buffer: when more events than the
     * configured maxSize are appended, only the latest maxSize events are kept.
     */
    @Test
    public void testCyclicBehaviorWhenOverflow() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Set a small buffer size before starting.
        appender.setMaxSize(3);
        assertThat("maxSize setter must work", appender.getMaxSize(), is(3));

        appender.start();

        // Append five events – two more than the buffer can hold.
        appender.doAppend("e1");
        appender.doAppend("e2");
        appender.doAppend("e3");
        appender.doAppend("e4");
        appender.doAppend("e5");

        // Length must be capped at the configured maxSize.
        assertEquals("Length should be capped at maxSize (3)", 3, appender.getLength());

        // The buffer should contain the *last* three events: e3, e4, e5.
        assertThat(appender.get(0), is("e3"));
        assertThat(appender.get(1), is("e4"));
        assertThat(appender.get(2), is("e5"));
    }

    /**
     * The reset() method must clear the buffer while keeping the appender
     * in the started state.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals("Length before reset", 2, appender.getLength());

        // Reset the buffer.
        appender.reset();

        // After reset the length is zero and get returns null.
        assertEquals("Length after reset should be 0", 0, appender.getLength());
        assertNull("get after reset should return null", appender.get(0));

        // The appender must still be started – new appends should work.
        appender.doAppend("c");
        assertEquals("Length after new append post‑reset", 1, appender.getLength());
        assertThat(appender.get(0), is("c"));
    }

    /**
     * Stopping the appender must clear the internal buffer reference and
     * transition the lifecycle to stopped. A subsequent start must recreate
     * a fresh buffer.
     */
    @Test
    public void testStopAndRestart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("first");
        assertEquals(1, appender.getLength());

        // Stop the appender.
        appender.stop();
        assertFalse("Appender should not be started after stop", appender.isStarted());

        // Queries after stop must behave as if not started.
        assertEquals("Length after stop should be 0", 0, appender.getLength());
        assertNull("get after stop should return null", appender.get(0));

        // Restarting should give a clean buffer.
        appender.start();
        assertTrue("Appender should be started after restart", appender.isStarted());
        assertEquals("Length after restart must be 0", 0, appender.getLength());

        // New events after restart are recorded normally.
        appender.doAppend("second");
        assertEquals(1, appender.getLength());
        assertThat(appender.get(0), is("second"));
    }

    /**
     * Ensure the accessor methods for maxSize work correctly.
     */
    @Test
    public void testMaxSizeGetterSetter() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Default maxSize is 512 as per source.
        assertEquals("Default maxSize should be 512", 512, appender.getMaxSize());

        // Change the value and verify.
        appender.setMaxSize(128);
        assertEquals("maxSize after setter", 128, appender.getMaxSize());

        // Start the appender and verify that the underlying CyclicBuffer
        // respects the new size via its length after overflow.
        appender.start();
        for (int i = 0; i < 150; i++) {
            appender.doAppend("msg-" + i);
        }
        assertEquals("Length must be limited to the new maxSize (128)", 128, appender.getLength());
    }

    /**
     * Verify that constructing the appender with an illegal (negative) maxSize
     * results in an IllegalArgumentException from CyclicBuffer.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeMaxSizeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(-5);
        // The exception is thrown when start() creates the CyclicBuffer.
        appender.start();
    }
}
