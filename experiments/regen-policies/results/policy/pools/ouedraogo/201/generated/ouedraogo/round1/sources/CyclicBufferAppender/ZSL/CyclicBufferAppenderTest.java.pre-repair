package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /**
     * Verify that {@link CyclicBufferAppender#start()} creates a CyclicBuffer
     * and that the appender reports being started.
     */
    @Test
    public void testStartInitializesBufferAndIsStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse("Appender should not be started before start()", appender.isStarted());

        appender.start();

        assertTrue("Appender should be started after start()", appender.isStarted());
        // After start the length must be zero because the buffer is empty.
        assertEquals(0, appender.getLength());
    }

    /**
     * When the appender is not started, {@link CyclicBufferAppender#append(Object)}
     * must be ignored.
     */
    @Test
    public void testAppendWhenNotStartedDoesNothing() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // The appender is *not* started.
        appender.doAppend("event-1");

        // Length must stay zero and get must return null.
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * Normal workflow: start, append a few events, verify length and retrieval.
     */
    @Test
    public void testAppendAndGetLengthAndGet() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        assertEquals(3, appender.getLength());
        assertEquals("first",  appender.get(0));
        assertEquals("second", appender.get(1));
        assertEquals("third",  appender.get(2));
    }

    /**
     * Verify cyclic behaviour: when more events are added than the configured
     * maxSize, the oldest events are discarded.
     */
    @Test
    public void testCircularOverwrite() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Use a small buffer size to make the test deterministic.
        appender.setMaxSize(3);
        appender.start();

        // Fill the buffer.
        appender.doAppend("A");
        appender.doAppend("B");
        appender.doAppend("C");

        assertEquals(3, appender.getLength());
        assertEquals("A", appender.get(0));
        assertEquals("B", appender.get(1));
        assertEquals("C", appender.get(2));

        // Add one more element – this should evict the oldest ("A").
        appender.doAppend("D");

        assertEquals(3, appender.getLength());
        assertEquals("B", appender.get(0));
        assertEquals("C", appender.get(1));
        assertEquals("D", appender.get(2));

        // Add two more elements – the buffer should now contain "D","E","F".
        appender.doAppend("E");
        appender.doAppend("F");

        assertEquals(3, appender.getLength());
        assertEquals("D", appender.get(0));
        assertEquals("E", appender.get(1));
        assertEquals("F", appender.get(2));
    }

    /**
     * The {@code reset()} method must clear the internal buffer.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("x");
        appender.doAppend("y");
        assertEquals(2, appender.getLength());

        appender.reset();

        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * Setting {@code maxSize} *before* {@code start()} must affect the size of the
     * created CyclicBuffer.
     */
    @Test
    public void testSetMaxSizeBeforeStartAffectsBufferSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        appender.setMaxSize(2);
        assertThat(appender.getMaxSize(), is(2));

        appender.start();

        // Fill with three events – only the last two should survive.
        appender.doAppend("one");
        appender.doAppend("two");
        appender.doAppend("three");

        assertEquals(2, appender.getLength());
        assertEquals("two",   appender.get(0));
        assertEquals("three", appender.get(1));
    }

    /**
     * Changing {@code maxSize} after the appender has been started must *not*
     * resize the underlying buffer (the buffer size is fixed at start time).
     */
    @Test
    public void testSetMaxSizeAfterStartDoesNotChangeBufferSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        // Default maxSize is 512 – we use a tiny buffer to make the behaviour visible.
        // Changing it now should have no effect.
        appender.setMaxSize(1);
        assertThat(appender.getMaxSize(), is(1));

        // Append two events; the buffer should still be able to hold the default size (512),
        // therefore both events must be present.
        appender.doAppend("alpha");
        appender.doAppend("beta");

        assertEquals(2, appender.getLength());
        assertEquals("alpha", appender.get(0));
        assertEquals("beta",  appender.get(1));
    }

    /**
     * After {@code stop()}, the appender must no longer be started and its internal
     * buffer reference is cleared. Subsequent appends must be ignored.
     */
    @Test
    public void testStopClearsBufferAndPreventsFurtherAppending() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("before-stop");
        assertEquals(1, appender.getLength());

        appender.stop();

        assertFalse("Appender should report not started after stop()", appender.isStarted());
        // The internal buffer is cleared – length must be zero.
        assertEquals(0, appender.getLength());

        // Attempt to append after stop – should be ignored.
        appender.doAppend("after-stop");
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }
}
