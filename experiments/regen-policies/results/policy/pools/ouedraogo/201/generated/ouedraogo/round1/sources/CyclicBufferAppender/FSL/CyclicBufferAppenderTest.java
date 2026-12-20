package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppenderTest {

    /**
     * Verify the default maxSize value before the appender is started.
     */
    @Test
    public void testDefaultMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertEquals("Default maxSize should be 512", 512, appender.getMaxSize());
    }

    /**
     * Verify that before {@code start()} the appender reports not started,
     * length is zero and get() returns null.
     */
    @Test
    public void testBehaviorBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        assertFalse("Appender should not be started yet", appender.isStarted());
        assertEquals("Length should be 0 before start", 0, appender.getLength());
        assertNull("get(0) should return null before start", appender.get(0));

        // doAppend should be a no‑op when not started
        appender.doAppend("ignored");
        assertEquals("Length must still be 0 after doAppend when not started", 0, appender.getLength());
    }

    /**
     * Verify normal operation after start: elements are stored, length is correct,
     * and retrieval order matches insertion order (oldest at index 0).
     */
    @Test
    public void testAppendAndGetAfterStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        appender.doAppend("A");
        appender.doAppend("B");
        appender.doAppend("C");

        assertEquals("Length should be 3 after three appends", 3, appender.getLength());
        assertEquals("Element at index 0 should be the oldest (A)", "A", appender.get(0));
        assertEquals("Element at index 1 should be B", "B", appender.get(1));
        assertEquals("Element at index 2 should be C", "C", appender.get(2));
    }

    /**
     * Verify that the cyclic behaviour works: when more events than the buffer size are added,
     * only the most recent {@code maxSize} events are retained.
     */
    @Test
    public void testCyclicOverwrite() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // Reduce buffer size to a small number to trigger overwrite quickly
        appender.setMaxSize(3);
        appender.start();

        // Add four elements; the first one should be discarded
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");
        appender.doAppend("fourth");

        assertEquals("Length must equal maxSize after overflow", 3, appender.getLength());

        // Expected order: second, third, fourth (oldest at index 0)
        assertEquals("Oldest retained element should be 'second'", "second", appender.get(0));
        assertEquals("Next element should be 'third'", "third", appender.get(1));
        assertEquals("Newest element should be 'fourth'", "fourth", appender.get(2));

        // Accessing an out‑of‑range index should throw an IndexOutOfBoundsException
        try {
            appender.get(3);
            fail("Expected IndexOutOfBoundsException for index >= length");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }

    /**
     * Verify that {@code reset()} clears the underlying buffer.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("one");
        appender.doAppend("two");
        assertEquals("Length should be 2 before reset", 2, appender.getLength());

        appender.reset();

        assertEquals("Length must be 0 after reset", 0, appender.getLength());
        assertNull("get(0) must return null after reset", appender.get(0));
    }

    /**
     * Verify that after {@code stop()} the appender no longer stores events
     * and reports zero length.
     */
    @Test
    public void testStopBehaviour() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("alive");
        assertEquals("Length should be 1 before stop", 1, appender.getLength());

        appender.stop();

        assertFalse("Appender should report not started after stop", appender.isStarted());
        assertEquals("Length must be 0 after stop", 0, appender.getLength());
        assertNull("get(0) must be null after stop", appender.get(0));

        // Appending after stop must be ignored
        appender.doAppend("ignored");
        assertEquals("Length must remain 0 after appending post‑stop", 0, appender.getLength());
    }

    /**
     * Verify that {@code setMaxSize()} influences the buffer size only when called
     * before {@code start()}. Changing it after start does not affect the existing buffer.
     */
    @Test
    public void testSetMaxSizeBeforeAndAfterStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Change before start
        appender.setMaxSize(2);
        assertEquals("maxSize should be updated before start", 2, appender.getMaxSize());

        appender.start();
        assertEquals("maxSize must stay 2 after start", 2, appender.getMaxSize());

        appender.doAppend("x");
        appender.doAppend("y");
        appender.doAppend("z"); // this should overwrite "x"

        assertEquals("Length must be equal to maxSize (2)", 2, appender.getLength());
        assertEquals("Oldest retained element should be 'y'", "y", appender.get(0));
        assertEquals("Newest retained element should be 'z'", "z", appender.get(1));

        // Attempt to change maxSize after start – internal buffer size does NOT change
        appender.setMaxSize(5);
        assertEquals("maxSize field now reports 5", 5, appender.getMaxSize());

        // Buffer size remains the original 2, so adding more elements still evicts oldest
        appender.doAppend("a");
        assertEquals("Length stays 2 after additional append", 2, appender.getLength());
        assertEquals("Oldest now should be 'z'", "z", appender.get(0));
        assertEquals("Newest now should be 'a'", "a", appender.get(1));
    }

    /**
     * Verify that the underlying CyclicBuffer instance is correctly created during start()
     * and cleared (set to null) during stop().
     */
    @Test
    public void testInternalBufferLifecycle() throws Exception {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Use reflection to inspect the private field "cb"
        java.lang.reflect.Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);

        // Before start, cb should be null
        assertNull("Internal buffer should be null before start", cbField.get(appender));

        appender.start();
        Object cbAfterStart = cbField.get(appender);
        assertNotNull("Internal buffer must be instantiated after start", cbAfterStart);
        assertTrue("Internal buffer should be of type CyclicBuffer", cbAfterStart instanceof CyclicBuffer);

        appender.stop();
        assertNull("Internal buffer must be null after stop", cbField.get(appender));
    }
}
