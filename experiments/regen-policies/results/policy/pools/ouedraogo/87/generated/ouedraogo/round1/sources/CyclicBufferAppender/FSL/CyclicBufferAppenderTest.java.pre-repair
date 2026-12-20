package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link CyclicBufferAppender}.
 */
public class CyclicBufferAppenderTest {

    /**
     * Verify the life‑cycle methods start() and stop().
     */
    @Test
    public void testStartAndStopLifecycle() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // before start the appender is not started
        assertFalse(appender.isStarted());
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));

        // start the appender
        appender.start();
        assertTrue(appender.isStarted());

        // after start the internal buffer must be non‑null and have zero length
        assertNotNull(appender.cb);
        assertEquals(0, appender.getLength());

        // stop the appender
        appender.stop();
        assertFalse(appender.isStarted());

        // after stop the internal buffer is cleared
        assertNull(appender.cb);
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /**
     * Append events when the appender is started and verify they are stored
     * correctly in the underlying {@link CyclicBuffer}.
     */
    @Test
    public void testAppendAndGet() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        // Append three distinct events
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        // Length must reflect the number of added events
        assertEquals(3, appender.getLength());

        // Verify retrieval order (oldest first)
        assertEquals("first", appender.get(0));
        assertEquals("second", appender.get(1));
        assertEquals("third", appender.get(2));
    }

    /**
     * Ensure that calling {@code doAppend} while the appender is not started
     * does not modify the buffer and does not throw.
     */
    @Test
    public void testAppendWhenNotStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Not started – append should be ignored
        appender.doAppend("ignored");
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));

        // Start and verify that subsequent appends work
        appender.start();
        appender.doAppend("accepted");
        assertEquals(1, appender.getLength());
        assertEquals("accepted", appender.get(0));
    }

    /**
     * Verify the cyclic behaviour when more events than the configured buffer size are added.
     */
    @Test
    public void testCyclicOverflow() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Reduce the buffer size to a small number to trigger overflow quickly
        appender.setMaxSize(3);
        assertEquals(3, appender.getMaxSize());

        appender.start();

        // Add four events – the first one should be overwritten
        appender.doAppend("A");
        appender.doAppend("B");
        appender.doAppend("C");
        appender.doAppend("D");

        // Length must be equal to the configured max size
        assertEquals(3, appender.getLength());

        // Expected retained elements are B, C, D (oldest first)
        assertEquals("B", appender.get(0));
        assertEquals("C", appender.get(1));
        assertEquals("D", appender.get(2));

        // Accessing an out‑of‑range index should return null (CyclicBuffer returns null for invalid index)
        assertNull(appender.get(3));
    }

    /**
     * Test the {@code reset()} method – it must clear the buffer without affecting the
     * started state of the appender.
     */
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("one");
        appender.doAppend("two");
        assertEquals(2, appender.getLength());

        // Reset the buffer
        appender.reset();
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));

        // The appender remains started and can accept further events
        assertTrue(appender.isStarted());
        appender.doAppend("three");
        assertEquals(1, appender.getLength());
        assertEquals("three", appender.get(0));
    }

    /**
     * Verify that {@code setMaxSize()} influences the size of the buffer created during {@code start()}.
     */
    @Test
    public void testSetMaxSizeBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // Change maxSize before invoking start()
        appender.setMaxSize(2);
        assertEquals(2, appender.getMaxSize());

        appender.start();

        // Add three events – only the last two should be kept
        appender.doAppend("x");
        appender.doAppend("y");
        appender.doAppend("z");

        assertEquals(2, appender.getLength());
        assertEquals("y", appender.get(0));
        assertEquals("z", appender.get(1));
    }

    /**
     * Ensure that after {@code stop()} the appender no longer stores events and
     * that subsequent calls to {@code getLength()} and {@code get()} behave as if the
     * appender were never started.
     */
    @Test
    public void testBehaviorAfterStop() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("alive");
        assertEquals(1, appender.getLength());

        // Stop the appender
        appender.stop();
        assertFalse(appender.isStarted());

        // Length and get must behave as if the buffer were empty
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));

        // Subsequent doAppend calls must be ignored
        appender.doAppend("ignored");
        assertEquals(0, appender.getLength());
    }

    /**
     * Directly inspect the underlying {@link CyclicBuffer} to confirm that its
     * {@code getMaxSize()} matches the value supplied via {@code setMaxSize()}.
     */
    @Test
    public void testUnderlyingCyclicBufferMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(7);
        appender.start();

        // Access the internal CyclicBuffer (package‑private field) via reflection
        // to avoid breaking encapsulation in production code.
        try {
            java.lang.reflect.Field field = CyclicBufferAppender.class.getDeclaredField("cb");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            CyclicBuffer<String> buffer = (CyclicBuffer<String>) field.get(appender);
            assertNotNull(buffer);
            assertEquals(7, buffer.getMaxSize());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /**
     * Verify that calling {@code reset()} on a stopped appender does not throw
     * an exception (the internal buffer is null). This matches the contract of
     * {@code reset()} which assumes the buffer has been created.
     */
    @Test
    public void testResetWhenStopped() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // Not started – reset should be a no‑op and must not NPE
        try {
            appender.reset();
        } catch (Exception e) {
            fail("reset() threw an exception when appender was not started: " + e);
        }
    }
}
