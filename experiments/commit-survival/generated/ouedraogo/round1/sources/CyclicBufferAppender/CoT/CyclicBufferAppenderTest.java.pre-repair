package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /*** 1. List of public methods in CyclicBufferAppender ***/
    // public void start()
    // public void stop()
    // public int getLength()
    // public E get(int i)
    // public void reset()
    // public int getMaxSize()
    // public void setMaxSize(int maxSize)
    // (protected void append(E) is exercised via doAppend from AppenderBase)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testStartCreatesCyclicBufferWithDefaultSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse(appender.isStarted());
        appender.start();
        assertTrue(appender.isStarted());

        // The internal CyclicBuffer should have the default maxSize (512)
        // We cannot access the buffer directly, but we can infer it by adding
        // 513 elements and checking that length never exceeds 512.
        for (int i = 0; i < 513; i++) {
            appender.doAppend("msg-" + i);
        }
        assertEquals(512, appender.getLength());
        // The first element should be "msg-1" (the oldest dropped)
        assertEquals("msg-1", appender.get(0));
    }

    @Test
    public void testStopClearsReferenceAndStopsAppender() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());
        // After stop, getLength should return 0 and get should return null
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test
    public void testAppendViaDoAppendAddsEventWhenStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("event1");
        appender.doAppend("event2");

        assertEquals(2, appender.getLength());
        assertEquals("event1", appender.get(0));
        assertEquals("event2", appender.get(1));
    }

    @Test
    public void testAppendIsNoOpWhenAppenderNotStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // Not started on purpose
        appender.doAppend("shouldBeIgnored");
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test
    public void testGetLengthWhenNotStartedReturnsZero() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testGetWhenNotStartedReturnsNull() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertNull(appender.get(0));
    }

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
    }

    @Test
    public void testGetMaxSizeAndSetMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // Default maxSize
        assertEquals(512, appender.getMaxSize());

        appender.setMaxSize(10);
        assertEquals(10, appender.getMaxSize());

        // The new size takes effect only after start()
        appender.start();
        for (int i = 0; i < 15; i++) {
            appender.doAppend("msg-" + i);
        }
        assertEquals(10, appender.getLength());
        // Oldest retained element should be "msg-5"
        assertEquals("msg-5", appender.get(0));
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test
    public void testStartWithInvalidMaxSizeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(0); // CyclicBuffer constructor should reject 0

        try {
            appender.start();
            fail("Expected IllegalArgumentException due to maxSize <= 0");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testGetWithOutOfBoundsIndexThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("onlyOne");

        try {
            appender.get(1); // index 1 is out of bounds (only 0 is valid)
            fail("Expected IndexOutOfBoundsException for invalid index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testResetWhenAppenderNotStartedThrowsNullPointerException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // Not started -> internal cb is null
        try {
            appender.reset();
            fail("Expected NullPointerException because reset() is called before start()");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testResetAfterStopThrowsNullPointerException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("x");
        appender.stop(); // cb becomes null

        try {
            appender.reset();
            fail("Expected NullPointerException because reset() is called after stop()");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testChangingMaxSizeAfterStartDoesNotAffectExistingBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);
        appender.start();

        // Fill buffer to capacity 5
        for (int i = 0; i < 5; i++) {
            appender.doAppend("e" + i);
        }
        assertEquals(5, appender.getLength());

        // Change maxSize after start – should not resize the existing CyclicBuffer
        appender.setMaxSize(2);
        assertEquals(2, appender.getMaxSize());

        // Adding more elements should still respect the original size (5)
        appender.doAppend("extra");
        assertEquals(5, appender.getLength());
        // Oldest element after overflow should be "e1"
        assertEquals("e1", appender.get(0));
    }

    @Test
    public void testDoAppendIgnoresNullEventWhenStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend(null); // CyclicBuffer allows null entries
        assertEquals(1, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test
    public void testMultipleStartStopCyclesReuseAppenderCorrectly() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        // First cycle
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.getLength());
        appender.stop();

        // Second cycle – fresh buffer
        appender.start();
        assertEquals(0, appender.getLength()); // buffer cleared by new start
        appender.doAppend("second");
        assertEquals(1, appender.getLength());
        assertEquals("second", appender.get(0));
    }
}
