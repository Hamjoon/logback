package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBufferAppenderTest {

    /**
     * Verify that {@code start()} creates the internal CyclicBuffer and that the appender reports
     * {@code isStarted()} correctly.
     */
    @Test
    public void testStartInitializesBufferAndIsStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        // after start the length should be zero
        assertEquals(0, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /**
     * When the appender is started, {@code doAppend} must store the event in the cyclic buffer.
     */
    @Test
    public void testAppendWhenStartedAddsEvent() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("first");
        assertEquals(1, appender.getLength());
        assertEquals("first", appender.get(0));

        appender.stop();
    }

    /**
     * When the appender has not been started, {@code append} must silently ignore the event.
     */
    @Test
    public void testAppendWhenNotStartedDoesNothing() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // appender is NOT started
        appender.doAppend("ignored");
        // length must stay zero and get must return null
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * {@code getLength()} returns the current number of stored events only when started.
     */
    @Test
    public void testGetLengthWhenStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("one");
        appender.doAppend("two");
        assertEquals(2, appender.getLength());

        appender.stop();
    }

    /**
     * When the appender is not started {@code getLength()} must return 0.
     */
    @Test
    public void testGetLengthWhenNotStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertEquals(0, appender.getLength());
    }

    /**
     * {@code get(int)} returns the event stored at the supplied index when started.
     */
    @Test
    public void testGetReturnsCorrectEvent() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("alpha");
        appender.doAppend("beta");
        appender.doAppend("gamma");

        assertEquals("alpha", appender.get(0));
        assertEquals("beta", appender.get(1));
        assertEquals("gamma", appender.get(2));

        appender.stop();
    }

    /**
     * When the appender is not started {@code get(int)} must return {@code null}
     * regardless of the index supplied.
     */
    @Test
    public void testGetReturnsNullWhenNotStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertNull(appender.get(0));
        assertNull(appender.get(10));
    }

    /**
     * {@code reset()} must clear the internal buffer.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.getLength());

        appender.reset();
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));

        appender.stop();
    }

    /**
     * Verify the getter and setter for {@code maxSize}.
     */
    @Test
    public void testSetAndGetMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertEquals(512, appender.getMaxSize());

        appender.setMaxSize(42);
        assertEquals(42, appender.getMaxSize());

        // start after changing the size and verify that the buffer respects it
        appender.start();
        for (int i = 0; i < 50; i++) {
            appender.doAppend("msg-" + i);
        }
        // length must be capped at the configured maxSize (42)
        assertEquals(42, appender.getLength());

        // the oldest element retained should be "msg-8"
        assertEquals("msg-8", appender.get(0));

        appender.stop();
    }

    /**
     * Starting the appender with an illegal {@code maxSize} (zero or negative)
     * must result in an {@link IllegalArgumentException} thrown by {@link CyclicBuffer}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testStartWithInvalidMaxSizeThrows() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(0); // illegal size
        appender.start();       // should throw IllegalArgumentException
    }

    /**
     * Accessing an out‑of‑range index must propagate the {@link IndexOutOfBoundsException}
     * thrown by the underlying {@link CyclicBuffer}.
     */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithInvalidIndexThrows() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("only-one");
        // valid indices: 0 only. Asking for 1 should fail.
        appender.get(1);
    }

    /**
     * When more events are added than the configured buffer size, the oldest events are
     * discarded (circular behaviour).
     */
    @Test
    public void testBufferWrapsWhenExceedingMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);
        appender.start();

        // Add 6 events; the first one should be overwritten.
        String[] msgs = {"A", "B", "C", "D", "E", "F"};
        for (String msg : msgs) {
            appender.doAppend(msg);
        }

        assertEquals(5, appender.getLength());

        // Buffer now holds B, C, D, E, F in that order.
        assertEquals("B", appender.get(0));
        assertEquals("C", appender.get(1));
        assertEquals("D", appender.get(2));
        assertEquals("E", appender.get(3));
        assertEquals("F", appender.get(4));

        appender.stop();
    }

    /**
     * Verify that calling {@code reset()} after the appender has been stopped
     * results in a {@link NullPointerException} because the internal buffer is cleared.
     * This reflects the current implementation contract (no defensive null‑check).
     */
    @Test(expected = NullPointerException.class)
    public void testResetAfterStopThrowsNPE() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("test");
        appender.stop();   // clears internal buffer reference
        appender.reset();  // should throw NPE
    }
}
