package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /**
     * Verify that the appender is not started until {@code start()} is invoked.
     * The length should be {@code 0} and {@code get(int)} should return {@code null}
     * before start.
     */
    @Test
    public void testInitialStateBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse("Appender should not be started", appender.isStarted());
        assertEquals("Length before start must be 0", 0, appender.getLength());
        assertNull("get() before start must return null", appender.get(0));
    }

    /**
     * After {@code start()} the internal {@link CyclicBuffer} must be created
     * with the default {@code maxSize} (512) and the appender must report
     * {@code isStarted()==true}.
     */
    @Test
    public void testStartCreatesBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertEquals("Default maxSize should be 512", 512, appender.getMaxSize());
        assertEquals("Length after start (no events) must be 0", 0, appender.getLength());
    }

    /**
     * Verify that {@code stop()} clears the internal buffer reference and
     * puts the appender back into the not‑started state.
     */
    @Test
    public void testStopClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.getLength());

        appender.stop();
        assertFalse("Appender should not be started after stop", appender.isStarted());
        // After stop, length must be reported as 0, even though we cannot access the buffer directly.
        assertEquals("Length after stop must be 0", 0, appender.getLength());
        // get() must return null after stop.
        assertNull("get() after stop must return null", appender.get(0));
    }

    /**
     * Normal usage: append several events and retrieve them.
     */
    @Test
    public void testAppendAndGet() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        String[] events = {"one", "two", "three"};
        for (String e : events) {
            appender.doAppend(e);
        }

        assertEquals("Length must match number of appended events", events.length, appender.getLength());

        for (int i = 0; i < events.length; i++) {
            assertEquals("Event at index " + i + " must match", events[i], appender.get(i));
        }
    }

    /**
     * Ensure that {@code append} does nothing when the appender is not started.
     */
    @Test
    public void testAppendWhenNotStartedIsNoOp() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // deliberately do NOT start
        appender.doAppend("shouldBeIgnored");
        // length must stay 0 and get must return null
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * The {@code reset()} method must clear the buffer while keeping the appender
     * in the started state.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.getLength());

        appender.reset();
        assertEquals("After reset length must be 0", 0, appender.getLength());
        assertNull("After reset get must return null", appender.get(0));
        assertTrue("Appender must still be started after reset", appender.isStarted());
    }

    /**
     * Verify that changing {@code maxSize} before {@code start()} influences the size
     * of the underlying {@link CyclicBuffer}. Adding more elements than the configured
     * size must result in the oldest elements being overwritten.
     */
    @Test
    public void testMaxSizeAffectsBufferCapacity() {
        CyclicBufferAppender<Integer> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3); // small size for easy verification
        appender.start();

        // Add 5 integers; with capacity 3 the buffer should contain the last 3 values: 3,4,5
        for (int i = 1; i <= 5; i++) {
            appender.doAppend(i);
        }

        assertEquals("Length must equal maxSize after overflow", 3, appender.getLength());

        // Expected content order: index 0 -> 3, index 1 -> 4, index 2 -> 5
        assertEquals(Integer.valueOf(3), appender.get(0));
        assertEquals(Integer.valueOf(4), appender.get(1));
        assertEquals(Integer.valueOf(5), appender.get(2));
    }

    /**
     * Changing {@code maxSize} after the appender has been started must NOT affect the
     * already created buffer. The test confirms that the buffer size stays at the original
     * value.
     */
    @Test
    public void testSetMaxSizeAfterStartDoesNotResizeBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start(); // uses default maxSize = 512
        int originalSize = appender.getMaxSize();

        // Change maxSize after start
        appender.setMaxSize(10);
        assertEquals("Getter must reflect the new value", 10, appender.getMaxSize());

        // Buffer capacity must still be the original one (512). We verify by filling more than 10 elements
        // and ensuring no loss of earlier entries.
        for (int i = 0; i < originalSize + 5; i++) {
            appender.doAppend("msg-" + i);
        }
        // Length should be capped at originalSize (512), not 10
        assertEquals("Length must be capped at original buffer size", originalSize, appender.getLength());
        // The first element should be "msg-5" (because first 5 were overwritten by overflow)
        assertEquals("msg-5", appender.get(0));
    }

    /**
     * Passing a negative {@code maxSize} before {@code start()} must cause the constructor
     * of {@link CyclicBuffer} to throw {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeMaxSizeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(-1);
        // The exception is thrown inside start() when CyclicBuffer is created.
        appender.start();
    }

    /**
     * Verify that {@code getMaxSize()} simply returns the current value of the
     * {@code maxSize} field, independent of the actual buffer state.
     */
    @Test
    public void testGetMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertEquals("Default maxSize should be 512", 512, appender.getMaxSize());

        appender.setMaxSize(256);
        assertEquals("After setMaxSize the getter must reflect the new value", 256, appender.getMaxSize());
    }

    /**
     * Ensure that {@code get(int)} returns {@code null} for out‑of‑range indexes
     * (the underlying {@link CyclicBuffer} throws {@link ArrayIndexOutOfBoundsException},
     * but the appender delegates directly, so we verify the exception propagates).
     */
    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetOutOfRangeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("only");
        // Index 1 is out of range (valid indices: 0)
        appender.get(1);
    }

    /**
     * Confirm that {@code doAppend} forwards the event to {@code append}
     * only when the appender is started. The internal buffer must contain the
     * event after start and must stay unchanged when stopped.
     */
    @Test
    public void testDoAppendRespectsLifecycle() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Not started – event should be ignored
        appender.doAppend("ignored");
        assertEquals(0, appender.getLength());

        // Start – event must be stored
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.getLength());
        assertEquals("first", appender.get(0));

        // Stop – further events must be ignored
        appender.stop();
        appender.doAppend("afterStop");
        assertEquals("Length must stay 1 after stop", 1, appender.getLength());
        assertEquals("first", appender.get(0));
    }
}
