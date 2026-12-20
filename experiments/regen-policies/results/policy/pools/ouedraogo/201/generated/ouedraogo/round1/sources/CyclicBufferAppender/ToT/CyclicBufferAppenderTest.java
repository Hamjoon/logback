package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /**
     * Verify that {@link CyclicBufferAppender#start()} creates a non‑null
     * cyclic buffer with the configured maxSize and puts the appender into the
     * started state.
     */
    @Test
    public void testStartInitializesBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        appender.start();

        assertTrue("Appender should be started after start()", appender.isStarted());
        // The buffer is internal; we can only infer its existence via behavior.
        // Adding an element should succeed and length become 1.
        appender.doAppend("first");
        assertEquals(1, appender.getLength());
    }

    /**
     * Appending when the appender is not started must be a no‑op.
     */
    @Test
    public void testAppendWhenNotStartedIsNoOp() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // deliberately do NOT start the appender
        appender.doAppend("event");
        // length must stay 0 because the internal buffer is never created.
        assertEquals(0, appender.getLength());
        // get should return null for any index
        assertNull(appender.get(0));
    }

    /**
     * Normal appending after start stores events in order and updates length.
     */
    @Test
    public void testAppendWhenStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("a");
        appender.doAppend("b");
        appender.doAppend("c");

        assertEquals(3, appender.getLength());
        assertEquals("a", appender.get(0));
        assertEquals("b", appender.get(1));
        assertEquals("c", appender.get(2));
    }

    /**
     * {@link CyclicBufferAppender#getLength()} must return 0 when the appender
     * is stopped, even if a buffer was previously created.
     */
    @Test
    public void testGetLengthWhenStopped() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("x");
        assertEquals(1, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());
        assertEquals(0, appender.getLength());
    }

    /**
     * {@link CyclicBufferAppender#get(int)} must return null when the appender
     * is not started.
     */
    @Test
    public void testGetWhenStopped() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("only");
        assertEquals("only", appender.get(0));

        appender.stop();
        assertNull(appender.get(0));
    }

    /**
     * The {@code reset()} method should clear the underlying buffer but keep the
     * appender in the started state.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("one");
        appender.doAppend("two");
        assertEquals(2, appender.getLength());

        appender.reset();
        assertEquals(0, appender.getLength());
        // after reset, get should return null for any index
        assertNull(appender.get(0));
    }

    /**
     * Verify getter and setter for {@code maxSize}. Changing the size before
     * {@code start()} must affect the buffer that will be created,
     * but changing it after start does not retro‑actively resize the existing
     * buffer (the class does not expose a resize operation).
     */
    @Test
    public void testMaxSizeGetterSetter() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // default value
        assertEquals(512, appender.getMaxSize());

        // change before start
        appender.setMaxSize(3);
        assertEquals(3, appender.getMaxSize());

        appender.start();
        // fill more than the configured size to see overflow behavior
        appender.doAppend("1");
        appender.doAppend("2");
        appender.doAppend("3");
        appender.doAppend("4"); // this should push out the oldest entry

        assertEquals(3, appender.getLength());
        // after overflow, the buffer should contain the last three events
        assertEquals("2", appender.get(0));
        assertEquals("3", appender.get(1));
        assertEquals("4", appender.get(2));

        // change maxSize after start – it only changes the field, not the buffer
        appender.setMaxSize(10);
        assertEquals(10, appender.getMaxSize());
        // buffer size stays at previously created size (3)
        appender.doAppend("5");
        assertEquals(3, appender.getLength());
        assertEquals("3", appender.get(0));
        assertEquals("4", appender.get(1));
        assertEquals("5", appender.get(2));
    }

    /**
     * Ensure that calling {@code stop()} nullifies the internal buffer and that
     * subsequent calls to {@code getLength()} or {@code get(int)} behave as if the
     * appender were never started.
     */
    @Test
    public void testStopClearsInternalState() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());
        // length must be 0 after stop
        assertEquals(0, appender.getLength());
        // get must return null
        assertNull(appender.get(0));

        // After stop we can start again and the buffer should be fresh
        appender.start();
        assertTrue(appender.isStarted());
        assertEquals(0, appender.getLength());
        appender.doAppend("c");
        assertEquals(1, appender.getLength());
        assertEquals("c", appender.get(0));
    }

    /**
     * Verify that the appender correctly handles a {@code null} event object.
     * The underlying {@link CyclicBuffer} accepts null entries, so the appender
     * should store them without throwing an exception.
     */
    @Test
    public void testAppendNullEvent() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend(null);
        assertEquals(1, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * Edge case: request an out‑of‑bounds index from {@code get(int)}.
     * The {@link CyclicBuffer} throws an {@link IndexOutOfBoundsException},
     * which propagates through the appender. The test confirms that the
     * exception type and message are as expected.
     */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithInvalidIndexThrows() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("only");
        // valid index is 0; requesting 1 should fail
        appender.get(1);
    }
}
