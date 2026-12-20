package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBufferAppenderTest {

    /**
     * Verify that before the appender is started, no events are stored.
     */
    @Test
    public void testAppendBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // The appender has not been started yet.
        assertFalse(appender.isStarted());

        // Attempt to append an event – it should be ignored.
        appender.doAppend("event-before-start");

        // Length must remain zero and get must return null.
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * Verify normal behaviour after start(): events are stored and can be retrieved.
     */
    @Test
    public void testAppendAfterStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        assertTrue(appender.isStarted());

        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        assertEquals(3, appender.getLength());
        assertEquals("first", appender.get(0));
        assertEquals("second", appender.get(1));
        assertEquals("third", appender.get(2));
    }

    /**
     * Verify that the cyclic nature works: when more events than maxSize are added,
     * only the most recent {@code maxSize} events are retained.
     */
    @Test
    public void testCyclicBufferOverwrite() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Reduce the buffer size to a small number to make the test deterministic.
        appender.setMaxSize(3);
        assertEquals(3, appender.getMaxSize());

        appender.start();

        // Add five events – the buffer can only keep the last three.
        appender.doAppend("e0");
        appender.doAppend("e1");
        appender.doAppend("e2");
        appender.doAppend("e3");
        appender.doAppend("e4");

        // Length must be capped at the configured maxSize.
        assertEquals(3, appender.getLength());

        // The buffer should now contain e2, e3, e4 in that order (oldest -> newest).
        assertEquals("e2", appender.get(0));
        assertEquals("e3", appender.get(1));
        assertEquals("e4", appender.get(2));
    }

    /**
     * Verify that {@code reset()} clears the underlying buffer.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.getLength());

        // Reset the appender.
        appender.reset();

        // After reset the buffer must be empty.
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * Verify behaviour after {@code stop()}: the internal buffer is discarded,
     * length is reported as zero and further appends are ignored.
     */
    @Test
    public void testStopBehaviour() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("x");
        appender.doAppend("y");
        assertEquals(2, appender.getLength());

        // Stop the appender.
        appender.stop();

        // The internal buffer has been cleared; length must be zero.
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));

        // Subsequent appends must be ignored.
        appender.doAppend("z");
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * Verify that setting {@code maxSize} before {@code start()} influences the size of the created buffer.
     */
    @Test
    public void testSetMaxSizeBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Change the default size before starting.
        appender.setMaxSize(2);
        assertEquals(2, appender.getMaxSize());

        appender.start();

        // Add three events – only the latest two should survive.
        appender.doAppend("one");
        appender.doAppend("two");
        appender.doAppend("three");

        assertEquals(2, appender.getLength());
        assertEquals("two", appender.get(0));
        assertEquals("three", appender.get(1));
    }

    /**
     * Verify that {@code get(int)} returns {@code null} when the appender is not started.
     */
    @Test
    public void testGetBeforeStartReturnsNull() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse(appender.isStarted());

        // No start – get must return null for any index.
        assertNull(appender.get(0));
        assertNull(appender.get(10));
    }

    /**
     * Verify that {@code getLength()} returns zero when the appender is not started.
     */
    @Test
    public void testGetLengthBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse(appender.isStarted());
        assertEquals(0, appender.getLength());
    }

    /**
     * Verify that appending {@code null} events does not break the buffer.
     */
    @Test
    public void testAppendNullEvent() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend(null);
        appender.doAppend("not-null");

        assertEquals(2, appender.getLength());
        assertNull(appender.get(0));
        assertEquals("not-null", appender.get(1));
    }
}
